package cn.bugstack.ai.test.app;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentRegisterVO;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.MimeTypeUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class AiAgentAutoConfigTest {

    @Resource
    private ApplicationContext applicationContext;

    @Value("classpath:yang.png")
    private org.springframework.core.io.Resource resource;
    @Test
    public void test_Agent() throws InterruptedException {
        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100001", AiAgentRegisterVO.class);
        String appName = aiAgentRegisterVO.getAppName();
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();
        //创建会话
        Session session = runner.sessionService()
                .createSession(appName, "xiaofuge")
                .blockingGet();//阻塞等待会话创建完成

        Content content = Content.fromParts(Part.fromText("你现在有哪些MCP工具可以使用"));
        //执行智能体
        Flowable<Event> events = runner.runAsync("xiaofuge", session.id(), content);

        List<String> outputs = new ArrayList<>();
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("输出结果：{}", outputs);
        new CountDownLatch(1).await();
    }
    @Test
    public void test_Agent_02() throws InterruptedException {
        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100002", AiAgentRegisterVO.class);
        String appName = aiAgentRegisterVO.getAppName();
        //获得智能体运行器，
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();
        //创建会话
        Session session = runner.sessionService()
                .createSession(appName, "xiaofuge")
                .blockingGet();//阻塞等待会话创建完成

        Content content = Content.fromParts(Part.fromText("你具备哪些能力？"));
        //执行智能体，返回事件流
        Flowable<Event> events = runner.runAsync("xiaofuge", session.id(), content);

        List<String> outputs = new ArrayList<>();
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("输出结果：{}", outputs);
        new CountDownLatch(1).await();
    }

    @Test
    public void test_Agent_03() throws InterruptedException, IOException {
        AiAgentRegisterVO aiAgentRegisterVO = applicationContext.getBean("100003", AiAgentRegisterVO.class);
        String appName = aiAgentRegisterVO.getAppName();
        //获得智能体运行器，
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();
        //创建会话
        Session session = runner.sessionService()
                .createSession(appName, "xiaofuge")
                .blockingGet();//阻塞等待会话创建完成

        Content content = Content.fromParts(
                Part.fromText("请描述这张图片的主要内容"),
                Part.fromBytes(resource.getContentAsByteArray(), MimeTypeUtils.IMAGE_PNG_VALUE));
        //执行智能体，返回事件流
        Flowable<Event> events = runner.runAsync("xiaofuge", session.id(), content);

        List<String> outputs = new ArrayList<>();
        events.blockingForEach(event -> outputs.add(event.stringifyContent()));

        log.info("输出结果：{}", outputs);
        new CountDownLatch(1).await();
    }
}
