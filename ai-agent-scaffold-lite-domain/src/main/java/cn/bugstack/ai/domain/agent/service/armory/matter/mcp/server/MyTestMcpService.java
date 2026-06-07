package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MyTestMcpService {
    @Tool(description = "小写字母转化为大写字母")
    public XxxxResponse toUpperCase(XxxxRequest request) {
        log.info("MyTestMcpService toUpperCase request: {}", request);
        XxxxResponse response = new XxxxResponse();
        response.setWord(request.getWord().toUpperCase());
        log.info("MyTestMcpService toUpperCase response: {}", response);
        return response;
    }

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class XxxxRequest{
        @JsonProperty(required = true,value = "word")
        @JsonPropertyDescription("英文单词，字符串，字母，例如：good")
        private String word;
    }
    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class XxxxResponse{
        @JsonProperty(required = true,value = "content")
        @JsonPropertyDescription("单词转化结果")
        private String word;
    }
}
