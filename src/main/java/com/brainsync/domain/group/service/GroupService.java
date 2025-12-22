package com.brainsync.domain.group.service;

import com.brainsync.domain.chatting.entity.ChatRoom;
import com.brainsync.domain.chatting.enums.TimeLimitType;
import com.brainsync.domain.chatting.mapper.ChatRoomMapper;
import com.brainsync.domain.group.dto.ChatRoomDto;
import com.brainsync.domain.group.entity.ChatRoomUser;
import com.brainsync.domain.group.mapper.ChatRoomUserMapper;
import com.brainsync.global.exception.AlreadyJoinedChatRoomException;
import com.brainsync.global.exception.ChatRoomNotStartedException;
import com.brainsync.global.exception.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupService {

    private final ChatRoomUserMapper chatRoomUserMapper;
    private final ChatRoomMapper chatRoomMapper;
    private final InviteTokenGenerator inviteTokenGenerator;

    public List<ChatRoomDto> getGroupList(Long userId) {
        List<Long> chatRoomIds = chatRoomUserMapper.findByUserId(userId).stream()
                .map(ChatRoomUser::getChattingRoomsId)
                .toList();

        // 채팅방이 없으면 빈 리스트 반환
        if (chatRoomIds.isEmpty()) {
            return List.of();
        }

        List<ChatRoom> chatRooms = chatRoomMapper.findAllByIds(chatRoomIds);
        return chatRooms.stream()
                .map(ChatRoomDto::of)
                .sorted(Comparator.comparing(
                        ChatRoomDto::getStartChattingTime,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public ChatRoomDto createChatRoom(String name, LocalDateTime startTime, TimeLimitType timeLimit, Long userId) {
        String entryCode = inviteTokenGenerator.generateUniqueEntryCode();

        ChatRoom chatRoom = ChatRoom.builder()
                .entryCode(entryCode)
                .name(name)
                .startChattingTime(startTime)
                .timeLimit(timeLimit)
                .build();

        chatRoomMapper.insert(chatRoom);

        ChatRoomUser chatRoomUser = ChatRoomUser.builder()
                .usersId(userId)
                .chattingRoomsId(chatRoom.getId())
                .build();

        chatRoomUserMapper.insert(chatRoomUser);

        return ChatRoomDto.of(chatRoom);
    }

    public ChatRoomDto getChatRoomDetail(Long chatRoomId) {
        ChatRoom chatRoom = chatRoomMapper.findById(chatRoomId);
        if (chatRoom == null) {
            throw new EntityNotFoundException("존재하지 않는 채팅방입니다. ID: " + chatRoomId);
        }

        ChatRoomDto chatRoomDto = ChatRoomDto.of(chatRoom);

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(chatRoom.getStartChattingTime())) {
            throw new ChatRoomNotStartedException("채팅방이 아직 시작되지 않았습니다.");
        }

        return chatRoomDto;
    }

    @Transactional
    public ChatRoomDto joinChatRoom(String entryCode, Long userId) {
        ChatRoom chatRoom = chatRoomMapper.findByEntryCode(entryCode);
        if (chatRoom == null) {
            throw new EntityNotFoundException("존재하지 않는 입장 코드입니다: " + entryCode);
        }

        // 이미 참여 중인지 확인
        List<ChatRoomUser> existingMembers = chatRoomUserMapper.findByChatRoomId(chatRoom.getId());
        boolean alreadyJoined = existingMembers.stream()
                .anyMatch(member -> member.getUsersId().equals(userId));

        if (alreadyJoined) {
            throw new AlreadyJoinedChatRoomException("이미 참여 중인 채팅방입니다.");
        }

        // 채팅방에 사용자 추가
        ChatRoomUser chatRoomUser = ChatRoomUser.builder()
                .usersId(userId)
                .chattingRoomsId(chatRoom.getId())
                .build();

        chatRoomUserMapper.insert(chatRoomUser);

        return ChatRoomDto.of(chatRoom);
    }
}
