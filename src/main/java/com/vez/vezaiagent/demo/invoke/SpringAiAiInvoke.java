package com.vez.vezaiagent.demo.invoke;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SpringAiAiInvoke implements CommandLineRunner {

    @Resource
    public ChatModel dashscopeChatModel;

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>> 准备调用大模型...");
        // 这一行如果卡住，控制台会停在这里很久
        AssistantMessage assistantMessage = dashscopeChatModel.call(new Prompt("请用一个词回复我"))
                .getResult()
                .getOutput();
        System.out.println(">>> 模型回复：" + assistantMessage.getText());
    }
}
