package com.vez.vezaiagent.App;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    void testChat() {
        String message = "我的前任喜欢敏感词1";
        String answer = loveApp.doChat(message,"2");

    }

    @Test
    void doChatWithReport() {
        String message = "你好我想让你帮我分析一下怎么才能找到真爱";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message,"2");
        Assertions.assertNotNull(loveReport);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，但婚后关系不太亲密有什么解决措施？";
        String answer = loveApp.doChatWithRag(message,chatId);
        Assertions.assertNotNull(answer);
    }
}