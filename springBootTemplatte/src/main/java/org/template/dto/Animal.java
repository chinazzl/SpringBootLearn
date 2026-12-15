package org.template.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * @author: zhaolin
 * @Date: 2026/12/12
 * @Description:
 **/
@JsonTypeInfo(use=JsonTypeInfo.Id.NAME,property = "animalType")
@JsonSubTypes(value = {
        @JsonSubTypes.Type(value = Cat.class,name = "cat"),
        @JsonSubTypes.Type(value = Dog.class,name = "dog")
})
public sealed interface Animal permits Cat,Dog,UnknowAnimal{
}
