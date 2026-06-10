package cn.bugstack.ai.api;

import cn.bugstack.ai.api.dto.*;
import cn.bugstack.ai.api.response.Response;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.util.List;

/**
 * 智能体服务接口
 */
public interface IAgentService {
    //查询智能体列表
    Response<List<AiAgentConfigResponseDTO>> queryAiAgentConfig();
    //构建会话
    Response<CreateSessionResponseDTO> createSession(CreateSessionRequestDTO requestDTO);
    //进行会话
    Response<ChatResponseDTO> chat(ChatRequestDTO requestDTO);
    //进行会话（流式）
    ResponseBodyEmitter chatStream(ChatRequestDTO requestDTO);
}
