package org.template.config.ai;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

/**
 * @author: zhaolin
 * @Date: 2026/12/11
 * @Description:
 **/
public class PtsdScreeningTools {

    @Tool("当收集完用户的创伤经历、持续时间以及5项核心症状信息后，调用此工具粗略计算并评估是否存在PTSD（创伤后应激障碍）症状倾向。")
    public String evaluatePtsdScreening(
            @P("用户过去是否经历、目睹或直接面对过威胁生命、严重伤害或性暴力等重大创伤事件（如严重事故、暴力、自然灾害等）")
            boolean hasTrauma,

            @P("相关不适症状是否已经持续了1个月以上")
            boolean durationOverOneMonth,

            @P("过去一个月内，是否做过关于该事件的噩梦，或在不情愿的情况下反复想起它（1表示是，0表示否）")
            int nightmaresOrIntrusions,

            @P("过去一个月内，是否刻意回避去想这件事，或刻意避开能勾起回忆的人、地点或话题（1表示是，0表示否）")
            int avoidance,

            @P("过去一个月内，是否一直处于高度警觉、提防状态，或特别容易受惊吓（1表示是，0表示否）")
            int hypervigilance,

            @P("过去一个月内，是否感到情感麻木，或与周围的人、环境产生疏离感（1表示是，0表示否）")
            int numbingOrDetachment,

            @P("过去一个月内，是否对事件的发生或自己的反应感到深深的自责，或持续责怪自己/他人（1表示是，0表示否）")
            int guiltOrBlame
    ) {
        // 1. 门控条件检查
        if (!hasTrauma) {
            return "评估结果：阴性（低风险）。原因：缺少明确且符合临床定义的重大创伤事件暴露前提。";
        }
        if (!durationOverOneMonth) {
            return "评估结果：暂不符合PTSD标准。原因：症状持续时间不足1个月（医学上可能处于急性应激反应期，建议继续观察）。";
        }

        // 2. 防止大模型传入非法数字，做一次边界限制 (0 或 1)
        int q1 = nightmaresOrIntrusions > 0 ? 1 : 0;
        int q2 = avoidance > 0 ? 1 : 0;
        int q3 = hypervigilance > 0 ? 1 : 0;
        int q4 = numbingOrDetachment > 0 ? 1 : 0;
        int q5 = guiltOrBlame > 0 ? 1 : 0;

        // 3. 计算 PC-PTSD-5 总分
        int totalScore = q1 + q2 + q3 + q4 + q5;
        boolean isPositive = totalScore >= 3;

        // 4. 返回结构化文本给大模型进行总结
        return String.format(
                "评估结果：%s（得分：%d / 5分，临界值为3分）。" +
                        "注意事项：此计算结果仅为基于PC-PTSD-5量表的粗略筛查，绝对不能替代精神科医生或心理医生的专业临床诊断。",
                isPositive ? "阳性（存在较高PTSD症状倾向，建议寻求专业评估）" : "阴性（PTSD症状倾向较低）",
                totalScore
        );
    }

}
