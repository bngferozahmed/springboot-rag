package com.example.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * Milestone 1: a plain chat endpoint on top of Spring AI's ChatClient.
 * The model runs in Ollama on the VM; the client app only talks to this API.
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

	private static final String SYSTEM_PROMPT = "You are a helpful assistant. Answer briefly and clearly.";

	private final ChatClient chatClient;

	public ChatController(ChatClient.Builder builder) {
		this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
	}

	public record ChatRequest(String message) {
	}

	public record ChatResponse(String reply) {
	}

	/** One complete answer. */
	@PostMapping
	public ChatResponse chat(@RequestBody ChatRequest request) {
		String reply = chatClient.prompt().user(request.message()).call().content();
		return new ChatResponse(reply);
	}

	/** Tokens as they are generated (server-sent events). */
	@PostMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<String> stream(@RequestBody ChatRequest request) {
		return chatClient.prompt().user(request.message()).stream().content();
	}

}
