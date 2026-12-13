package com.interviewer.room.controller;

import com.interviewer.common.response.ApiResponse;
import com.interviewer.room.dto.WaitingRoomResponse;
import com.interviewer.room.service.WaitingRoomService;
import com.interviewer.security.SecurityUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final WaitingRoomService waitingRoomService;

    public RoomController(WaitingRoomService waitingRoomService) {
        this.waitingRoomService = waitingRoomService;
    }

    @PostMapping("/wait")
    public ResponseEntity<ApiResponse<WaitingRoomResponse>> waitForSlot(
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(waitingRoomService.waitOrReserve(currentUser.getId())));
    }

    @PostMapping("/leave")
    public ResponseEntity<ApiResponse<WaitingRoomResponse>> leaveRoom(
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(waitingRoomService.leave(currentUser.getId())));
    }
}
