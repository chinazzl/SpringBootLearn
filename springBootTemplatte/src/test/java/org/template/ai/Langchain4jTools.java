package org.template.ai;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.template.TemplateRunner;
import org.template.service.MedicalMapAssistant;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 14:29
 * @Description:
 **********************************/
@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = TemplateRunner.class)
@Slf4j
public class Langchain4jTools {

    @Resource
    private MedicalMapAssistant medicalMapAssistant;

    @Test
    public void testTools() {
        String chatRaw = medicalMapAssistant.chatRaw("user-1", "艾滋病有什么症状？");
        log.info("返回数据： {} ", chatRaw);
    }
}
