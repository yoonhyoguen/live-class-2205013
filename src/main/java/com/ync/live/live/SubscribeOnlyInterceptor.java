package com.ync.live.live;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ChannelInterceptor;

// 클라이언트는 정해진 토픽 구독만 가능. 직접 방송과 와일드카드 구독은 거부한다
public class SubscribeOnlyInterceptor implements ChannelInterceptor {

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        SimpMessageType type = SimpMessageHeaderAccessor.getMessageType(message.getHeaders());
        if (type == SimpMessageType.MESSAGE) {
            throw new MessageDeliveryException(message, "클라이언트는 메시지를 보낼 수 없습니다");
        }
        if (type == SimpMessageType.SUBSCRIBE) {
            String destination = SimpMessageHeaderAccessor.getDestination(message.getHeaders());
            if (destination == null || !destination.matches(Topics.SUBSCRIBE_PATTERN)) {
                throw new MessageDeliveryException(message, "구독할 수 없는 토픽입니다");
            }
        }
        return message;
    }
}
