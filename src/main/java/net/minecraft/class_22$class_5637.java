package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.map.MapState;

public class class_22$class_5637 {
    public final int field_27892;
    public final int field_27893;
    public final int field_27894;
    public final int field_27895;
    public final byte[] field_27896;

    public class_22$class_5637(int i, int j, int k, int l, byte[] bs) {
        this.field_27892 = i;
        this.field_27893 = j;
        this.field_27894 = k;
        this.field_27895 = l;
        this.field_27896 = bs;
    }

    @Environment(EnvType.CLIENT)
    public void method_32380(MapState mapState) {
        for (int i = 0; i < this.field_27894; i++) {
            for (int j = 0; j < this.field_27895; j++) {
                mapState.method_32370(this.field_27892 + i, this.field_27893 + j, this.field_27896[i + j * this.field_27894]);
            }
        }
    }
}

