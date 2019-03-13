package net.minecraft.text;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum MessageType {
    CHAT((byte)0, false),
    SYSTEM((byte)1, true),
    GAME_INFO((byte)2, true);

    private final byte id;
    private final boolean f_09318626;

    MessageType(byte b, boolean bl) {
        this.id = b;
        this.f_09318626 = bl;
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

    @Environment(EnvType.CLIENT)
    public boolean m_58142419() {
        return this.f_09318626;
    }
}

