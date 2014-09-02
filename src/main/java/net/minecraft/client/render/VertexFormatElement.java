package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2524;
import net.minecraft.class_2525;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VertexFormatElement {
    private static final Logger LOGGER = LogManager.getLogger();
    private final class_2524 field_11232;
    private final class_2525 field_11233;
    private int index;
    private int count;
    private int field_22420;

    public VertexFormatElement(int var1, class_2524 var2, class_2525 var3, int var4) {
        if (!this.method_10348(var1, var3)) {
            LOGGER.warn("Multiple vertex elements of the same type other than UVs are not supported. Forcing type to UV.");
            this.field_11233 = class_2525.UV;
        } else {
            this.field_11233 = var3;
        }

        this.field_11232 = var2;
        this.index = var1;
        this.count = var4;
        this.field_22420 = 0;
    }

    public void method_21829(int var1) {
        this.field_22420 = var1;
    }

    public int method_21828() {
        return this.field_22420;
    }

    private final boolean method_10348(int var1, class_2525 var2) {
        return var1 == 0 || var2 == class_2525.UV;
    }

    public final class_2524 method_10347() {
        return this.field_11232;
    }

    public final class_2525 method_10349() {
        return this.field_11233;
    }

    public final int getCount() {
        return this.count;
    }

    public final int getIndex() {
        return this.index;
    }

    @Override
    public String toString() {
        return this.count + "," + this.field_11233.method_10357() + "," + this.field_11232.method_10355();
    }

    public final int getSize() {
        return this.field_11232.method_10354() * this.count;
    }

    public final boolean isPosition() {
        return this.field_11233 == class_2525.POSITION;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (var1 != null && this.getClass() == var1.getClass()) {
            VertexFormatElement var2 = (VertexFormatElement)var1;
            if (this.count != var2.count) {
                return false;
            } else if (this.index != var2.index) {
                return false;
            } else if (this.field_22420 != var2.field_22420) {
                return false;
            } else {
                return this.field_11232 != var2.field_11232 ? false : this.field_11233 == var2.field_11233;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.field_11232.hashCode();
        var1 = 31 * var1 + this.field_11233.hashCode();
        var1 = 31 * var1 + this.index;
        var1 = 31 * var1 + this.count;
        return 31 * var1 + this.field_22420;
    }
}

