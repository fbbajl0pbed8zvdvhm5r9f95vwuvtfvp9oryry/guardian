package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockParticle extends Particle {
    private BlockState state;
    private BlockPos pos;

    protected BlockParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, BlockState var14) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.state = var14;
        this.setTexture(Minecraft.getInstance().getBlockRenderDispatcher().getModelShaper().getParticleIcon(var14));
        this.gravity = var14.getBlock().gravity;
        this.red = this.green = this.blue = 0.6F;
        this.size /= 2.0F;
    }

    public BlockParticle init(BlockPos var1) {
        this.pos = var1;
        if (this.state.getBlock() == Blocks.GRASS) {
            return this;
        }

        int var2 = this.state.getBlock().getColor(this.world, var1);
        this.red *= (var2 >> 16 & 0xFF) / 255.0F;
        this.green *= (var2 >> 8 & 0xFF) / 255.0F;
        this.blue *= (var2 & 0xFF) / 255.0F;
        return this;
    }

    public BlockParticle updateColor() {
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
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.spriteRow + this.offsetU / 4.0F) / 16.0F;
        float var10 = var9 + 0.015609375F;
        float var11 = (this.spriteColumn + this.offsetV / 4.0F) / 16.0F;
        float var12 = var11 + 0.015609375F;
        float var13 = 0.1F * this.size;
        if (this.sprite != null) {
            var9 = this.sprite.getU(this.offsetU / 4.0F * 16.0F);
            var10 = this.sprite.getU((this.offsetU + 1.0F) / 4.0F * 16.0F);
            var11 = this.sprite.getV(this.offsetV / 4.0F * 16.0F);
            var12 = this.sprite.getV((this.offsetV + 1.0F) / 4.0F * 16.0F);
        }

        float var14 = (float)(this.lastX + (this.x - this.lastX) * var3 - lerpCameraX);
        float var15 = (float)(this.lastY + (this.y - this.lastY) * var3 - lerpCameraY);
        float var16 = (float)(this.lastZ + (this.z - this.lastZ) * var3 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue);
        var1.vertex(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var9, var12);
        var1.vertex(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var9, var11);
        var1.vertex(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var10, var11);
        var1.vertex(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var10, var12);
    }

    @Override
    public int getLightLevel(float var1) {
        int var2 = super.getLightLevel(var1);
        int var3 = 0;
        if (this.world.isChunkLoaded(this.pos)) {
            var3 = this.world.getLightColor(this.pos, 0);
        }

        return var2 == 0 ? var3 : var2;
    }
}

