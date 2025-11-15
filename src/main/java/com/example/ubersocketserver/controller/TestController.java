package com.example.ubersocketserver.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import com.example.ubersocketserver.dto.ChatRequest;
import com.example.ubersocketserver.dto.ChatResponse;
import com.example.ubersocketserver.dto.TestRequest;
import com.example.ubersocketserver.dto.TestResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class TestController {

	@Autowired
	private SimpMessagingTemplate simpMessagingTemplate;

	@MessageMapping("/ping") // client sends this
	@SendTo("/topic/ping") // when server sends, client listens to this
	public TestResponse pingCheck(TestRequest testRequest) {
		log.info("Received message from client: {}", testRequest.getData());
		return TestResponse.builder().data("Received").build();
	}

//	@Scheduled(fixedDelay = 2000)
//	public void sendPeriodicMessages() {
//		log.info("sendPeriodicMessages:: Executed periodic function");
//		simpMessagingTemplate.convertAndSend("/topic/scheduled","Periodic message from Server: "+ System.currentTimeMillis());
//	}

	@MessageMapping("/chat/{room}")
	@SendTo("/topic/message/{room}")
	public ChatResponse chatMessage(@DestinationVariable String room, ChatRequest chatRequest) {
		return ChatResponse.builder().name(chatRequest.getName()).message(chatRequest.getMessage())
				.timeStamp("" + System.currentTimeMillis()).build();
	}

	@MessageMapping("/privatechat/{room}/{userId}")
//	@SendTo("/topic/privatemessage/{room}/{userId}")
	public void privateChatMessage(@DestinationVariable String room, @DestinationVariable String userId,
			ChatRequest chatRequest) {
		ChatResponse chatResponse = ChatResponse.builder().name(chatRequest.getName()).message(chatRequest.getMessage())
				.timeStamp("" + System.currentTimeMillis()).build();

		simpMessagingTemplate.convertAndSendToUser(userId, "/queue/privatemessage/" + room, chatResponse);
	}

}
