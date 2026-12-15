package org.template.config.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: zhaolin
 * @Date: 2026/12/2
 * @Description:
 **/
@Component
@Slf4j
public class PersistentChatMemoryStore implements ChatMemoryStore {

    private static final ConcurrentHashMap<Object, List<ChatMessage>> chatMessages = new ConcurrentHashMap<>();

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        log.info("Get chat memoryId:{}", memoryId);
        return chatMessages.getOrDefault(memoryId,List.of());
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        log.info("Update chat messages:{}", messages);
        log.info("Update chat memoryId:{}", memoryId);
        chatMessages.put(memoryId,messages);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        log.info("Delete chat memoryId:{}", memoryId);
        chatMessages.remove(memoryId);
    }
}
