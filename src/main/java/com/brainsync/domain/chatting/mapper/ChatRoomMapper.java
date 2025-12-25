package com.brainsync.domain.chatting.mapper;

import com.brainsync.domain.chatting.entity.ChatRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatRoomMapper {

    /**
     * 채팅방 전체 조회
     */
    List<ChatRoom> findAll();

    /**
     * ID로 채팅방 조회
     */
    ChatRoom findById(@Param("id") Long id);

    /**
     * 입장 코드로 채팅방 조회
     */
    ChatRoom findByEntryCode(@Param("entryCode") String entryCode);

    /**
     * 채팅방 생성
     */
    int insert(ChatRoom chatRoom);

    /**
     * 채팅방 정보 수정
     */
    int update(ChatRoom chatRoom);

    /**
     * 채팅방 삭제
     */
    int deleteById(@Param("id") Long id);

    /**
     * ID 리스트로 채팅방 여러 개 조회
     */
    List<ChatRoom> findAllByIds(@Param("ids") List<Long> ids);

    /**
     * 채팅방 product 필드 수정
     */
    int updateProduct(@Param("id") Long id, @Param("product") String product);

    /**
     * 요약 상태를 원자적으로 IN_PROGRESS로 변경
     * @return 영향을 받은 행의 수 (1이면 성공, 0이면 실패)
     */
    int atomicSetStatusInProgress(@Param("id") Long id);
}

