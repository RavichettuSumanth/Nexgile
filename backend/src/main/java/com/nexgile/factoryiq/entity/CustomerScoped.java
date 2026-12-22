package com.nexgile.factoryiq.entity;

/** Rows that belong to one customer account. External users only ever see their own customer's rows. */
public interface CustomerScoped {
    Long getCustomerId();
    void setCustomerId(Long customerId);
}
