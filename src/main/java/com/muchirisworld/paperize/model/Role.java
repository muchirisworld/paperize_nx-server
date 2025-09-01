package com.muchirisworld.paperize.model;

import lombok.Data;

import java.sql.Timestamp;
import java.util.UUID;

@Data
public class Role {

    private UUID id;
    private String name;
    private String description;
    private Timestamp createdAt;

}
