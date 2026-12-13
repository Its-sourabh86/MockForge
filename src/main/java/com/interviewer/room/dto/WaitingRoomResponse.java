package com.interviewer.room.dto;

/**
 * Response returned by {@code POST /api/rooms/wait} and {@code POST /api/rooms/leave}.
 */
public record WaitingRoomResponse(
        String status,
        long position,
        long queueSize,
        long activeRooms,
        int maxRooms,
        long turnExpiresInSeconds) {
}
