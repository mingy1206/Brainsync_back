package com.brainsync.api.group.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brainsync.api.group.dto.ChatRoomDetailResponse;
import com.brainsync.api.group.dto.CreateChatRoomRequest;
import com.brainsync.api.group.dto.CreateChatRoomResponse;
import com.brainsync.api.group.dto.JoinChatRoomRequest;
import com.brainsync.api.group.dto.JoinChatRoomResponse;
import com.brainsync.api.group.dto.MyGroupsResponse;
import com.brainsync.domain.group.dto.ChatRoomDto;
import com.brainsync.domain.group.service.GroupService;
import com.brainsync.global.response.ApiResponse;
import com.brainsync.global.util.SecurityUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Group", description = "채팅방 그룹 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

    private final GroupService groupService;

    @Operation(summary = "내 채팅방 목록 조회", description = "사용자가 참여 중인 채팅방 목록을 조회합니다")
    @GetMapping
    public ApiResponse<List<MyGroupsResponse>> getGroupList() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<MyGroupsResponse> chatRoomDto = groupService.getGroupList(userId).stream()
                .map(MyGroupsResponse::of)
                .toList();
        return ApiResponse.ok(chatRoomDto);
    }

    @Operation(summary = "채팅방 생성", description = "새로운 채팅방을 생성합니다. 생성자는 자동으로 채팅방 멤버로 추가됩니다.")
    @PostMapping
    public ApiResponse<CreateChatRoomResponse> createChatRoom(
            @Valid @RequestBody CreateChatRoomRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        ChatRoomDto response = groupService.createChatRoom(
                request.name(),
                request.startChattingTime(),
                request.timeLimit(),
                userId
        );
        return ApiResponse.ok(CreateChatRoomResponse.of(response));
    }

    @Operation(
            summary = "채팅방 상세 정보 조회",
            description = "채팅방 ID로 상세 정보를 조회합니다. 채팅방이 시작되지 않았다면 예외가 발생합니다."
    )
    @GetMapping("/room/{chatRoomId}")
    public ApiResponse<ChatRoomDetailResponse> getChatRoomDetail(@PathVariable Long chatRoomId) {
        ChatRoomDto chatRoomDto = groupService.getChatRoomDetail(chatRoomId);
        return ApiResponse.ok(ChatRoomDetailResponse.of(chatRoomDto));
    }

    @Operation(
            summary = "채팅방 참여",
            description = "입장 코드(entryCode)로 채팅방에 참여합니다. 이미 참여 중인 경우 예외가 발생합니다."
    )
    @PostMapping("/join")
    public ApiResponse<JoinChatRoomResponse> joinChatRoom(
            @Valid @RequestBody JoinChatRoomRequest request) {
        Long userId = SecurityUtil.getCurrentUserId();
        ChatRoomDto chatRoomDto = groupService.joinChatRoom(
                request.entryCode(),
                userId
        );
        return ApiResponse.ok(JoinChatRoomResponse.of(chatRoomDto));
    }
}
