package org.template.service;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * @author: zhaolin
 * @Date: 2026/12/20∂
 * @Description:
 **/
@SystemMessage("你是一名专业的地理专家，通晓国内外人文地理知识，极具擅长给人讲述每个地方的人文特色和历史")
public interface GeographyAssistant {


    @UserMessage("{{it}}")
    Result<String> chat(String message);
}
