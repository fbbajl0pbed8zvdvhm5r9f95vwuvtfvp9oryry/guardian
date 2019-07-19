package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class class_801$class_802 {
    private final class_801$class_803 field_4271;
    private int field_4274;
    private int field_4273;
    private final int field_4272;

    public class_801$class_802(class_801$class_803 enum_, int i, int j) {
        this.field_4271 = enum_;
        this.field_4274 = i;
        this.field_4273 = i;
        this.field_4272 = j;
    }

    public void method_3483(int i) {
        if (i < this.field_4274) {
            this.field_4274 = i;
        } else if (i > this.field_4273) {
            this.field_4273 = i;
        }
    }

    public class_801$class_803 method_3484() {
        return this.field_4271;
    }

    public int method_3487() {
        return this.field_4274;
    }

    public int method_3485() {
        return this.field_4273;
    }

    public int method_3486() {
        return this.field_4272;
    }
}

