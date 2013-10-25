package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;

public class class_5093 {
    private final int field_22944;
    private final int field_22945;
    private final List field_22946 = new ArrayList();
    private int field_22947;
    private int field_22948;
    private int field_22949;

    public class_5093(int var1, int var2) {
        this.field_22944 = var1;
        this.field_22945 = var2;
    }

    public Vec3d method_22408(double var1, double var3, double var5) {
        if (this.method_22412()) {
            return new Vec3d(this, var1, var3, var5);
        }

        Vec3d var7;
        if (this.field_22947 >= this.field_22946.size()) {
            var7 = new Vec3d(this, var1, var3, var5);
            this.field_22946.add(var7);
        } else {
            var7 = (Vec3d)this.field_22946.get(this.field_22947);
            var7.set(var1, var3, var5);
        }

        this.field_22947++;
        return var7;
    }

    public void method_22407() {
        if (!this.method_22412()) {
            if (this.field_22947 > this.field_22948) {
                this.field_22948 = this.field_22947;
            }

            if (this.field_22949++ == this.field_22944) {
                int var1 = Math.max(this.field_22948, this.field_22946.size() - this.field_22945);

                while (this.field_22946.size() > var1) {
                    this.field_22946.remove(var1);
                }

                this.field_22948 = 0;
                this.field_22949 = 0;
            }

            this.field_22947 = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public void method_22409() {
        if (!this.method_22412()) {
            this.field_22947 = 0;
            this.field_22946.clear();
        }
    }

    public int method_22410() {
        return this.field_22946.size();
    }

    public int method_22411() {
        return this.field_22947;
    }

    private boolean method_22412() {
        return this.field_22945 < 0 || this.field_22944 < 0;
    }
}

