package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;

public class class_5092 {
    private final int field_22936;
    private final int field_22937;
    private final List field_22938 = new ArrayList();
    private int field_22939;
    private int field_22940;
    private int field_22941;

    public class_5092(int var1, int var2) {
        this.field_22936 = var1;
        this.field_22937 = var2;
    }

    public Box method_22403(double var1, double var3, double var5, double var7, double var9, double var11) {
        Box var13;
        if (this.field_22939 >= this.field_22938.size()) {
            var13 = new Box(var1, var3, var5, var7, var9, var11);
            this.field_22938.add(var13);
        } else {
            var13 = (Box)this.field_22938.get(this.field_22939);
            var13.set(var1, var3, var5, var7, var9, var11);
        }

        this.field_22939++;
        return var13;
    }

    public void method_22402() {
        if (this.field_22939 > this.field_22940) {
            this.field_22940 = this.field_22939;
        }

        if (this.field_22941++ == this.field_22936) {
            int var1 = Math.max(this.field_22940, this.field_22938.size() - this.field_22937);

            while (this.field_22938.size() > var1) {
                this.field_22938.remove(var1);
            }

            this.field_22940 = 0;
            this.field_22941 = 0;
        }

        this.field_22939 = 0;
    }

    @Environment(EnvType.CLIENT)
    public void method_22404() {
        this.field_22939 = 0;
        this.field_22938.clear();
    }

    public int method_22405() {
        return this.field_22938.size();
    }

    public int method_22406() {
        return this.field_22939;
    }
}

