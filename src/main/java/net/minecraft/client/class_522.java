package net.minecraft.client;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class class_522 implements Comparator {
    private double field_1806;
    private double field_1807;
    private double field_1808;

    public class_522(Entity var1) {
        this.field_1806 = -var1.x;
        this.field_1807 = -var1.y;
        this.field_1808 = -var1.z;
    }

    public int compare(BufferBuilder var1, BufferBuilder var2) {
        double var3 = var1.field_1792 + this.field_1806;
        double var5 = var1.field_1793 + this.field_1807;
        double var7 = var1.field_1794 + this.field_1808;
        double var9 = var2.field_1792 + this.field_1806;
        double var11 = var2.field_1793 + this.field_1807;
        double var13 = var2.field_1794 + this.field_1808;
        return (int)((var3 * var3 + var5 * var5 + var7 * var7 - (var9 * var9 + var11 * var11 + var13 * var13)) * 1024.0);
    }
}

