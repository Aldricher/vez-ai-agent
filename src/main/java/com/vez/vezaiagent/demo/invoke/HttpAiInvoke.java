package com.vez.vezaiagent.demo.invoke;

import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Http方式调用ai
 */
public class HttpAiInvoke {
    public static void main(String[] args) {
        // 1. 从环境变量获取 API Key (或者直接写死字符串，但注意安全)
        String apiKey = TestApiKey.API_KEY;
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 2. 构造请求体 (使用 Map 或 Hutool 的 JSONObject)
        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("model", "qwen-plus");

        // 构造 input 部分
        Map<String, Object> input = new HashMap<>();
        List<Map<String, String>> messages = new ArrayList<>();
        
        messages.add(createMessage("system", "You are a helpful assistant."));
        messages.add(createMessage("user", "token是什么？"));
        
        input.put("messages", messages);
        bodyMap.put("input", input);

        // 构造 parameters 部分
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("result_format", "message");
        bodyMap.put("parameters", parameters);

        // 3. 发送请求
        String result = HttpRequest.post(url)
                .header(Header.AUTHORIZATION, "Bearer " + apiKey)
                .header(Header.CONTENT_TYPE, "application/json")
                .body(JSONUtil.toJsonStr(bodyMap)) // 将对象转为 JSON 字符串
                .execute()
                .body();

        // 4. 打印结果
        System.out.println(result);
    }

    private static Map<String, String> createMessage(String role, String content) {
        Map<String, String> msg = new HashMap<>();
        msg.put("role", role);
        msg.put("content", content);
        return msg;
    }
}