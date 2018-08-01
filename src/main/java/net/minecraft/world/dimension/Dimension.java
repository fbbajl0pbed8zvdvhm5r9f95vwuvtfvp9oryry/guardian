package net.minecraft.world.dimension;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGeneratorType;

public abstract class Dimension {
    public static final float[] MOON_PHASE_TO_SIZE = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
    protected World world;
    protected boolean yeetsWater;
    protected boolean hasCeiling;
    protected boolean hasSkyLight;
    protected final float[] brightnessTable = new float[16];
    private final float[] sunriseColor = new float[4];

    public final void init(World world) {
        this.world = world;
        this.initBiomeSource();
        this.initBrightnessTable();
    }

    protected void initBrightnessTable() {
        float f = 0.0F;

        for (int i = 0; i <= 15; i++) {
            float g = 1.0F - i / 15.0F;
            this.brightnessTable[i] = (1.0F - g) / (g * 3.0F + 1.0F) * 1.0F + 0.0F;
        }
    }

    public int getMoonPhase(long l) {
        return (int)(l / 24000L % 8L + 8L) % 8;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public float[] getSunriseColor(float f, float g) {
        float h = 0.4F;
        float i = MathHelper.cos(f * (float) (Math.PI * 2)) - 0.0F;
        float j = -0.0F;
        if (i >= -0.4F && i <= 0.4F) {
            float k = (i - -0.0F) / 0.4F * 0.5F + 0.5F;
            float l = 1.0F - (1.0F - MathHelper.sin(k * (float) Math.PI)) * 0.99F;
            l *= l;
            this.sunriseColor[0] = k * 0.3F + 0.7F;
            this.sunriseColor[1] = k * k * 0.7F + 0.2F;
            this.sunriseColor[2] = k * k * 0.0F + 0.2F;
            this.sunriseColor[3] = l;
            return this.sunriseColor;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public float getCloudHeight() {
        return 128.0F;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasGround() {
        return true;
    }

    @Nullable
    public BlockPos getForcedSpawnPoint() {
        return null;
    }

    public boolean yeetsWater() {
        return this.yeetsWater;
    }

    @Environment(EnvType.CLIENT)
    public double getFogSize() {
        return this.world.getData().getGeneratorType() == WorldGeneratorType.FLAT ? 1.0 : 0.03125;
    }

    public boolean hasSkyLight() {
        return this.hasSkyLight;
    }

    public boolean hasCeiling() {
        return this.hasCeiling;
    }

    public float[] getBrightnessTable() {
        return this.brightnessTable;
    }

    public WorldBorder createWorldBorder() {
        return new WorldBorder();
    }

    public void onPlayerAdded(ServerPlayerEntity serverPlayerEntity) {
    }

    public void onPlayerRemoved(ServerPlayerEntity serverPlayerEntity) {
    }

    public void saveData() {
    }

    public void tick() {
    }

    public boolean canChunkUnload(int i, int j) {
        return !this.world.isChunkForced(i, j);
    }

    protected abstract void initBiomeSource();

    public abstract ChunkGenerator<?> createChunkGenerator();

    @Nullable
    public abstract BlockPos findValidSpawnPoint(ChunkPos chunkPos, boolean bl);

    @Nullable
    public abstract BlockPos findValidSpawnPos(int i, int j, boolean bl);

    public abstract float getTimeOfDay(long l, float f);

    public abstract boolean isNatural();

    public abstract boolean hasSpawnPoint();

    @Environment(EnvType.CLIENT)
    public abstract Vec3d getFogColor(float f, float g);

    @Environment(EnvType.CLIENT)
    public abstract boolean isFogThick(int i, int j);

    public abstract DimensionType getType();
}

