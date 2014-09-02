package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1527 {
    private final int field_5953;
    private final int field_5954;
    private final int field_5955;
    private final int field_5956;
    private List field_5957;
    private class_1531 field_5958;

    public class_1527(int var1, int var2, int var3, int var4) {
        this.field_5953 = var1;
        this.field_5954 = var2;
        this.field_5955 = var3;
        this.field_5956 = var4;
    }

    public class_1531 method_5187() {
        return this.field_5958;
    }

    public int method_5190() {
        return this.field_5953;
    }

    public int method_5191() {
        return this.field_5954;
    }

    public boolean method_5188(class_1531 var1) {
        if (this.field_5958 != null) {
            return false;
        }

        int var2 = var1.method_7000();
        int var3 = var1.method_7001();
        if (var2 <= this.field_5955 && var3 <= this.field_5956) {
            if (var2 == this.field_5955 && var3 == this.field_5956) {
                this.field_5958 = var1;
                return true;
            }

            if (this.field_5957 == null) {
                this.field_5957 = Lists.newArrayListWithCapacity(1);
                this.field_5957.add(new class_1527(this.field_5953, this.field_5954, var2, var3));
                int var4 = this.field_5955 - var2;
                int var5 = this.field_5956 - var3;
                if (var5 > 0 && var4 > 0) {
                    int var6 = Math.max(this.field_5956, var4);
                    int var7 = Math.max(this.field_5955, var5);
                    if (var6 >= var7) {
                        this.field_5957.add(new class_1527(this.field_5953, this.field_5954 + var3, var2, var5));
                        this.field_5957.add(new class_1527(this.field_5953 + var2, this.field_5954, var4, this.field_5956));
                    } else {
                        this.field_5957.add(new class_1527(this.field_5953 + var2, this.field_5954, var4, var3));
                        this.field_5957.add(new class_1527(this.field_5953, this.field_5954 + var3, this.field_5955, var5));
                    }
                } else if (var4 == 0) {
                    this.field_5957.add(new class_1527(this.field_5953, this.field_5954 + var3, var2, var5));
                } else if (var5 == 0) {
                    this.field_5957.add(new class_1527(this.field_5953 + var2, this.field_5954, var4, var3));
                }
            }

            for (class_1527 var9 : this.field_5957) {
                if (var9.method_5188(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public void method_5189(List var1) {
        if (this.field_5958 != null) {
            var1.add(this);
        } else if (this.field_5957 != null) {
            for (class_1527 var3 : this.field_5957) {
                var3.method_5189(var1);
            }
        }
    }

    @Override
    public String toString() {
        return "Slot{originX="
            + this.field_5953
            + ", originY="
            + this.field_5954
            + ", width="
            + this.field_5955
            + ", height="
            + this.field_5956
            + ", texture="
            + this.field_5958
            + ", subSlots="
            + this.field_5957
            + '}';
    }
}

