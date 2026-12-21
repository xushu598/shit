package com.chuzhou.ich.po;

import com.chuzhou.ich.entity.HeritageProject;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 非遗项目 VO（含分类名、地域名）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class HeritageProjectVO extends HeritageProject {

    private String categoryName;

    private String regionName;
}
