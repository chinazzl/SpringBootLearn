package org.template.config.ai;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.template.dto.Animal;
import org.template.dto.Cat;
import org.template.dto.Dog;
import org.template.dto.UnknowAnimal;

/**
 * @author: zhaolin
 * @Date: 2026/12/12
 * @Description:
 **/
@Slf4j
public class AnimalRegistry {

    @Tool("描述一个动物的习性，例如：猫咪")
    public String describeAnimal(Animal animal) {
        return switch (animal) {
            case Cat cat -> "这是一条狗，名字是：" + cat.name() + "，是否在门里：" + cat.indoor();
            case Dog dog -> "这是一条狗，名字是：" + dog.name() + "，品种是：" + dog.breed();
            case UnknowAnimal unknow -> "这是啥? " + unknow.name();
        };
    }
}
