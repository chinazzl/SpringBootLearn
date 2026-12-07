package org.template.common;

import dev.langchain4j.data.message.Content;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.TokenUsage;
import dev.langchain4j.service.tool.ToolExecution;

import java.util.List;

/**
 * @author: zhaolin
 * @Date: 2026/12/7
 * @Description:
 **/
public record Result<T> (
        T content,
        TokenUsage tokenUsage,
        List<Content> source,
        List<ToolExecution> toolExecutions,
        FinishReason finishReason
){

}
