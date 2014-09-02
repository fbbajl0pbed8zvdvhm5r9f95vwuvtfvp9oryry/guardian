package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
enum class_2299 {
    LOCKED(0, 146),
    LOCKED_HOVER(0, 166),
    LOCKED_DISABLED(0, 186),
    UNLOCKED(20, 146),
    UNLOCKED_HOVER(20, 166),
    UNLOCKED_DISABLED(20, 186);

    private final int field_10377;
    private final int field_10378;

    class_2299(int var3, int var4) {
        this.field_10377 = var3;
        this.field_10378 = var4;
    }

    public int method_9471() {
        return this.field_10377;
    }

    public int method_9472() {
        return this.field_10378;
    }
}

