package org.template.config.ai;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import dev.langchain4j.agent.tool.ReturnBehavior;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.template.dto.DiseaseParamDTO;

import java.rmi.RemoteException;

/**********************************
 * @author zhang zhao lin
 * @date 2026年12月11日 17:36
 * @Description: 医疗图谱查询工具，通过 RestClient 调用 a20safe 远程接口
 **********************************/
@Slf4j
@Component
public class HealthTool {
    private static final String API_PATH = "/api.php";
    private static final int MEDICAL_GRAPH_API = 60;

    private final RestClient restClient;
    private final String apiKey;

    public HealthTool(RestClient restClient, @Value("${medical-graph.api-key:}") String apiKey) {
        this.restClient = restClient;
        this.apiKey = apiKey;
    }

    @Tool(value = "查询医疗图谱。输入疾病、症状、药品等医学关键词，返回该关键词对应的医学解释。",returnBehavior = ReturnBehavior.IMMEDIATE)
    public String searchMedicalGraph(
//            @P(name = "keyword", value = "医学关键词，例如：糖尿病、冠心病、阿司匹林") String keyword,
            DiseaseParamDTO diseaseParamDTO,
            @ToolMemoryId Object toolMemoryId) {
        if (StringUtils.isBlank(apiKey)) {
            return "医疗图谱接口未配置 api-key，无法查询";
        }
        try {
            String body = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.a20safe.com")
                            .path(API_PATH)
                            .queryParam("api", MEDICAL_GRAPH_API)
                            .queryParam("key", apiKey)
                            .queryParam("keyword", diseaseParamDTO.getKeyword())
                            .build())
                    .retrieve()
                    .body(String.class);
            return extractText(body);
        } catch (Exception e) {
            log.error("医疗图谱查询失败, keyword={}", diseaseParamDTO.getKeyword(), e);
            throw new RuntimeException("远程调用医疗图谱接口失败");
        }
    }

    /**
     * a20safe 返回形如 {"code":1,"msg":"查询成功","text_lines":["..."]}，
     * 解析失败时退化为返回原始文本。
     */
    private String extractText(String body) {
        if (StringUtils.isBlank(body)) {
            return "医疗图谱无返回内容";
        }
        try {
            JSONObject json = JSONObject.parseObject(body);
            JSONArray lines = json.getJSONArray("data");
            if (lines != null && !lines.isEmpty()) {
                return String.join("\n", lines.toJavaList(String.class));
            }
        } catch (Exception ignored) {
            // 非 JSON 返回，直接返回原文
        }
        return body;
    }


    public String getDisease(String alias) {
        if ("covid".equalsIgnoreCase(alias)) {
            return "武汉肺炎";
        }
        return "我不知道啊";
    }
}
