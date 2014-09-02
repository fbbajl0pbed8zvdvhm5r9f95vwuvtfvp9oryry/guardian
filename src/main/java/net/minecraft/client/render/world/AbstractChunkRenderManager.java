package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public abstract class AbstractChunkRenderManager {
    private double viewX;
    private double viewY;
    private double viewZ;
    protected List helpers = Lists.newArrayListWithCapacity(17424);
    protected boolean field_10667;

    public void setViewPos(double var1, double var3, double var5) {
        this.field_10667 = true;
        this.helpers.clear();
        this.viewX = var1;
        this.viewY = var3;
        this.viewZ = var5;
    }

    public void method_9770(BuiltChunk var1) {
        BlockPos var2 = var1.getPos();
        GlStateManager.translate((float)(var2.getX() - this.viewX), (float)(var2.getY() - this.viewY), (float)(var2.getZ() - this.viewZ));
    }

    public void method_9771(BuiltChunk var1, RenderLayer var2) {
        this.helpers.add(var1);
    }

    public abstract void render(RenderLayer layer);
}

