package com.campusconnect.websocket;

import com.campusconnect.dto.ChatMessageRequest;
import com.campusconnect.dto.ChatMessageResponse;
import com.campusconnect.model.ChatRoom;
import com.campusconnect.model.User;
import com.campusconnect.repository.ChatRoomRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtService;
import com.campusconnect.service.NotificationService;
import com.campusconnect.service.UserDetailsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the real WebSocket/STOMP stack end to end — JWT auth over the STOMP CONNECT frame
 * (WebSocketAuthInterceptor), the /app/chat.send -> /topic/room.{id} chat round trip, and the
 * admin broadcast -> /topic/broadcast push — against an actual running server, not mocks.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ChatWebSocketIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired private UserRepository userRepository;
    @Autowired private ChatRoomRepository chatRoomRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;
    @Autowired private UserDetailsServiceImpl userDetailsService;
    @Autowired private NotificationService notificationService;

    private String token;
    private ChatRoom chatRoom;
    private WebSocketStompClient stompClient;

    @BeforeEach
    void setUp() {
        User user = userRepository.save(User.builder()
                .email("chatuser-" + System.nanoTime() + "@campus.edu")
                .passwordHash(passwordEncoder.encode("password123"))
                .fullName("Chat User")
                .build());

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        token = jwtService.generateToken(userDetails);

        chatRoom = chatRoomRepository.save(ChatRoom.builder().isGroup(false).build());

        stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());
    }

    private StompSession connect() throws Exception {
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + token);

        return stompClient
                .connectAsync("ws://localhost:" + port + "/ws/websocket", new WebSocketHttpHeaders(),
                        connectHeaders, new StompSessionHandlerAdapter() {})
                .get(5, TimeUnit.SECONDS);
    }

    @Test
    void chatSend_broadcastsToRoomTopic() throws Exception {
        StompSession session = connect();
        BlockingQueue<ChatMessageResponse> received = new LinkedBlockingQueue<>();

        session.subscribe("/topic/room." + chatRoom.getId(), new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatMessageResponse.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                received.add((ChatMessageResponse) payload);
            }
        });
        Thread.sleep(200); // let the subscription register server-side before sending

        ChatMessageRequest request = new ChatMessageRequest();
        request.setChatRoomId(chatRoom.getId());
        request.setContent("Anyone still up for the study session?");
        session.send("/app/chat.send", request);

        ChatMessageResponse result = received.poll(5, TimeUnit.SECONDS);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo("Anyone still up for the study session?");
        assertThat(result.getChatRoomId()).isEqualTo(chatRoom.getId());

        session.disconnect();
    }

    @Test
    void adminBroadcast_deliversLiveToSubscribedClient() throws Exception {
        StompSession session = connect();
        BlockingQueue<Object> received = new LinkedBlockingQueue<>();

        session.subscribe("/topic/broadcast", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Object.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                received.add(payload);
            }
        });
        Thread.sleep(200);

        notificationService.broadcastToAll("Campus closure", "Classes cancelled tomorrow due to weather.");

        Object result = received.poll(5, TimeUnit.SECONDS);
        assertThat(result).isNotNull();

        session.disconnect();
    }
}
