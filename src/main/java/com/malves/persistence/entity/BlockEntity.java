package com.malves.persistence.entity;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class BlockEntity {

    private Long id;
    private OffsetDateTime blockeAt;
    private String blockReason;
    private OffsetDateTime unblockeAt;
    private String unblockReason;
}
