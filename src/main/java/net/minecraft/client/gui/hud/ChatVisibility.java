package net.minecraft.client.gui.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum ChatVisibility {
    FULL(0, "options.chat.visibility.full"),
    SYSTEM(1, "options.chat.visibility.system"),
    HIDDEN(2, "options.chat.visibility.hidden");

    private static final ChatVisibility[] TYPE = new ChatVisibility[values().length];
    private final int id;
    private final String key;

    ChatVisibility(int var3, String var4) {
        this.id = var3;
        this.key = var4;
    }

    public int getId() {
        return this.id;
    }

    public static ChatVisibility get(int var0) {
        return TYPE[var0 % TYPE.length];
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    static {
        for (ChatVisibility var3 : values()) {
            TYPE[var3.id] = var3;
        }
    }
}

