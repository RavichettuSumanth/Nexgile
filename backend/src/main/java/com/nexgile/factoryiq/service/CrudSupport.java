package com.nexgile.factoryiq.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexgile.factoryiq.entity.BaseEntity;
import com.nexgile.factoryiq.entity.CustomerScoped;
import com.nexgile.factoryiq.entity.StatusHistory;
import com.nexgile.factoryiq.entity.StatusTracked;
import com.nexgile.factoryiq.repository.StatusHistoryRepository;
import com.nexgile.factoryiq.security.AppUser;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Shared tools handed to every CrudService: JSON mapper, validator, transactions, history, notifications. */
@Component
public class CrudSupport {
    public final ObjectMapper mapper;
    public final Validator validator;
    public final TransactionTemplate tx;
    private final StatusHistoryRepository history;
    private final NotificationService notifications;
    private final Map<String, CrudService<?>> registry = new ConcurrentHashMap<>();

    public CrudSupport(ObjectMapper mapper, Validator validator, TransactionTemplate tx,
                       StatusHistoryRepository history, NotificationService notifications) {
        this.mapper = mapper;
        this.validator = validator;
        this.tx = tx;
        this.history = history;
        this.notifications = notifications;
    }

    /** Controllers register their service under the URL name, e.g. "ncr" - used by CSV import/export and global search. */
    public void register(String name, CrudService<?> service) {
        registry.put(name, service);
    }

    public CrudService<?> service(String name) {
        return registry.get(name);
    }

    public Map<String, CrudService<?>> services() {
        return registry;
    }

    /** Called after every create/update: audit trail of status changes + event-triggered notifications. */
    public void afterSave(BaseEntity e, String oldStatus, boolean isNew, AppUser user) {
        if (e instanceof StatusTracked st && (isNew || !Objects.equals(oldStatus, st.getStatus()))) {
            StatusHistory h = new StatusHistory();
            h.setEntityType(e.getClass().getSimpleName());
            h.setEntityId(e.getId());
            h.setOldStatus(oldStatus);
            h.setNewStatus(st.getStatus());
            h.setNote(isNew ? "Created" : "Status changed");
            h.setChangedBy(user == null ? "system" : user.fullName());
            if (e instanceof CustomerScoped cs) h.setCustomerId(cs.getCustomerId());
            history.save(h);
        }
        notifications.onSaved(e, isNew);
    }
}
