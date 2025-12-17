package com.brainsync.domain.group.service;

import com.brainsync.domain.chatting.mapper.ChatRoomMapper;
import com.brainsync.global.util.Base62Convertor;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 채팅방 입장 코드 생성기
 *
 * 사용 예시:
 * <pre>
 * ChatRoom chatRoom = ChatRoom.builder()
 *     .entryCode(inviteTokenGenerator.generateUniqueEntryCode())  // 8자리 고유 코드
 *     .name("스터디 그룹")
 *     .startChattingTime(LocalDateTime.now())
 *     .build();
 * chatRoomMapper.insert(chatRoom);
 * </pre>
 */
@Component
@RequiredArgsConstructor
public class InviteTokenGenerator {

	private static final int MAX_RETRY_COUNT = 3;
	private static final int ENTRY_CODE_LENGTH = 8;

	private final ChatRoomMapper chatRoomMapper;

	public String generateUniqueEntryCode() {
		String entryCode;

		for (int attempt = 0; attempt < MAX_RETRY_COUNT; attempt++) {
			String base62 = Base62Convertor.uuidToBase62(UUID.randomUUID());
			entryCode = base62.substring(0, Math.min(ENTRY_CODE_LENGTH, base62.length()));

			if (entryCode.length() < ENTRY_CODE_LENGTH) {
				entryCode = String.format("%-" + ENTRY_CODE_LENGTH + "s", entryCode).replace(' ', '0');
			}

			if (chatRoomMapper.findByEntryCode(entryCode) == null) {
				return entryCode;
			}
		}
		throw new IllegalStateException(
			"Failed to generate unique entry code after " + MAX_RETRY_COUNT + " attempts");
	}
}
