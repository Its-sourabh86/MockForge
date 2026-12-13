package com.interviewer.room.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe binding for {@code app.room.*} Redis concurrency & waiting-room settings.
 */
@Component
@ConfigurationProperties(prefix = "app.room")
public class RoomProperties {

    private int maxActiveRooms = 5;
    private int turnTtlSeconds = 45;
    private int activeTtlSeconds = 1800;

    public int getMaxActiveRooms() {
        return maxActiveRooms;
    }

    public void setMaxActiveRooms(int maxActiveRooms) {
        this.maxActiveRooms = maxActiveRooms;
    }

    public int getTurnTtlSeconds() {
        return turnTtlSeconds;
    }

    public void setTurnTtlSeconds(int turnTtlSeconds) {
        this.turnTtlSeconds = turnTtlSeconds;
    }

    public int getActiveTtlSeconds() {
        return activeTtlSeconds;
    }

    public void setActiveTtlSeconds(int activeTtlSeconds) {
        this.activeTtlSeconds = activeTtlSeconds;
    }
}
