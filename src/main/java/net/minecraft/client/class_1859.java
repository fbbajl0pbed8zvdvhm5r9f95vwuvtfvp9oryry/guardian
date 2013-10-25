package net.minecraft.client;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.world.ListedChunkRenderManager;

@Environment(EnvType.CLIENT)
public class class_1859 implements Comparator {
    public int compare(ListedChunkRenderManager var1, ListedChunkRenderManager var2) {
        int var3 = var2.field_1931 * var2.field_1931 + var2.field_1932 * var2.field_1932 + var2.field_1933 * var2.field_1933;
        int var4 = var1.field_1931 * var1.field_1931 + var1.field_1932 * var1.field_1932 + var1.field_1933 * var1.field_1933;
        return ComparisonChain.start().compare(var3, var4).result();
    }
}

