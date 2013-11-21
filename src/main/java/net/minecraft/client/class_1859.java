package net.minecraft.client;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.world.ListedChunkRenderManager;

@Environment(EnvType.CLIENT)
public class class_1859 implements Comparator {
    int field_7958;
    int field_7959;

    public class_1859(int var1, int var2) {
        this.field_7958 = var1;
        this.field_7959 = var2;
    }

    public int compare(ListedChunkRenderManager var1, ListedChunkRenderManager var2) {
        int var3 = var1.field_1931 - this.field_7958;
        int var4 = var1.field_1933 - this.field_7959;
        int var5 = var2.field_1931 - this.field_7958;
        int var6 = var2.field_1933 - this.field_7959;
        int var7 = var3 * var3 + var4 * var4;
        int var8 = var5 * var5 + var6 * var6;
        return ComparisonChain.start().compare(var8, var7).result();
    }
}

