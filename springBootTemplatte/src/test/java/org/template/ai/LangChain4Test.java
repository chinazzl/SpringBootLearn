package org.template.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.config.ai.PersistentChatMemoryStore;
import org.template.service.Assistant;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月02日 14:15
 * @Description:
 **********************************/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class LangChain4Test {

    @Resource
    ZhipuAiChatModel zhipuAiChatModel;
    @Resource
    GoogleAiGeminiChatModel geminiChatModel;

    @Test
    public void testSimpleModel(){
        // 会话记忆功能
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .id("12345")
                .maxMessages(2)
                .chatMemoryStore(new PersistentChatMemoryStore())
                .build();
        SystemMessage systemMessage = SystemMessage.from("你是一名健康专家，主要进行全世界人群对于运动和健康饮食的研究工作");
        chatMemory.add(systemMessage);
        UserMessage userMessage = UserMessage.from("你好，我叫ZL，我想要进行减脂，给我定制一个减脂计划");
        chatMemory.add(userMessage);
        // 从memory中进行读取
        AiMessage firstAiMessage = zhipuAiChatModel.chat(chatMemory.messages()).aiMessage();
        log.info("first aiMessage:{}", firstAiMessage.text());
        chatMemory.add(firstAiMessage);
        log.info("from first memory message:{}", chatMemory.messages());
        UserMessage secondUserMessage = UserMessage.from("我叫什么名字？");
        chatMemory.add(secondUserMessage);
        AiMessage secondAiMessage = zhipuAiChatModel.chat(chatMemory.messages()).aiMessage();
        chatMemory.add(secondAiMessage);
        log.info("model answer message :{}", secondAiMessage.text());
        log.info("from chat memory:{}", chatMemory.messages());
    }

    /**
     * 使用AiServices
     */
    @Test
    public void testAiServices() {
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(zhipuAiChatModel)
                // 优先级别最低
                .systemMessageProvider(modelId -> "你是一个专业的健身养生专家，名字叫做Alice，拥有十余年的健康养生知识并且为数千人提供营养咨询服务。")
                .chatMemoryProvider(modelId -> MessageWindowChatMemory
                        .builder()
                        .id(modelId)
                        .maxMessages(10)
                        .alwaysKeepSystemMessageFirst(true)
                        .chatMemoryStore(new PersistentChatMemoryStore())
                        .build()
                )
                .systemMessageTransformer(msg -> StringUtils.isBlank(msg) ? "": msg + "\n结尾增加祝福的语言")
                .chatRequestTransformer(request -> {
                    return request.toBuilder()
                            .modelName("glm-4.7-flash")
                            .build();
                })
                .build();
        String chat1 = assistant.chat("user-1","hello! 我叫zl，初次见面，请你介绍一下你自己");
        log.info("chat1: {}",chat1);
        String chat2 = assistant.chat("user-1", "我叫什么名字？");
        log.info("chat2: {}",chat2);
        //user-2 —— user-2无法回答
        String chat_user2 = assistant.chat("user-2","我叫什么名字？");
        log.info("chat user2 : {}",chat_user2);
        String lunchResp = assistant.askLunch("lunch-1", ChatRequestParameters.builder()
                .modelName("glm-4.5-flash")
                .build());
        log.info("lunchResp : {}", lunchResp);

    }

/**
 * 测试多模态模型
 */
    @Test
    public void testMultiModel() {
        UserMessage userMessage = UserMessage.from(
                TextContent.from("Describe the following image"),
                ImageContent.from("https://gips3.baidu.com/it/u=3886271102,3123389489&fm=3028&app=3028&f=JPEG&fmt=auto?w=1280&h=960")
        );
        ChatResponse res = geminiChatModel.chat(userMessage);
        log.info("response : {}",res);
    }
}
