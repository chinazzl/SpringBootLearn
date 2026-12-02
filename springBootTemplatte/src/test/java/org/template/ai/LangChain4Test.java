package org.template.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;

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
        UserMessage userMessage = UserMessage.from("hello my name is zzl");
        // LangChain4j 1.x：generate(List) 已改为 chat(List<ChatMessage>)，返回 ChatResponse
        //ChatResponse chatResponse = zhipuAiChatModel.chat(Lists.newArrayList(userMessage));
        AiMessage firstAiMessage = zhipuAiChatModel.chat(userMessage).aiMessage();
        log.info("first aiMessage:{}", firstAiMessage.text());

        UserMessage secondUserMessage = UserMessage.from("what is my name?");
        AiMessage secondAiMessage = zhipuAiChatModel.chat(userMessage, firstAiMessage, secondUserMessage).aiMessage();
        log.info("aiMessage:{}", secondAiMessage.text());
    }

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
