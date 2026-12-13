package com.interviewer.room.service;

import com.interviewer.room.config.LiveKitProperties;
import io.livekit.server.AccessToken;
import io.livekit.server.CanPublish;
import io.livekit.server.CanPublishData;
import io.livekit.server.CanSubscribe;
import io.livekit.server.RoomJoin;
import io.livekit.server.RoomName;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Mints scoped LiveKit WebRTC JWT access tokens for interview rooms.
 */
@Service
public class LiveKitTokenService {

    private final LiveKitProperties props;

    public LiveKitTokenService(LiveKitProperties props) {
        this.props = props;
    }

    public String createParticipantToken(UUID userId, String displayName, String roomName) {
        AccessToken token = new AccessToken(props.getApiKey(), props.getApiSecret());
        token.setIdentity(userId.toString());
        token.setName(displayName != null && !displayName.isBlank() ? displayName : "Candidate");
        token.setTtl(props.getTokenTtlSeconds() * 1000L);
        token.addGrants(
                new RoomJoin(true),
                new RoomName(roomName),
                new CanPublish(true),
                new CanSubscribe(true),
                new CanPublishData(true));
        return token.toJwt();
    }

    public String getLiveKitUrl() {
        return props.getUrl();
    }
}
