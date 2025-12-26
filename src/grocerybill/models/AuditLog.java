package grocerybill.models;

import java.time.LocalDateTime;

public class AuditLog {
    private long id;
    private long userId;           // Foreign key to User
    private String action;         // e.g., "CREATE", "UPDATE", "DELETE"
    private String entity;         // Table name or entity name
    private long entityId;         // ID of the affected record
    private String oldData;        // JSON string
    private String newData;        // JSON string
    private LocalDateTime createdAt;

    // Default constructor
    public AuditLog() {}

    // Parameterized constructor
    public AuditLog(long id, long userId, String action, String entity, long entityId,
                    String oldData, String newData, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.oldData = oldData;
        this.newData = newData;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntity() {
        return entity;
    }

    public void setEntity(String entity) {
        this.entity = entity;
    }

    public long getEntityId() {
        return entityId;
    }

    public void setEntityId(long entityId) {
        this.entityId = entityId;
    }

    public String getOldData() {
        return oldData;
    }

    public void setOldData(String oldData) {
        this.oldData = oldData;
    }

    public String getNewData() {
        return newData;
    }

    public void setNewData(String newData) {
        this.newData = newData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", action='" + action + '\'' +
                ", entity='" + entity + '\'' +
                ", entityId=" + entityId +
                ", oldData='" + oldData + '\'' +
                ", newData='" + newData + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
