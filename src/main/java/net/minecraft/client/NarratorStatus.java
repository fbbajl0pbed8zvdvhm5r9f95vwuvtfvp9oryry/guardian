package net.minecraft.client;

import java.util.Arrays;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public enum NarratorStatus {
    OFF(0, "options.narrator.off"),
    ALL(1, "options.narrator.all"),
    CHAT(2, "options.narrator.chat"),
    SYSTEM(3, "options.narrator.system");

    private static final NarratorStatus[] BY_ID = (NarratorStatus[])Arrays.stream(values()).sorted(Comparator.comparingInt(NarratorStatus::getId)).toArray((i) -> {
        return new NarratorStatus[i];
    });
    private final int id;
    private final Component name;

    private NarratorStatus(int i, String string) {
        this.id = i;
        this.name = Component.translatable(string);
    }

    public int getId() {
        return this.id;
    }

    public Component getName() {
        return this.name;
    }

    public static NarratorStatus byId(int i) {
        return BY_ID[Mth.positiveModulo(i, BY_ID.length)];
    }

    public boolean shouldNarrate(ChatType.Narration.Priority priority) {
        boolean var10000;
        switch (this) {
            case OFF:
                var10000 = false;
                break;
            case ALL:
                var10000 = true;
                break;
            case CHAT:
                var10000 = priority == ChatType.Narration.Priority.CHAT;
                break;
            case SYSTEM:
                var10000 = priority == ChatType.Narration.Priority.SYSTEM;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }
}

