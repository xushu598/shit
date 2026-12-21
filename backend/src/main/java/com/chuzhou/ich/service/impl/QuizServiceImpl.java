package com.chuzhou.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chuzhou.ich.common.BadgeEligibility;
import com.chuzhou.ich.entity.Badge;
import com.chuzhou.ich.entity.PointsRecord;
import com.chuzhou.ich.entity.Question;
import com.chuzhou.ich.entity.QuizRecord;
import com.chuzhou.ich.entity.User;
import com.chuzhou.ich.entity.UserBadge;
import com.chuzhou.ich.exception.BusinessException;
import com.chuzhou.ich.mapper.BadgeMapper;
import com.chuzhou.ich.mapper.PointsRecordMapper;
import com.chuzhou.ich.mapper.QuestionMapper;
import com.chuzhou.ich.mapper.QuizRecordMapper;
import com.chuzhou.ich.mapper.UserBadgeMapper;
import com.chuzhou.ich.mapper.UserMapper;
import com.chuzhou.ich.po.QuestionVO;
import com.chuzhou.ich.po.QuizResultVO;
import com.chuzhou.ich.po.QuizSubmitDTO;
import com.chuzhou.ich.po.RouteBadgeVO;
import com.chuzhou.ich.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识测试服务实现
 */
@Service
@RequiredArgsConstructor
public class QuizServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuizService {

    private final QuizRecordMapper quizRecordMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final UserMapper userMapper;
    private final BadgeMapper badgeMapper;
    private final UserBadgeMapper userBadgeMapper;

    @Override
    public List<QuestionVO> randomQuestions(int count, Integer difficulty) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<Question>()
                .eq(Question::getStatus, 1)
                .eq(difficulty != null, Question::getDifficulty, difficulty);
        List<Question> all = list(wrapper);
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        // 随机打乱取前 count 条
        Collections.shuffle(all);
        int size = Math.min(count, all.size());
        return all.subList(0, size).stream().map(q -> {
            QuestionVO vo = new QuestionVO();
            BeanUtils.copyProperties(q, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QuizResultVO submit(Long userId, QuizSubmitDTO dto) {
        if (dto.getAnswers() == null || dto.getAnswers().isEmpty()) {
            throw new BusinessException(400, "答题内容不能为空");
        }

        List<Long> questionIds = dto.getAnswers().stream()
                .map(QuizSubmitDTO.Item::getQuestionId)
                .collect(Collectors.toList());
        Map<Long, Question> questionMap = listByIds(questionIds).stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        int total = dto.getAnswers().size();
        int correct = 0;
        int score = 0;

        QuizResultVO result = new QuizResultVO();
        List<QuizResultVO.Item> items = new ArrayList<>();

        for (QuizSubmitDTO.Item answer : dto.getAnswers()) {
            Question q = questionMap.get(answer.getQuestionId());
            if (q == null) {
                continue;
            }
            boolean isCorrect = normalize(q.getAnswer()).equals(normalize(answer.getUserAnswer()));

            QuizResultVO.Item item = new QuizResultVO.Item();
            item.setQuestionId(q.getId());
            item.setUserAnswer(answer.getUserAnswer());
            item.setCorrectAnswer(q.getAnswer());
            item.setIsCorrect(isCorrect);
            item.setAnalysis(q.getAnalysis());
            items.add(item);

            if (isCorrect) {
                correct++;
                score += 10; // 每题10分
            }

            // 记录答题
            QuizRecord record = new QuizRecord();
            record.setUserId(userId);
            record.setQuestionId(q.getId());
            record.setUserAnswer(answer.getUserAnswer());
            record.setIsCorrect(isCorrect ? 1 : 0);
            record.setScore(isCorrect ? 10 : 0);
            quizRecordMapper.insert(record);
        }

        // 积分奖励：按答对题数
        int pointsEarned = correct * 2;
        if (pointsEarned > 0) {
            int updated = userMapper.update(null, new LambdaUpdateWrapper<User>()
                    .eq(User::getId, userId)
                    .setSql("points = points + " + pointsEarned));
            if (updated == 0) {
                throw new BusinessException(404, "用户不存在");
            }

            PointsRecord pr = new PointsRecord();
            pr.setUserId(userId);
            pr.setPoints(pointsEarned);
            pr.setType("quiz");
            pr.setDescription("知识测试答对 " + correct + " 题");
            pointsRecordMapper.insert(pr);
        }

        result.setTotal(total);
        result.setCorrect(correct);
        result.setScore(score);
        result.setPointsEarned(pointsEarned);
        result.setNewBadge(awardQuizBadge(userId, score));
        result.setItems(items);
        return result;
    }

    /** 答题徽章：单次达到指定分数即可获得一次。 */
    private RouteBadgeVO awardQuizBadge(Long userId, int score) {
        List<Badge> badges = badgeMapper.selectList(new LambdaQueryWrapper<Badge>()
                .eq(Badge::getStatus, 1)
                .eq(Badge::getUnlockType, "QUIZ_SCORE"));
        for (Badge badge : badges) {
            int threshold = badge.getUnlockValue() == null ? 0 : badge.getUnlockValue();
            if (score < threshold || !BadgeEligibility.withinTime(badge, LocalDateTime.now())) {
                continue;
            }
            long exists = userBadgeMapper.selectCount(new LambdaQueryWrapper<UserBadge>()
                    .eq(UserBadge::getUserId, userId)
                    .eq(UserBadge::getBadgeId, badge.getId()));
            if (exists > 0 || !BadgeEligibility.hasQuota(badge)) {
                continue;
            }

            UserBadge userBadge = new UserBadge();
            userBadge.setUserId(userId);
            userBadge.setBadgeId(badge.getId());
            userBadge.setEarnedTime(LocalDateTime.now());
            userBadge.setStatus(1);
            int issued = badge.getIssuedQuantity() == null ? 0 : badge.getIssuedQuantity();
            if (StringUtils.hasText(badge.getSerialPrefix())) {
                userBadge.setSerialNo(badge.getSerialPrefix() + String.format("%03d", issued + 1));
            }
            userBadgeMapper.insert(userBadge);
            badge.setIssuedQuantity(issued + 1);
            badgeMapper.updateById(badge);

            RouteBadgeVO vo = new RouteBadgeVO();
            vo.setId(badge.getId());
            vo.setCode(badge.getCode());
            vo.setName(badge.getName());
            vo.setDescription(badge.getDescription());
            vo.setImage(badge.getImage());
            vo.setMaterial(badge.getMaterial());
            vo.setDesignStyle(badge.getDesignStyle());
            vo.setDesignDesc(badge.getDesignDesc());
            vo.setRarity(badge.getRarity());
            vo.setLimited(badge.getLimited());
            vo.setTotalQuantity(badge.getTotalQuantity());
            vo.setIssuedQuantity(badge.getIssuedQuantity());
            vo.setSerialPrefix(badge.getSerialPrefix());
            return vo;
        }
        return null;
    }

    /** 归一化答案：去空格、转大写、排序（多选题） */
    private String normalize(String answer) {
        if (answer == null) {
            return "";
        }
        String s = answer.replaceAll("\\s+", "").toUpperCase();
        char[] chars = s.toCharArray();
        Arrays.sort(chars);
        return new String(chars);
    }
}
