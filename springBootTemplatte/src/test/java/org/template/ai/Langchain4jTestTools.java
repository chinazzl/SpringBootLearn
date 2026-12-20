package org.template.ai;

import com.alibaba.fastjson2.JSONObject;
import dev.langchain4j.agent.tool.ReturnBehavior;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.internal.Json;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.tool.AiServiceTool;
import dev.langchain4j.service.tool.ToolErrorHandlerResult;
import dev.langchain4j.service.tool.ToolExecutor;
import dev.langchain4j.service.tool.ToolProvider;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.config.ai.HealthTool;
import org.template.config.ai.PersistentChatMemoryStore;
import org.template.service.MedicalMapAssistant;

import java.util.Collections;
import java.util.List;
import java.util.Map;


/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 14:29
 * @Description:
 **********************************/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class Langchain4jTestTools {

    @Resource
    private MedicalMapAssistant medicalMapAssistant;
    @Resource
    PersistentChatMemoryStore persistentChatMemoryStore;
    @Resource
    HealthTool healthTool;
    @Resource
    ZhipuAiChatModel zhipuAiChatModel;

    @Test
    public void testTools() {
        Result<String> result = medicalMapAssistant.chatRaw("user-1", "艾滋病有什么症状？");

        log.info("最终回答: {}", result.content());
        printToolExecutions(result);
    }

    @Test
    public void testInvokeToolByCode() {
        ToolSpecification toolSpecification = ToolSpecification.builder()
                .name("getDisease")
                .description("通过疾病别名获取真实的疾病名称，例如输入covid,返回中文名称")
                .parameters(JsonObjectSchema.builder()
                        .addProperties(Map.of("alias", JsonStringSchema.builder()
                                .description("请输入疾病别名例如: Covid、HIV")
                                .build()))
                        .build())
                .build();
        // 对于每个TooSpecification提供一个ToolExecutor
        ToolExecutor toolExecutor = (toolExecutionRequest,memoryId) -> {
            Map<String,Object> arguments = Json.fromJson(toolExecutionRequest.arguments(), Map.class);
            String alias = arguments.get("alias").toString();
            return healthTool.getDisease(alias);
        };

        /**
         * 使用ToolProvider可以根据入参动态选择具体的tools
         *         ToolProvider toolProvider = (toolProviderRequest) -> {
         *             ...
         *         };
         *
         *   AiServices.builder().toolProvider().build()
         */


        //构建AiServiceTool
        AiServiceTool aiServiceTool = AiServiceTool.builder()
                .toolSpecification(toolSpecification)
                .toolExecutor(toolExecutor)
                .returnBehavior(ReturnBehavior.TO_LLM)
                .build();
        List<AiServiceTool> tools = List.of(aiServiceTool);
        MedicalMapAssistant assistant = AiServices.builder(MedicalMapAssistant.class)
                .chatModel(zhipuAiChatModel)
                .chatMemoryProvider((memoryId -> MessageWindowChatMemory
                        .builder()
                        .id(memoryId)
                        .chatMemoryStore(persistentChatMemoryStore)
                        .maxMessages(10)
                        .build()))
                .tools(tools)
                // 让LLM重试
                .toolArgumentsErrorHandler(((error, context) -> ToolErrorHandlerResult.text(error.getMessage())))
                .build();
        Result<String> result = assistant.chatRaw("user-1", "covid是什么意思？");
        log.info("result ============>  {}",result);
    }


    /**
     * 打印调用详情
     * @param result
     */
    private void printToolExecutions(Result<?> result) {
        log.info("工具调用数量: {}", result.toolExecutions().size());
        result.toolExecutions().forEach(execution -> {
            var request = execution.request();
            log.info("工具调用详情: id={}, name={}, arguments={}, result={}",
                    request.id(), request.name(), request.arguments(), execution.result());
        });
    }
}
