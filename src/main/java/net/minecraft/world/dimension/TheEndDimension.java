package net.minecraft.world.dimension;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.dimension.end.DragonFight;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;

public class TheEndDimension extends Dimension {
    private DragonFight dragonFight = null;

    @Override
    public void initBiomeSource() {
        this.biomeSource = new FixedBiomeSource(Biomes.SKY);
        this.noSky = true;
        NbtCompound nbtCompound = this.world.getData().getDimensionData(DimensionType.THE_END);
        this.dragonFight = this.world instanceof ServerWorld ? new DragonFight((ServerWorld)this.world, nbtCompound.getCompound("DragonFight")) : null;
    }

    @Override
    public ChunkGenerator createChunkGenerator() {
        return new TheEndChunkGenerator(this.world, this.world.getData().allowStructures(), this.world.getSeed());
    }

    @Override
    public float getTimeOfDay(long l, float f) {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float[] getSunriseColor(float f, float g) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3d getFogColor(float f, float g) {
        int i = 10518688;
        float h = MathHelper.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float j = (i >> 16 & 0xFF) / 255.0F;
        float k = (i >> 8 & 0xFF) / 255.0F;
        float l = (i & 0xFF) / 255.0F;
        j *= h * 0.0F + 0.15F;
        k *= h * 0.0F + 0.15F;
        l *= h * 0.0F + 0.15F;
        return new Vec3d(j, k, l);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasGround() {
        return false;
    }

    @Override
    public boolean hasSpawnPoint() {
        return false;
    }

    @Override
    public boolean isNatural() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getCloudHeight() {
        return 8.0F;
    }

    @Override
    public boolean isValidSpawnPoint(int i, int j) {
        return this.world.getTopBlockState(new BlockPos(i, 0, j)).getMaterial().blocksMovement();
    }

    @Override
    public BlockPos getForcedSpawnPoint() {
        return new BlockPos(100, 50, 0);
    }

    @Override
    public int getMinSpawnY() {
        return 50;
    }

    @Override
    public DimensionType getType() {
        return DimensionType.THE_END;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFogThick(int i, int j) {
        return false;
    }

    @Override
    public void saveData() {
        NbtCompound nbtCompound = new NbtCompound();
        if (this.dragonFight != null) {
            nbtCompound.put("DragonFight", this.dragonFight.toNbt());
        }

        this.world.getData().setDimensionData(DimensionType.THE_END, nbtCompound);
    }

    @Override
    public void tick() {
        if (this.dragonFight != null) {
            this.dragonFight.tick();
        }
    }

    @Nullable
    public DragonFight getDragonFight() {
        return this.dragonFight;
    }
}

