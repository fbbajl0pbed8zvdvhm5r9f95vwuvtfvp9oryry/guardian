package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class class_521 implements Comparator {
    private LivingEntity field_6451;

    public class_521(LivingEntity var1) {
        this.field_6451 = var1;
    }

    public int compare(BufferBuilder var1, BufferBuilder var2) {
        if (var1.field_1790 && !var2.field_1790) {
            return 1;
        } else if (var2.field_1790 && !var1.field_1790) {
            return -1;
        } else {
            double var3 = var1.method_1311(this.field_6451);
            double var5 = var2.method_1311(this.field_6451);
            if (var3 < var5) {
                return 1;
            } else if (var3 > var5) {
                return -1;
            } else {
                return var1.field_1797 < var2.field_1797 ? 1 : -1;
            }
        }
    }
}

