package chatapp.model;

import java.time.LocalDateTime;

public class ChatRoom {
    private int roomID;
    private String roomName;
    private String description;
    private int createdBy;
    private LocalDateTime createdAt;
    private boolean isActive;

    public ChatRoom() {}

    public ChatRoom(String roomName, String description, int createdBy) {
        this.roomName    = roomName;
        this.description = description;
        this.createdBy   = createdBy;
        this.isActive    = true;
    }

    public int getRoomID()                   { return roomID; }
    public void setRoomID(int id)            { this.roomID = id; }
    public String getRoomName()              { return roomName; }
    public void setRoomName(String n)        { this.roomName = n; }
    public String getDescription()           { return description; }
    public void setDescription(String d)     { this.description = d; }
    public int getCreatedBy()                { return createdBy; }
    public void setCreatedBy(int id)         { this.createdBy = id; }
    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime t){ this.createdAt = t; }
    public boolean isActive()               { return isActive; }
    public void setActive(boolean a)         { this.isActive = a; }

    @Override
    public String toString() { return roomName; }
}
