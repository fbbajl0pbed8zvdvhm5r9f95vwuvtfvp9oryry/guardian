package net.minecraft.advancement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum AdvancementStatus {
    DISTANT(0),
    OBTAINED(1),
    UNOBTAINED(2);

    private final int id;

    AdvancementStatus(int i) {
        this.id = i;
    }

    public int getId() {
        return this.id;
    }
}

