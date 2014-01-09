package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
enum LockButtonWidget__Icon {
    LOCKED(0, 146),
    LOCKED_HOVER(0, 166),
    LOCKED_DISABLED(0, 186),
    UNLOCKED(20, 146),
    UNLOCKED_HOVER(20, 166),
    UNLOCKED_DISABLED(20, 186);

    private final int u;
    private final int v;

    LockButtonWidget__Icon(int var3, int var4) {
        this.u = var3;
        this.v = var4;
    }

    public int getU() {
        return this.u;
    }

    public int getV() {
        return this.v;
    }
}

