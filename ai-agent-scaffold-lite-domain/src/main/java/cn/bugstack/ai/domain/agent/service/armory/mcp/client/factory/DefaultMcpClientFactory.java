package cn.bugstack.ai.domain.agent.service.armory.mcp.client.factory;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.mcp.client.ToolMCPCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.client.impl.LocalToolMCPCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.client.impl.SSEToolMCPCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.client.impl.StdioToolMCPCreateService;
import cn.bugstack.ai.domain.agent.service.armory.mcp.server.MyTestMcpService;
import cn.bugstack.ai.types.enums.ResponseCode;
import cn.bugstack.ai.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class DefaultMcpClientFactory {
    @Resource
    private LocalToolMCPCreateService localToolMCPCreateService;
    @Resource
    private StdioToolMCPCreateService stdioToolMCPCreateService;
    @Resource
    private SSEToolMCPCreateService sseToolMCPCreateService;
    public ToolMCPCreateService getToolMcpCreateService(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        if(null != toolMcp.getLocal()) return localToolMCPCreateService;
        if(null != toolMcp.getSse()) return sseToolMCPCreateService;
        if(null != toolMcp.getStdio()) return stdioToolMCPCreateService;
        throw new AppException(ResponseCode.NOT_FOUND_METHOD.getCode(),ResponseCode.NOT_FOUND_METHOD.getInfo());
    }

}
