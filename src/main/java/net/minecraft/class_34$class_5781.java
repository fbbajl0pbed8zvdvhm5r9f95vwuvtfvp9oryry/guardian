package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_34$class_5781 {
    field_28437(false, false, ""),
    field_28438(true, true, "downgrade"),
    field_28439(true, false, "snapshot");

    private final boolean field_28440;
    private final boolean field_28441;
    private final String field_28442;

    class_34$class_5781(boolean bl, boolean bl2, String string) {
        this.field_28440 = bl;
        this.field_28441 = bl2;
        this.field_28442 = string;
    }

    public boolean method_33406() {
        return this.field_28440;
    }

    public boolean method_33407() {
        return this.field_28441;
    }

    public String method_33408() {
        return this.field_28442;
    }
}

