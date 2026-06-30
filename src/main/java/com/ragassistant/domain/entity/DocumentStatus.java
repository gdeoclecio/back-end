package com.ragassistant.domain.entity;

public enum DocumentStatus {
    PENDING,
    PARSING,
    CHUNKING,
    EMBEDDING,
    DONE,
    FAILED
}
