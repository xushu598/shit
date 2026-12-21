package com.chuzhou.ich.po;

import com.chuzhou.ich.entity.Inheritor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 传承人 VO（含项目名、地域名）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InheritorVO extends Inheritor {

    private String projectName;

    private String regionName;
}
