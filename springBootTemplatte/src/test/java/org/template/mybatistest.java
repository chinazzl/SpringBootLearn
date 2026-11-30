package org.template;

import com.google.common.collect.Lists;
import dev.langchain4j.community.model.zhipu.ZhipuAiChatModel;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.mapper.UserMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**********************************
 * @author zhang zhao lin
 * @date 2022年11月02日 22:06
 * @Description:
 **********************************/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class mybatistest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    @Resource
    ZhipuAiChatModel zhipuAiChatModel;

    @Test
    public void testSimpleModel(){
        UserMessage userMessage = UserMessage.from("hello world");
        // LangChain4j 1.x：generate(List) 已改为 chat(List<ChatMessage>)，返回 ChatResponse
        ChatResponse chatResponse = zhipuAiChatModel.chat(Lists.newArrayList(userMessage));
        log.info("chatResponse:{}", chatResponse);
        log.info("aiMessage:{}", chatResponse.aiMessage().text());
    }

    @Test
    public void testInsert() {
        long start = System.currentTimeMillis();
        List<Map<String, String>> users = new ArrayList<Map<String, String>>();
        Map<String, String> userMap;
        for (int i = 0; i < 60000; i++) {
            userMap = new HashMap<String, String>();
            userMap.put("username", "name" + i);
            userMap.put("password", "name" + i);
            users.add(userMap);
        }
        userMapper.batchUser(users);
        long endTime = System.currentTimeMillis();
        System.out.println(endTime - start);
    }

    /**
     * 使用Mybatis的批处理操作
     */
    @Test
    public void testBatchInsert() {
        long start = System.currentTimeMillis();
        try (SqlSession sqlSession = sqlSessionFactory.openSession(ExecutorType.BATCH);) {
            UserMapper mapper = sqlSession.getMapper(UserMapper.class);
            Map<String, String> userMap;
            for (int i = 0; i < 60000; i++) {
                userMap = new HashMap<String, String>();
                userMap.put("username", "name" + i);
                userMap.put("password", "name" + i);
                mapper.insertUserByMybatisBatch(userMap);
            }
            long endTime = System.currentTimeMillis();
            System.out.println(endTime - start);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
