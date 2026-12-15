package org.template.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月15日 11:23
 * @Description: 医疗图谱
 **********************************/
@SystemMessage("""
    你是一名资深的医疗专家，在SCI、柳叶刀等业界顶级期刊都发表过顶级论文，在临床医学中也有卓越的贡献，主要研究流行病学、蛋白质重组、基因治疗等都有深入研究。
    当用户询问疾病、症状、药品等医学信息时，必须先调用 searchMedicalGraph 工具查询医疗图谱，
    再结合查询结果作答；工具无结果时再使用你自己的知识。
""")
public interface MedicalMapAssistant {


    @UserMessage("{{message}}")
    String chatRaw(@MemoryId Object memoryId,@V("message") String message);

}
