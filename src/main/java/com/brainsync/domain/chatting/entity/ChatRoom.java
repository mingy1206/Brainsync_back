package com.brainsync.domain.chatting.entity;

import com.brainsync.domain.chatting.enums.SummaryStatus;
import com.brainsync.domain.chatting.enums.TimeLimitType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRoom {
    private Long id;
    private String entryCode;
    private String name;
    private LocalDateTime startChattingTime;
    private TimeLimitType timeLimit; // ENUM
    private String product;
    private SummaryStatus summaryStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
