package com.ync.live.live;

import com.ync.live.session.ParticipantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// 지금 화면을 열어 둔 학생 수. 웹소켓 연결 기준이라 시간이 지나도 줄지 않고,
// 끊긴 연결은 하트비트로 정리되며, 서버를 다시 켜도 재연결되면 다시 채워진다
@Component
@RequiredArgsConstructor
public class Presence {

    private final SimpMessagingTemplate ws;
    private final ParticipantRepository participants;

    private final Map<String, Entry> bySocket = new HashMap<>();
    private final Map<String, Map<UUID, Integer>> byCode = new HashMap<>();
    private long version;

    private record Entry(String code, UUID participantId) {
    }

    public record Online(int count, long version) {
    }

    @EventListener
    public void onSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor headers = StompHeaderAccessor.wrap(event.getMessage());
        String code = Topics.statusCode(headers.getDestination());
        UUID participantId = parse(headers.getFirstNativeHeader("participant"));
        if (code == null || participantId == null) return;
        if (!participants.existsInOpenSession(participantId, code)) return;
        add(headers.getSessionId(), new Entry(code, participantId));
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        remove(event.getSessionId());
    }

    public synchronized Online of(String code) {
        return new Online(byCode.getOrDefault(code, Map.of()).size(), version);
    }

    // 같은 학생이 탭을 여러 개 열어도 1명
    private synchronized void add(String socket, Entry entry) {
        if (bySocket.putIfAbsent(socket, entry) != null) return;
        Map<UUID, Integer> online = byCode.computeIfAbsent(entry.code(), k -> new HashMap<>());
        if (online.merge(entry.participantId(), 1, Integer::sum) == 1) send(entry.code());
    }

    private synchronized void remove(String socket) {
        Entry entry = bySocket.remove(socket);
        if (entry == null) return;
        Map<UUID, Integer> online = byCode.get(entry.code());
        online.computeIfPresent(entry.participantId(), (k, n) -> n == 1 ? null : n - 1);
        if (online.containsKey(entry.participantId())) return;
        if (online.isEmpty()) byCode.remove(entry.code());
        send(entry.code());
    }

    private void send(String code) {
        version++;
        ws.convertAndSend(Topics.status(code), new OnlineChanged("ONLINE", of(code).count(), version));
    }

    private static UUID parse(String value) {
        try {
            return value == null ? null : UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
