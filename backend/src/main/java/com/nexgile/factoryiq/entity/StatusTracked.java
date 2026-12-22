package com.nexgile.factoryiq.entity;

/** Entities with a status column; every status change is written to the status_history table. */
public interface StatusTracked {
    String getStatus();
}
