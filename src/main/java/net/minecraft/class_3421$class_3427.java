package net.minecraft;

import net.minecraft.structure.StrongholdGenerator;

class class_3421$class_3427 {
    public final Class<? extends StrongholdGenerator.Piece> field_15276;
    public final int field_15278;
    public int field_15277;
    public final int field_15275;

    public class_3421$class_3427(Class<? extends StrongholdGenerator.Piece> class_, int i, int j) {
        this.field_15276 = class_;
        this.field_15278 = i;
        this.field_15275 = j;
    }

    public boolean method_14862(int i) {
        return this.field_15275 == 0 || this.field_15277 < this.field_15275;
    }

    public boolean method_14861() {
        return this.field_15275 == 0 || this.field_15277 < this.field_15275;
    }
}

