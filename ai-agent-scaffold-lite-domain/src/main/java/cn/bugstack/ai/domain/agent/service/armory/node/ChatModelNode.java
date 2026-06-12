package cn.bugstack.ai.domain.agent.service.armory.node;

import cn.bugstack.ai.domain.agent.model.entity.ArmoryCommandEntity;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentRegisterVO;
import cn.bugstack.ai.domain.agent.service.armory.AbstractArmorySupport;
import cn.bugstack.ai.domain.agent.service.armory.factory.DefaultArmoryFactory;
import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.ToolMCPCreateService;
import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.factory.DefaultMcpClientFactory;
import cn.bugstack.ai.domain.agent.service.armory.matter.skills.ToolSkillsCreateService;
import cn.bugstack.wrench.design.framework.tree.StrategyHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
//装配chatModel 配置MCP工具客户端
public class ChatModelNode extends AbstractArmorySupport {

    @Resource
    private AgentNode agentNode;

    @Resource
    private DefaultMcpClientFactory defaultMcpClientFactory;
    @Resource
    private ToolSkillsCreateService toolSkillsCreate;

    @Override
    protected AiAgentRegisterVO doApply(ArmoryCommandEntity requestParameter, DefaultArmoryFactory.DynamicContext dynamicContext) throws Exception {
        log.info("Ai Agent 装配操作 - ChatModelNode");

        //获得上下文对象openai api
        OpenAiApi openAiApi = dynamicContext.getOpenAiApi();

        //配置chatModel
        //获得table表配置
        AiAgentConfigTableVO aiAgentConfigTableVO = requestParameter.getAiAgentConfigTableVO();
        //获得chatModel配置
        AiAgentConfigTableVO.Module.ChatModel chatModelConfig = aiAgentConfigTableVO.getModule().getChatModel();

        List<AiAgentConfigTableVO.Module.ChatModel.ToolMcp> toolMcpList = chatModelConfig.getToolMcpList();
        List<AiAgentConfigTableVO.Module.ChatModel.ToolSkills> toolSkillsList = chatModelConfig.getToolSkillsList();


        //构建MCP服务（工厂）
        List<ToolCallback> toolCallbackList = new ArrayList<>();

        if(null != toolMcpList && !toolMcpList.isEmpty()){
            for(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp : toolMcpList){
                //获取创建MCP服务
                ToolMCPCreateService toolMcpCreateService = defaultMcpClientFactory.getToolMcpCreateService(toolMcp);
                //// 根据工具类型从 Stdio MCP、SSE MCP 或本地 Spring Bean 中构建大模型可调用的 ToolCallback
                ToolCallback[] toolCallbacks = toolMcpCreateService.buildToolCallback(toolMcp);
                toolCallbackList.addAll(List.of(toolCallbacks));
            }
        }

        //构建Skill工具
        if(null != toolSkillsList && !toolSkillsList.isEmpty()){
            for(AiAgentConfigTableVO.Module.ChatModel.ToolSkills toolSkills : toolSkillsList){
                ToolCallback[] toolCallbacks = toolSkillsCreate.buildToolCallback(toolSkills);
                toolCallbackList.addAll(List.of(toolCallbacks));
            }
        }

        ChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(chatModelConfig.getModel())
                        .toolCallbacks(toolCallbackList)
                        .build())
                .build();

        dynamicContext.setChatModel(chatModel);

        return router(requestParameter, dynamicContext);
    }

    //路由到agentNode
    @Override
    public StrategyHandler<ArmoryCommandEntity, DefaultArmoryFactory.DynamicContext, AiAgentRegisterVO> get(ArmoryCommandEntity requestParameter, DefaultArmoryFactory.DynamicContext dynamicContext) throws Exception {
        return agentNode;
    }

//    //创建mcp客户端
//    //获取到 baseUri 和 sseEndpoint 后，先创建 SSE 类型的 MCP 通信通道，它描述了“用 SSE 方式连接哪个 MCP Server”；
//    // 然后基于这个通信通道创建同步 MCP 客户端；最后调用 initialize() 与 MCP Server 完成协议初始化和能力协商。
//    // 初始化成功后，这个客户端才能用于后续工具发现和工具调用
//    private McpSyncClient createMcpSyncClient(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) throws Exception {
//
//        //获取MCP的模式  SSE常用于远程HTTP服务调用，Stdio常用于本地进程调用
//        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.SSEServerParameters sseConfig = toolMcp.getSse();
//        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.StdioServerParameters stdioConfig = toolMcp.getStdio();
//
//        //SSE模式
//        if (null != sseConfig) {
//            // http://appbuilder.baidu.com/v2/ai_search/mcp/sse?api_key=bce-v3/ALTAK-JFZXXLpfxhAutDQvJ32Ei/4492c1879b8c2f0df4612ef5b4a52df1c1fba9f7
//
//            //获取baseUri
//            String originalBaseUri = sseConfig.getBaseUri();
//            //例如http://appbuilder.baidu.com
//            String baseUri = originalBaseUri;
//            //获取sseEndpoint  例：/v2/ai_search/mcp/sse?api_key=bce-v3/ALTAK-JFZXXLpfxhAutDQvJ32Ei/4492c1879b8c2f0df4612ef5b4a52df1c1fba9f7
//            String sseEndpoint = sseConfig.getSseEndpoint();
//            //如果将baseUrl和api_key放在一起， 则需要从baseUrl中解析出api_key
//            if (StringUtils.isBlank(sseEndpoint)) {
//                URL url = new URL(originalBaseUri);
//
//                String protocol = url.getProtocol();// http
//                String host = url.getHost();//appbuilder.baidu.com
//                int port = url.getPort(); //-1  端口号是否显示
//
//                String baseUrl = port == -1 ? protocol + "://" + host : protocol + "://" + host + ":" + port;
//
//                int index = originalBaseUri.indexOf(baseUrl);
//                if (index != -1) {
//                    //获得sseEndpoint
//                    sseEndpoint = originalBaseUri.substring(index + baseUrl.length());
//                }
//
//                baseUri = baseUrl;
//            }
//
//            sseEndpoint = StringUtils.isBlank(sseEndpoint) ? "/sse" : sseEndpoint;
//
//            //创建MCP的通信通道
//            HttpClientSseClientTransport sseClientTransport = HttpClientSseClientTransport
//                    .builder(baseUri)
//                    .sseEndpoint(sseEndpoint)
//                    .build();
//            //使用 sseClientTransport 这个通信通道，创建同步模式的 MCP Client 的通讯对象。
//            //调用工具时，当前线程会等待 MCP Server 返回结果。
//            McpSyncClient mcpSyncClient = McpClient
//                    .sync(sseClientTransport)
//                    .requestTimeout(Duration.ofMillis(sseConfig.getRequestTimeout())).build();
//            /*
//            这个mcpSyncClient后续可以做的事
//            initialize()      初始化 MCP 会话
//            listTools()       获取 MCP Server 提供的工具
//            callTool(...)     调用 MCP 工具
//            close()           关闭客户端连接
//             */
//
////            调用 initialize() 和 MCP Server 握手  初始化MCP会话
//            McpSchema.InitializeResult initialize = mcpSyncClient.initialize();
//
//            log.info("tool sse mcp initialize {}", initialize);
//
//            return mcpSyncClient;
//        }
//
//        if (null != stdioConfig) {
//            AiAgentConfigTableVO.Module.ChatModel.ToolMcp.StdioServerParameters.ServerParameters serverParameters = stdioConfig.getServerParameters();
//
//            ServerParameters stdioParams = ServerParameters.builder(serverParameters.getCommand())
//                    .args(serverParameters.getArgs())
//                    .env(serverParameters.getEnv())
//                    .build();
//
//            McpSyncClient mcpSyncClient = McpClient.sync(new StdioClientTransport(stdioParams, new JacksonMcpJsonMapper(new ObjectMapper())))
//                    .requestTimeout(Duration.ofSeconds(stdioConfig.getRequestTimeout())).build();
//
//            McpSchema.InitializeResult initialize = mcpSyncClient.initialize();
//
//            log.info("tool stdio mcp initialize {}", initialize);
//
//        }
//
//        throw new RuntimeException("tool mcp sse and stdio is null!");
//    }

}
