package com.brainsync.api.group.controller;


import com.brainsync.api.group.dto.MyGroupsResponse;
import com.brainsync.domain.group.service.GroupService;
import com.brainsync.global.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/group")
public class GroupController {

    private final GroupService groupService;

    @GetMapping("/{userId}")
    public ApiResponse<List<MyGroupsResponse>> getGroupList(@PathVariable Long userId) {
        List<MyGroupsResponse> chatRoomDto = groupService.getGroupList(userId).stream()
                .map(MyGroupsResponse::of)
                .toList();
        return ApiResponse.ok(chatRoomDto);
    }
}
