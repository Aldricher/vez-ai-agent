package com.vez.vezaiagent.advisor;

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

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 违禁词拦截 Advisor
 * 在请求前检查用户输入，在响应后检查AI回复是否包含违禁词
 */
@Slf4j
public class ProhibitedWordAdvisor implements CallAdvisor, StreamAdvisor {

	private static final Logger logger = LoggerFactory.getLogger(ProhibitedWordAdvisor.class);

	private final int order;
	private final Set<String> prohibitedWords;

	public ProhibitedWordAdvisor() {
		this(0, getDefaultProhibitedWords());
	}

	public ProhibitedWordAdvisor(int order) {
		this(order, getDefaultProhibitedWords());
	}

	public ProhibitedWordAdvisor(Set<String> prohibitedWords) {
		this(0, prohibitedWords);
	}

	public ProhibitedWordAdvisor(int order, Set<String> prohibitedWords) {
		this.order = order;
		this.prohibitedWords = prohibitedWords != null ? prohibitedWords : getDefaultProhibitedWords();
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
		// 检查用户输入
		checkUserInput(chatClientRequest);

		ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

		// 检查AI回复
		checkAiResponse(chatClientResponse);

		return chatClientResponse;
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
			StreamAdvisorChain streamAdvisorChain) {
		// 检查用户输入
		checkUserInput(chatClientRequest);

		Flux<ChatClientResponse> chatClientResponses = streamAdvisorChain.nextStream(chatClientRequest);

		// 检查AI回复（流式）
		return new ChatClientMessageAggregator().aggregateChatClientResponse(chatClientResponses, this::checkAiResponse);
	}

	/**
	 * 检查用户输入是否包含违禁词
	 */
	private void checkUserInput(ChatClientRequest request) {
		String userInput = extractUserInput(request);
		if (userInput != null && !userInput.isEmpty()) {
			List<String> foundWords = findProhibitedWords(userInput);
			if (!foundWords.isEmpty()) {
				logger.warn("检测到用户输入包含违禁词: {}", foundWords);
				throw new IllegalArgumentException("输入内容包含违禁词: " + String.join(", ", foundWords));
			}
		}
	}

	/**
	 * 检查AI回复是否包含违禁词
	 */
	private void checkAiResponse(ChatClientResponse chatClientResponse) {
		if (chatClientResponse != null && chatClientResponse.chatResponse() != null 
				&& chatClientResponse.chatResponse().getResult() != null) {
			String responseText = chatClientResponse.chatResponse().getResult().getOutput().getText();
			if (responseText != null && !responseText.isEmpty()) {
				List<String> foundWords = findProhibitedWords(responseText);
				if (!foundWords.isEmpty()) {
					logger.warn("检测到AI回复包含违禁词: {}", foundWords);
					throw new IllegalStateException("AI回复包含违禁词: " + String.join(", ", foundWords));
				}
			}
		}
	}

	/**
	 * 从请求中提取用户输入
	 */
	private String extractUserInput(ChatClientRequest request) {
		if (request == null || request.prompt() == null || request.prompt().getInstructions() == null) {
			return null;
		}
		return request.prompt().getInstructions().stream()
				.map(message -> message.getText())
				.filter(text -> text != null && !text.isEmpty())
				.reduce((a, b) -> a + " " + b)
				.orElse(null);
	}

	/**
	 * 查找文本中包含的违禁词
	 */
	private List<String> findProhibitedWords(String text) {
		if (text == null || text.isEmpty() || prohibitedWords == null || prohibitedWords.isEmpty()) {
			return List.of();
		}
		
		String lowerText = text.toLowerCase();
		return prohibitedWords.stream()
				.filter(word -> lowerText.contains(word.toLowerCase()))
				.toList();
	}

	/**
	 * 获取默认违禁词列表
	 */
	private static Set<String> getDefaultProhibitedWords() {
		return new HashSet<>(Arrays.asList(
				"暴力",
				"色情",
				"赌博",
				"毒品",
				"诈骗"
		));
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
		return ProhibitedWordAdvisor.class.getSimpleName();
	}

	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {

		private int order = 0;
		private Set<String> prohibitedWords = getDefaultProhibitedWords();

		private Builder() {
		}

		public Builder order(int order) {
			this.order = order;
			return this;
		}

		public Builder prohibitedWords(Set<String> prohibitedWords) {
			this.prohibitedWords = prohibitedWords;
			return this;
		}

		public Builder addProhibitedWord(String word) {
			if (this.prohibitedWords == null) {
				this.prohibitedWords = new HashSet<>();
			}
			this.prohibitedWords.add(word);
			return this;
		}

		public ProhibitedWordAdvisor build() {
			return new ProhibitedWordAdvisor(this.order, this.prohibitedWords);
		}

	}

}
