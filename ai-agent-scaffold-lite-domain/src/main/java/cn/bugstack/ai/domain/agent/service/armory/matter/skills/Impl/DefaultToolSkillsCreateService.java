package cn.bugstack.ai.domain.agent.service.armory.matter.skills.Impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.matter.skills.ToolSkillsCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DefaultToolSkillsCreateService implements ToolSkillsCreateService {

    //        ToolCallback toolCallback01 = SkillsTool.builder()
//                .addSkillsDirectory("D:\\xfg\\AIagent-scaffold-learn\\docs\\dev-ops\\agent\\skills")
//                .build();
    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolSkills toolSkills) throws Exception {
        String type = toolSkills.getType();
        String path = toolSkills.getPath();

        List<ToolCallback> toolCallbackList = new ArrayList<>();

        if("directory".equals(type)){
            toolCallbackList.add(SkillsTool.builder()
                    .addSkillsDirectory(path)
                    .build());
        }

        if("resource".equals(type)){
            ToolCallback toolCallback02 = SkillsTool.builder()
                    .addSkillsResource(new ClassPathResource("agent/skills"))
                    .build();
            toolCallbackList.add(toolCallback02);
        }

        //List转数组
        return toolCallbackList.toArray(new ToolCallback[0]);
    }
}
