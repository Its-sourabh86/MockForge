package com.interviewer.room.service;

import com.interviewer.room.config.RoomProperties;
import com.interviewer.room.dto.WaitingRoomResponse;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

/**
 * Redis-backed concurrency cap and FIFO waiting room for live interview calls.
 */
@Service
public class WaitingRoomService {

    private static final String ACTIVE_ROOMS_KEY = "active_rooms";
    private static final String ROOM_QUEUE_KEY = "room_queue";
    private static final String TURN_KEY_PREFIX = "turn_s:";

    private final StringRedisTemplate redis;
    private final RoomProperties props;

    public WaitingRoomService(StringRedisTemplate redis, RoomProperties props) {
        this.redis = redis;
        this.props = props;
    }

    public WaitingRoomResponse waitOrReserve(UUID userId) {
        String member = userId.toString();
        long now = System.currentTimeMillis();

        ZSetOperations<String, String> zset = redis.opsForZSet();

        // Purge expired active rooms so crashed sessions never permanently leak slots.
        zset.removeRangeByScore(ACTIVE_ROOMS_KEY, 0, now);

        long activeCount = sizeOf(zset.zCard(ACTIVE_ROOMS_KEY));
        long queueSize = sizeOf(zset.zCard(ROOM_QUEUE_KEY));

        // If user already holds a valid 45s reservation, return its remaining TTL.
        String turnKey = TURN_KEY_PREFIX + member;
        Long existingTtl = redis.getExpire(turnKey);
        if (existingTtl != null && existingTtl > 0) {
            return new WaitingRoomResponse(
                    "READY",
                    0,
                    queueSize,
                    activeCount,
                    props.getMaxActiveRooms(),
                    existingTtl);
        }

        boolean slotAvailable = activeCount < props.getMaxActiveRooms();
        Long currentRank = zset.rank(ROOM_QUEUE_KEY, member);

        if (slotAvailable && (queueSize == 0 || (currentRank != null && currentRank == 0))) {
            zset.remove(ROOM_QUEUE_KEY, member);
            redis.opsForValue().set(
                    turnKey,
                    "reserved",
                    Duration.ofSeconds(props.getTurnTtlSeconds()));
            long updatedQueue = sizeOf(zset.zCard(ROOM_QUEUE_KEY));
            return new WaitingRoomResponse(
                    "READY",
                    0,
                    updatedQueue,
                    activeCount,
                    props.getMaxActiveRooms(),
                    props.getTurnTtlSeconds());
        }

        // Otherwise join FIFO queue if not already queued.
        if (currentRank == null) {
            zset.addIfAbsent(ROOM_QUEUE_KEY, member, now);
            currentRank = zset.rank(ROOM_QUEUE_KEY, member);
        }

        long position = currentRank != null ? currentRank + 1 : 1;
        long updatedQueue = sizeOf(zset.zCard(ROOM_QUEUE_KEY));

        return new WaitingRoomResponse(
                "WAITING",
                position,
                updatedQueue,
                activeCount,
                props.getMaxActiveRooms(),
                0);
    }

    public void markRoomActive(UUID userId) {
        String member = userId.toString();
        long expiresAt = System.currentTimeMillis() + (props.getActiveTtlSeconds() * 1000L);
        redis.opsForZSet().add(ACTIVE_ROOMS_KEY, member, expiresAt);
        redis.opsForZSet().remove(ROOM_QUEUE_KEY, member);
        redis.delete(TURN_KEY_PREFIX + member);
    }

    public WaitingRoomResponse leave(UUID userId) {
        String member = userId.toString();
        ZSetOperations<String, String> zset = redis.opsForZSet();
        zset.remove(ROOM_QUEUE_KEY, member);
        zset.remove(ACTIVE_ROOMS_KEY, member);
        redis.delete(TURN_KEY_PREFIX + member);

        long activeCount = sizeOf(zset.zCard(ACTIVE_ROOMS_KEY));
        long queueSize = sizeOf(zset.zCard(ROOM_QUEUE_KEY));
        return new WaitingRoomResponse(
                "LEFT",
                0,
                queueSize,
                activeCount,
                props.getMaxActiveRooms(),
                0);
    }

    public Set<String> getActiveUserIds() {
        Set<String> members = redis.opsForZSet().range(ACTIVE_ROOMS_KEY, 0, -1);
        return members == null ? Set.of() : members;
    }

    private long sizeOf(Long value) {
        return value == null ? 0L : value;
    }
}
