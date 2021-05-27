package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;

@Environment(EnvType.CLIENT)
enum class_329$class_6411 {
    field_33944(0, false),
    field_33945(2, true),
    field_33946(4, true),
    field_33947(6, true),
    field_33948(8, false),
    field_33949(9, false);

    private final int field_33950;
    private final boolean field_33951;

    class_329$class_6411(int i, boolean bl) {
        this.field_33950 = i;
        this.field_33951 = bl;
    }

    public int method_37302(boolean bl, boolean bl2) {
        int i;
        if (this == field_33944) {
            i = bl2 ? 1 : 0;
        } else {
            int j = bl ? 1 : 0;
            int k = this.field_33951 && bl2 ? 2 : 0;
            i = j + k;
        }

        return 16 + (this.field_33950 * 2 + i) * 9;
    }

    static class_329$class_6411 method_37301(PlayerEntity playerEntity) {
        class_329$class_6411 enum_;
        if (playerEntity.hasStatusEffect(StatusEffects.POISON)) {
            enum_ = field_33946;
        } else if (playerEntity.hasStatusEffect(StatusEffects.WITHER)) {
            enum_ = field_33947;
        } else if (playerEntity.isFreezing()) {
            enum_ = field_33949;
        } else {
            enum_ = field_33945;
        }

        return enum_;
    }
}

