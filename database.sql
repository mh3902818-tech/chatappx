-- =============================================
-- DATABASE: ChatAppDB
-- SQL Server Script
-- =============================================

CREATE DATABASE ChatAppDB;
GO

USE ChatAppDB;
GO

-- BẢNG NGƯỜI DÙNG
CREATE TABLE Users (
    UserID      INT IDENTITY(1,1) PRIMARY KEY,
    Username    NVARCHAR(50)  NOT NULL UNIQUE,
    Password    NVARCHAR(255) NOT NULL,
    FullName    NVARCHAR(100) NOT NULL,
    Email       NVARCHAR(100),
    Avatar      NVARCHAR(255) DEFAULT 'default.png',
    Status      NVARCHAR(20)  DEFAULT 'offline',  -- online / offline
    CreatedAt   DATETIME      DEFAULT GETDATE(),
    IsActive    BIT           DEFAULT 1
);
GO

-- BẢNG PHÒNG CHAT
CREATE TABLE ChatRooms (
    RoomID      INT IDENTITY(1,1) PRIMARY KEY,
    RoomName    NVARCHAR(100) NOT NULL,
    Description NVARCHAR(255),
    CreatedBy   INT FOREIGN KEY REFERENCES Users(UserID),
    CreatedAt   DATETIME DEFAULT GETDATE(),
    IsActive    BIT      DEFAULT 1
);
GO

-- BẢNG THÀNH VIÊN PHÒNG CHAT
CREATE TABLE RoomMembers (
    MemberID  INT IDENTITY(1,1) PRIMARY KEY,
    RoomID    INT FOREIGN KEY REFERENCES ChatRooms(RoomID),
    UserID    INT FOREIGN KEY REFERENCES Users(UserID),
    JoinedAt  DATETIME DEFAULT GETDATE(),
    Role      NVARCHAR(20) DEFAULT 'member'  -- admin / member
);
GO

-- BẢNG TIN NHẮN
CREATE TABLE Messages (
    MessageID   INT IDENTITY(1,1) PRIMARY KEY,
    RoomID      INT FOREIGN KEY REFERENCES ChatRooms(RoomID),
    SenderID    INT FOREIGN KEY REFERENCES Users(UserID),
    Content     NVARCHAR(MAX) NOT NULL,
    MessageType NVARCHAR(20)  DEFAULT 'text',  -- text / image / file
    SentAt      DATETIME      DEFAULT GETDATE(),
    IsDeleted   BIT           DEFAULT 0
);
GO

-- =============================================
-- DỮ LIỆU MẪU
-- =============================================

INSERT INTO Users (Username, Password, FullName, Email, Status) VALUES
('admin',   'admin123',   N'Quản trị viên', 'admin@chat.com',   'online'),
('user1',   'user123',    N'Nguyễn Văn A',  'user1@chat.com',   'offline'),
('user2',   'user123',    N'Trần Thị B',    'user2@chat.com',   'offline'),
('user3',   'user123',    N'Lê Văn C',      'user3@chat.com',   'offline');
GO

INSERT INTO ChatRooms (RoomName, Description, CreatedBy) VALUES
(N'Phòng chung',     N'Phòng chat dành cho tất cả mọi người', 1),
(N'Nhóm học tập',    N'Thảo luận bài vở',                     1),
(N'Giải trí',        N'Tán gẫu vui vẻ',                       2);
GO

INSERT INTO RoomMembers (RoomID, UserID, Role) VALUES
(1, 1, 'admin'), (1, 2, 'member'), (1, 3, 'member'), (1, 4, 'member'),
(2, 1, 'admin'), (2, 2, 'member'), (2, 3, 'member'),
(3, 2, 'admin'), (3, 3, 'member'), (3, 4, 'member');
GO

INSERT INTO Messages (RoomID, SenderID, Content) VALUES
(1, 1, N'Chào mừng đến với phòng chat!'),
(1, 2, N'Xin chào mọi người!'),
(1, 3, N'Hello các bạn!');
GO

-- =============================================
-- STORED PROCEDURES
-- =============================================

-- Đăng nhập
CREATE PROCEDURE sp_Login
    @Username NVARCHAR(50),
    @Password NVARCHAR(255)
AS BEGIN
    SELECT UserID, Username, FullName, Email, Status
    FROM Users
    WHERE Username = @Username AND Password = @Password AND IsActive = 1;
END;
GO

-- Cập nhật trạng thái online/offline
CREATE PROCEDURE sp_UpdateStatus
    @UserID INT,
    @Status NVARCHAR(20)
AS BEGIN
    UPDATE Users SET Status = @Status WHERE UserID = @UserID;
END;
GO

-- Lấy tin nhắn theo phòng
CREATE PROCEDURE sp_GetMessages
    @RoomID INT
AS BEGIN
    SELECT m.MessageID, m.Content, m.SentAt, m.MessageType,
           u.Username, u.FullName
    FROM Messages m
    JOIN Users u ON m.SenderID = u.UserID
    WHERE m.RoomID = @RoomID AND m.IsDeleted = 0
    ORDER BY m.SentAt ASC;
END;
GO
