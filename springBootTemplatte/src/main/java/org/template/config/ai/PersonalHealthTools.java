package org.template.config.ai;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

/**
 * @author: zhaolin
 * @Date: 2026/12/11
 * @Description:
 **/
public class PersonalHealthTools {

    @Tool("根据身高和体重计算 BMI 指数")
    public double calcBmi(@P("身高，单位厘米") double heightCm,
                          @P("体重，单位公斤") double weightKg) {
        double m = heightCm / 100;
        return weightKg/ (m * m);
    }

    @Tool("查询常见食物的热量，单位千卡/100g")
    public int foodCalorie(@P("食物的名称，例如：葡萄") String food) {
        return switch (food) {
            case "汉堡" -> 100;
            case "葡萄" -> 29;
            default -> -1;
        };
    }
}
