package net.minecraft.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public enum PlayerEntity__ChatVisibility {
    FULL(0, "options.chat.visibility.full"),
    SYSTEM(1, "options.chat.visibility.system"),
    HIDDEN(2, "options.chat.visibility.hidden");

    private static final PlayerEntity__ChatVisibility[] ALL = new PlayerEntity__ChatVisibility[values().length];
    private final int index;
    private final String id;

    PlayerEntity__ChatVisibility(int var3, String var4) {
        this.index = var3;
        this.id = var4;
    }

    public int getIndex() {
        return this.index;
    }

    public static PlayerEntity__ChatVisibility byIndex(int var0) {
        return ALL[var0 % ALL.length];
    }

    @Environment(EnvType.CLIENT)
    public String getId() {
        return this.id;
    }

    static {
        for (PlayerEntity__ChatVisibility var3 : values()) {
            ALL[var3.index] = var3;
        }
    }
}

