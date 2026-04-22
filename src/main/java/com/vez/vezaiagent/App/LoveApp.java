package com.vez.vezaiagent.App;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.vez.vezaiagent.advisor.MyLoggerAdvisor;
import com.vez.vezaiagent.advisor.ProhibitedWordAdvisor;
import com.vez.vezaiagent.chatmemory.FileBasedChatMemory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class LoveApp {

    private final ChatClient chatClient;

    private final ChatMemoryRepository repository = new InMemoryChatMemoryRepository();


    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";


    // 1. 推荐注入 ChatClient.Builder
    public LoveApp(ChatClient.Builder chatClientBuilder) {
        // 初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

//        ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .chatMemoryRepository(repository)
//                .maxMessages(10) // 策略：保留最近 10 条
//                .build();


        Set<String> words = new HashSet<>(Arrays.asList("敏感词1", "敏感词2"));

        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new ProhibitedWordAdvisor(words)
                        // 以下拦截器可按需开启
//                        // 自定义日志Advisor
//                        new MyLoggerAdvisor()
//                        // 自定义推理增强Advisor
//                        new SimpleLoggerAdvisor()
                )
                .build();
    }


    record LoveReport(String title, List<String> suggestions) {
    }

    /**
     * AI 基础对话(支持多轮记忆）
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,chatId))
                .call()
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();
        log.info("chatId:{}, content:{}", chatId,text);
        return text;
    }

    /**
     * AI 恋爱报告功能（演示结构化输出）
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表")
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,chatId))
                .call()
                .entity(LoveReport.class);
        log.info("loveReport:{}", loveReport);
        return loveReport;
    }

    // AI恋爱知识库问答功能
    @Resource
    private VectorStore loveAppVectorStore;

    @Resource
    private Advisor loveAppRagCloudAdvisor;


    /**
     * 和RAG知识库进行对话
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 应用RAG知识库问答
//                .advisors(QuestionAnswerAdvisor.builder(loveAppVectorStore).build())
                // 应用RAG检索增强服务（基于云知识库服务）
                .advisors(loveAppRagCloudAdvisor)
                .advisors(new MyLoggerAdvisor())
                // 应用RAG检索增强服务（基于PGVector向量存储）
//                .advisors(loveAppPgVectorRagAdvisor)
                .call()
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();
        log.info("chatId:{}, content:{}", chatId,text);
        return text;
    }
}



