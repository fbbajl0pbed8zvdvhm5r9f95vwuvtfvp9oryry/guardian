package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SingletonBiomeSource;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.EndChunkGenerator;

public class TheEndDimension extends Dimension {
    @Override
    public void init() {
        this.biomeSource = new SingletonBiomeSource(Biome.THE_END, 0.5F, 0.0F);
        this.dimensionType = 1;
        this.hasNoSkylight = true;
    }

    @Override
    public ChunkProvider createChunkGenerator() {
        return new EndChunkGenerator(this.world, this.world.getSeed());
    }

    @Override
    public float getSkyAngle(long var1, float var3) {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float[] getBackgroundColor(float var1, float var2) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float var1, float var2) {
        int var3 = 10518688;
        float var4 = MathHelper.cos(var1 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        float var5 = (var3 >> 16 & 0xFF) / 255.0F;
        float var6 = (var3 >> 8 & 0xFF) / 255.0F;
        float var7 = (var3 & 0xFF) / 255.0F;
        var5 *= var4 * 0.0F + 0.15F;
        var6 *= var4 * 0.0F + 0.15F;
        var7 *= var4 * 0.0F + 0.15F;
        return this.world.getVectorPool().getOrCreate(var5, var6, var7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasGround() {
        return false;
    }

    @Override
    public boolean containsWorldSpawn() {
        return false;
    }

    @Override
    public boolean canPlayersSleep() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getCloudHeight() {
        return 8.0F;
    }

    @Override
    public boolean isSpawnableBlock(int var1, int var2) {
        int var3 = this.world.getSpawnBlock(var1, var2);
        return var3 == 0 ? false : Block.BLOCKS[var3].material.blocksMovement();
    }

    @Override
    public BlockPos getWorldSpawn() {
        return new BlockPos(100, 50, 0);
    }

    @Override
    public int getAverageYLevel() {
        return 50;
    }

    @Override
    public String getName() {
        return "The End";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int var1, int var2) {
        return true;
    }
}

