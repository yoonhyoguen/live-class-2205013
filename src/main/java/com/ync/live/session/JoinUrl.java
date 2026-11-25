package com.ync.live.session;

import com.ync.live.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.DatagramSocket;
import java.net.InetAddress;

// 휴대폰에서 접속할 주소 (같은 Wi-Fi의 PC IP)
@Component
@RequiredArgsConstructor
public class JoinUrl {

    private final AppProperties props;

    @Value("${server.port}")
    private int port;

    public String get() {
        if (props.publicUrl() != null && !props.publicUrl().isBlank()) {
            return props.publicUrl() + "/join";
        }
        return "http://" + localIp() + ":" + port + "/join";
    }

    // UDP connect는 실제 패킷을 보내지 않고 사용할 네트워크만 고른다
    private String localIp() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 53);
            return socket.getLocalAddress().getHostAddress();
        } catch (Exception e) {
            return "localhost";
        }
    }
}
