package org.template.ai;

import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.invocation.InvocationParameters;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.TokenStream;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.config.ai.PersistentChatMemoryStore;
import org.template.service.AnimalAssistant;
import org.template.service.Assistant;
import org.template.service.PsychologicalAssistant;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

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
    @Resource
    PersistentChatMemoryStore persistentChatMemoryStore;

    @Resource
    private Assistant assistant;
    @Resource
    private PsychologicalAssistant psychologicalAssistant;
    @Resource
    private AnimalAssistant animalAssistant;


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

    @Test
    public void testInvocationParameter() {
        InvocationParameters parameters = InvocationParameters.from(Map.of("username", "zhang san", "userId", "12234"));
        Result<String> result = assistant.ask("我的名字是什么？", parameters);
        log.info("content:{},tokenUsage:{},sources:{}",result.content(),result.tokenUsage(),result.sources());
    }

    /**
     * 结构化 产出结果
     */
    @Test
    public void testResponseBuilder() {
        Result<List<String>> result = assistant.askCalorie("葡萄");
//        boolean beThin = assistant.isBeThin();
//        Enough enough = assistant.hotEnough();
//        log.info("热量够吗？{}",enough);
        log.info("result{}",result);
    }

    /**
     * 测试Tools
     */
    @Test
    public void testTools() {
        String s = assistant.askBmiUseTools("我的身高是170cm，体重是69.2kg，今天晚上吃的汉堡，请列出公式计算我的bmi，并且我今天晚上吃的热量是多少？");
        log.info(s);
    }

    /**
     * 测试多态Tools
     */
    @Test
    public void testAnimalTools() {
        String described = animalAssistant.describeAnimal("狗，狗的名字是sugar，种类是秋田犬");
        log.info("回答的内容是：{}",described);
    }



    /**
     *
     * 执行流式输出
     *  StreamingAssistant assistant = AiServices.builder(StreamingAssistant.class)
     *         .streamingChatModel(zhipuAiStreamingChatModel)
     *         .build();
     *  assistant.chat("user-1", "你好")
     *         .onPartialResponse(token -> System.out.print(token))
     *         .onCompleteResponse(response -> System.out.println("\n完成"))
     *         .onError(Throwable::printStackTrace)
     *         .start();   // 注意：必须调 start() 才会真正发起请求
     *  TokenStream onPartialResponse(Consumer<String> partialResponseHandler);
     *  onPartialResponse —— 文本增量
     *  onPartialThinking —— 思维链增量（智谱的 Thinking 参数配合这个用）
     *  onPartialToolCall —— 工具调用参数增量
     *  onIntermediateResponse / onCompleteResponse —— 中间轮 / 最终轮
     *  onToolExecuted / beforeToolExecution —— 工具执行生命周期
     *  onRetrieved —— RAG 检索内容
     *  onError / ignoreErrors
     */
    @Test
    public void streamResponse() throws InterruptedException {
        TokenStream tokenStream = psychologicalAssistant.askSelf( "脑裂试验是做什么的？");
        tokenStream.onPartialResponse(System.out::println)
                .onPartialThinking(System.out::println)
                // RAG 检索器
                .onRetrieved(System.out::println)
                .onIntermediateResponse(System.out::println)
                .onPartialToolCall(System.out::println)
                .beforeToolExecution(System.out::println)
                .onToolExecuted(System.out::println)
                .onUnmappedRawEvent(System.out::println)
                .onCompleteResponse(response -> System.out.println("\n完成。" + response))
                .onError(error -> {throw new RuntimeException(error);})
                .start();
        Thread.currentThread().join();
    }

    @Test
    public void fluxResponse() throws InterruptedException {
        Flux<String> fluxResp = psychologicalAssistant.askPsychological("ptsd是什么？一般有什么症状？");
        fluxResp.subscribe(token -> System.out.println(token),
                error -> System.out.println("请求失败：" + error.getMessage()),
                () -> System.out.println("\n 回答完成🎉"));
        Thread.currentThread().join();
    }


/**
 * 测试多模态模型
 */
    @Test
    public void testMultiModel() {
        //UserMessage userMessage = UserMessage.from(
        //        TextContent.from("Describe the following image"),
        //        ImageContent.from("https://gips3.baidu.com/it/u=3886271102,3123389489&fm=3028&app=3028&f=JPEG&fmt=auto?w=1280&h=960")
        //);
        //ChatResponse res = geminiChatModel.chat(userMessage);
        //log.info("response : {}",res);
        TextContent content = TextContent.from("请给我一个晚餐食谱");
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(zhipuAiChatModel)
                .chatMemoryProvider(modelId -> MessageWindowChatMemory.builder()
                        .maxMessages(10)
                        .id(modelId)
                        .chatMemoryStore(new PersistentChatMemoryStore())
                        .alwaysKeepSystemMessageFirst(true)
                        .build())
                .build();
        String resp = assistant.askSport(content);
        log.info(resp);
    }
}


