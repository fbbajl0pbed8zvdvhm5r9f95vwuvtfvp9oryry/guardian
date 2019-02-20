package net.minecraft.entity.living.player;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

public enum ChatVisibility {
    FULL(0, "options.chat.visibility.full"),
    SYSTEM(1, "options.chat.visibility.system"),
    HIDDEN(2, "options.chat.visibility.hidden");

    private static final ChatVisibility[] BY_ID = Arrays.stream(values()).sorted(Comparator.comparingInt(ChatVisibility::getId)).toArray(ChatVisibility[]::new);
    private final int id;
    private final String key;

    ChatVisibility(int i, String string) {
        this.id = i;
        this.key = string;
    }

    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getKey() {
        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public static ChatVisibility byId(int i) {
        return BY_ID[MathHelper.floorMod(i, BY_ID.length)];
    }
}

