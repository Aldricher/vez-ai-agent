package com.vez.vezaiagent.advisor;

import java.util.function.Function;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;

import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;


/**
 * 自定义日志 Advisor
 * 打印info级别的日志，只输出单次用户提示词和AI回复文本
 */
@Slf4j
public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {

	private static final Logger logger = LoggerFactory.getLogger(MyLoggerAdvisor.class);

	private final int order;

	public MyLoggerAdvisor() {
		this(0);
	}

	public MyLoggerAdvisor(int order) {
		this.order = order;
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
		logRequest(chatClientRequest);

		ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

		logResponse(chatClientResponse);

		return chatClientResponse;
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
			StreamAdvisorChain streamAdvisorChain) {
		logRequest(chatClientRequest);

		Flux<ChatClientResponse> chatClientResponses = streamAdvisorChain.nextStream(chatClientRequest);

		return new ChatClientMessageAggregator().aggregateChatClientResponse(chatClientResponses, this::logResponse);
	}

	protected void logRequest(ChatClientRequest request) {
		String requestStr = request.toString();
		// 从 toString 结果中提取用户消息部分（简化处理）
		logger.info("用户提示词: {}", requestStr);
	}

	protected void logResponse(ChatClientResponse chatClientResponse) {
		if (chatClientResponse != null && chatClientResponse.chatResponse() != null 
				&& chatClientResponse.chatResponse().getResult() != null) {
			String responseText = chatClientResponse.chatResponse().getResult().getOutput().getText();
			logger.info("AI回复: {}", responseText);
		}
	}

	@Override
	public String getName() {
		return this.getClass().getSimpleName();
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	@Override
	public String toString() {
		return MyLoggerAdvisor.class.getSimpleName();
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {

		private int order = 0;

		private Builder() {
		}

		public Builder order(int order) {
			this.order = order;
			return this;
		}

		public MyLoggerAdvisor build() {
			return new MyLoggerAdvisor(this.order);
		}

	}

}
