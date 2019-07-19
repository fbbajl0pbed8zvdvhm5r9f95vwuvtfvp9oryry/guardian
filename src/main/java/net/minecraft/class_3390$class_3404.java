package net.minecraft;

import net.minecraft.structure.NetherFortressGenerator;

class class_3390$class_3404 {
    public final Class<? extends NetherFortressGenerator.Piece> field_14501;
    public final int field_14503;
    public int field_14502;
    public final int field_14499;
    public final boolean field_14500;

    public class_3390$class_3404(Class<? extends NetherFortressGenerator.Piece> class_, int i, int j, boolean bl) {
        this.field_14501 = class_;
        this.field_14503 = i;
        this.field_14499 = j;
        this.field_14500 = bl;
    }

    public class_3390$class_3404(Class<? extends NetherFortressGenerator.Piece> class_, int i, int j) {
        this(class_, i, j, false);
    }

    public boolean method_14816(int i) {
        return this.field_14499 == 0 || this.field_14502 < this.field_14499;
    }

    public boolean method_14815() {
        return this.field_14499 == 0 || this.field_14502 < this.field_14499;
    }
}

