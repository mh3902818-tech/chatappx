package chatapp.model;

import java.time.LocalDateTime;

public class Message {
    private int messageID;
    private int roomID;
    private int senderID;
    private String content;
    private String messageType;
    private LocalDateTime sentAt;
    private boolean isDeleted;
    private String senderUsername;
    private String senderFullName;

    public Message() {}

    public Message(int roomID, int senderID, String content) {
        this.roomID      = roomID;
        this.senderID    = senderID;
        this.content     = content;
        this.messageType = "text";
    }

    // Getters & Setters
    public int getMessageID()                    { return messageID; }
    public void setMessageID(int id)             { this.messageID = id; }
    public int getRoomID()                       { return roomID; }
    public void setRoomID(int id)                { this.roomID = id; }
    public int getSenderID()                     { return senderID; }
    public void setSenderID(int id)              { this.senderID = id; }
    public String getContent()                   { return content; }
    public void setContent(String c)             { this.content = c; }
    public String getMessageType()               { return messageType; }
    public void setMessageType(String t)         { this.messageType = t; }
    public LocalDateTime getSentAt()             { return sentAt; }
    public void setSentAt(LocalDateTime t)       { this.sentAt = t; }
    public boolean isDeleted()                   { return isDeleted; }
    public void setDeleted(boolean d)            { this.isDeleted = d; }
    public String getSenderUsername()            { return senderUsername; }
    public void setSenderUsername(String u)      { this.senderUsername = u; }
    public String getSenderFullName()            { return senderFullName; }
    public void setSenderFullName(String n)      { this.senderFullName = n; }
}
