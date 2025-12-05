package com.brainsync.domain.group.mapper;

import com.brainsync.domain.group.entity.ChatRoomUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatRoomUserMapper {

    /**
     * 사용자의 채팅방 목록 조회
     */
    List<ChatRoomUser> findByUserId(@Param("userId") Long userId);

    /**
     * 채팅방의 사용자 목록 조회
     */
    List<ChatRoomUser> findByChatRoomId(@Param("chatRoomId") Long chatRoomId);

    /**
     * 채팅방-사용자 관계 생성
     */
    int insert(ChatRoomUser chatRoomUser);

    /**
     * 채팅방에서 사용자 제거
     */
    int delete(@Param("chatRoomId") Long chatRoomId, @Param("userId") Long userId);
}

