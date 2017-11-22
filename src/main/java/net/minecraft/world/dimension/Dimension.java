package net.minecraft.world.dimension;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.DebugChunkGenerator;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;
import net.minecraft.world.gen.chunk.FlatWorldGeneratorSettings;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;

public abstract class Dimension {
    public static final float[] MOON_PHASE_TO_SIZE = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
    protected World world;
    private WorldGeneratorType generatorType;
    private String generatorOptions;
    protected BiomeSource biomeSource;
    protected boolean yeetsWater;
    protected boolean hasCeiling;
    protected boolean hasSkyLight;
    protected final float[] brightnessTable = new float[16];
    private final float[] sunriseColor = new float[4];

    public final void init(World world) {
        this.world = world;
        this.generatorType = world.getData().getGeneratorType();
        this.generatorOptions = world.getData().getGeneratorOptions();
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

    protected void initBiomeSource() {
        this.hasSkyLight = true;
        WorldGeneratorType worldGeneratorType = this.world.getData().getGeneratorType();
        if (worldGeneratorType == WorldGeneratorType.FLAT) {
            FlatWorldGeneratorSettings flatWorldGeneratorSettings = FlatWorldGeneratorSettings.of(this.world.getData().getGeneratorOptions());
            this.biomeSource = new FixedBiomeSource(Biome.byId(flatWorldGeneratorSettings.getBiome(), Biomes.DEFAULT));
        } else if (worldGeneratorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.biomeSource = new FixedBiomeSource(Biomes.PLAINS);
        } else {
            this.biomeSource = new BiomeSource(this.world.getData());
        }
    }

    public ChunkGenerator createChunkGenerator() {
        if (this.generatorType == WorldGeneratorType.FLAT) {
            return new FlatChunkGenerator(this.world, this.world.getSeed(), this.world.getData().allowStructures(), this.generatorOptions);
        } else if (this.generatorType == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            return new DebugChunkGenerator(this.world);
        } else {
            return this.generatorType == WorldGeneratorType.CUSTOMIZED
                ? new OverworldChunkGenerator(this.world, this.world.getSeed(), this.world.getData().allowStructures(), this.generatorOptions)
                : new OverworldChunkGenerator(this.world, this.world.getSeed(), this.world.getData().allowStructures(), this.generatorOptions);
        }
    }

    public boolean isValidSpawnPoint(int i, int j) {
        BlockPos blockPos = new BlockPos(i, 0, j);
        return this.world.getBiome(blockPos).isValidSpawnBiome() ? true : this.world.getTopBlockState(blockPos).getBlock() == Blocks.GRASS_BLOCK;
    }

    public float getTimeOfDay(long l, float f) {
        int i = (int)(l % 24000L);
        float g = (i + f) / 24000.0F - 0.25F;
        if (g < 0.0F) {
            g++;
        }

        if (g > 1.0F) {
            g--;
        }

        float h = g;
        g = 1.0F - (float)((Math.cos(g * Math.PI) + 1.0) / 2.0);
        return h + (g - h) / 3.0F;
    }

    public int getMoonPhase(long l) {
        return (int)(l / 24000L % 8L + 8L) % 8;
    }

    public boolean isNatural() {
        return true;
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
    public Vec3d getFogColor(float f, float g) {
        float h = MathHelper.cos(f * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float i = 0.7529412F;
        float j = 0.84705883F;
        float k = 1.0F;
        i *= h * 0.94F + 0.06F;
        j *= h * 0.94F + 0.06F;
        k *= h * 0.91F + 0.09F;
        return new Vec3d(i, j, k);
    }

    public boolean hasSpawnPoint() {
        return true;
    }

    @Nullable
    public BlockPos getForcedSpawnPoint() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public float getCloudHeight() {
        return 128.0F;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasGround() {
        return true;
    }

    public int getMinSpawnY() {
        return this.generatorType == WorldGeneratorType.FLAT ? 4 : this.world.getSeaLevel() + 1;
    }

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    @Environment(EnvType.CLIENT)
    public double getFogSize() {
        return this.generatorType == WorldGeneratorType.FLAT ? 1.0 : 0.03125;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFogThick(int i, int j) {
        return false;
    }

    public boolean yeetsWater() {
        return this.yeetsWater;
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

    public abstract DimensionType getType();

    public void saveData() {
    }

    public void tick() {
    }

    public boolean canChunkUnload(int i, int j) {
        return true;
    }
}

