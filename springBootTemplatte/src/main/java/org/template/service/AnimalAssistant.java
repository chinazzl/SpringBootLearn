package org.template.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

/**
 * @author: zhaolin
 * @Date: 2026/12/12
 * @Description:
 **/
@SystemMessage("你是一名专业的动物学家，主要研究哺乳动物，如果用户输入的动物名称不是哺乳动物。则直接返回，\"我不知道\"")
public interface AnimalAssistant {

    @UserMessage("根据用户描述的动物，输出动物的习性，动物是{{it}}")
    String describeAnimal(String animal);
}
