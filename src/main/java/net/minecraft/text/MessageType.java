package net.minecraft.text;

public enum MessageType {
    CHAT((byte)0),
    SYSTEM((byte)1),
    GAME_INFO((byte)2);

    private final byte id;

    MessageType(byte b) {
        this.id = b;
    }

    public byte getId() {
        return this.id;
    }

    public static MessageType byId(byte b) {
        for (MessageType messageType : values()) {
            if (b == messageType.id) {
                return messageType;
            }
        }

        return CHAT;
    }
}

