package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends Particle {
    private BlockState state;
    private BlockPos pos;

    protected BlockDustParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, BlockState var14) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.state = var14;
        this.setTexture(MinecraftClient.getInstance().getBlockRenderManager().getModels().getParticleSprite(var14));
        this.gravityStrength = var14.getBlock().particleGravity;
        this.red = this.green = this.blue = 0.6F;
        this.scale /= 2.0F;
    }

    public BlockDustParticle setBlockPos(BlockPos var1) {
        this.pos = var1;
        if (this.state.getBlock() == Blocks.GRASS) {
            return this;
        }

        int var2 = this.state.getBlock().getBlendColor(this.world, var1);
        this.red *= (var2 >> 16 & 0xFF) / 255.0F;
        this.green *= (var2 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var2 & 0xFF) / 255.0F;
        return this;
    }

    public BlockDustParticle setBlockPosFromPosition() {
        this.pos = new BlockPos(this.x, this.y, this.z);
        Block var1 = this.state.getBlock();
        if (var1 == Blocks.GRASS) {
            return this;
        }

        int var2 = var1.getColor(this.state);
        this.red *= (var2 >> 16 & 0xFF) / 255.0F;
        this.green *= (var2 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var2 & 0xFF) / 255.0F;
        return this;
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.field_5935 + this.field_1725 / 4.0F) / 16.0F;
        float var10 = var9 + 0.015609375F;
        float var11 = (this.field_5936 + this.field_1726 / 4.0F) / 16.0F;
        float var12 = var11 + 0.015609375F;
        float var13 = 0.1F * this.scale;
        if (this.sprite != null) {
            var9 = this.sprite.getFrameU(this.field_1725 / 4.0F * 16.0F);
            var10 = this.sprite.getFrameU((this.field_1725 + 1.0F) / 4.0F * 16.0F);
            var11 = this.sprite.getFrameV(this.field_1726 / 4.0F * 16.0F);
            var12 = this.sprite.getFrameV((this.field_1726 + 1.0F) / 4.0F * 16.0F);
        }

        float var14 = (float)(this.prevX + (this.x - this.prevX) * var3 - field_1722);
        float var15 = (float)(this.prevY + (this.y - this.prevY) * var3 - field_1723);
        float var16 = (float)(this.prevZ + (this.z - this.prevZ) * var3 - field_1724);
        var1.method_21803(this.red, this.green, this.blue);
        var1.method_9728(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var9, var12);
        var1.method_9728(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var9, var11);
        var1.method_9728(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var10, var11);
        var1.method_9728(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var10, var12);
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        int var2 = super.getLightmapCoordinates(var1);
        int var3 = 0;
        if (this.world.blockExists(this.pos)) {
            var3 = this.world.getLight(this.pos, 0);
        }

        return var2 == 0 ? var3 : var2;
    }
}

