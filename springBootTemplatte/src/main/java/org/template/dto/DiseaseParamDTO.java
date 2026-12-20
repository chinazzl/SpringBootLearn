package org.template.dto;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * @author: zhaolin
 * @Date: 2026/12/18
 * @Description:
 **/
@Data
public class DiseaseParamDTO {

    @Description("医学关键词，例如：糖尿病、冠心病、阿司匹林")
    private String keyword;
}
