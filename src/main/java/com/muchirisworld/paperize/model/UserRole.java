package com.muchirisworld.paperize.model;

import lombok.Data;

import java.sql.Timestamp;
import java.util.UUID;

@Data
public class UserRole {

    private UUID userId;
    private UUID roleId;
    private Timestamp grantedAt;
    private UUID grantedBy;

}
