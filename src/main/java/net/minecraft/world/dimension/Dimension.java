package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkSource;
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
    protected boolean noSky;
    protected final float[] brightnessTable = new float[16];
    protected int id;
    private final float[] sunriseColor = new float[4];

    public final void init(World var1) {
        this.world = var1;
        this.generatorType = var1.getData().getGeneratorType();
        this.generatorOptions = var1.getData().getGeneratorOptions();
        this.initBiomeSource();
        this.initBrightnessTable();
    }

    protected void initBrightnessTable() {
        float var1 = 0.0F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.brightnessTable[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    protected void initBiomeSource() {
        WorldGeneratorType var1 = this.world.getData().getGeneratorType();
        if (var1 == WorldGeneratorType.FLAT) {
            FlatWorldGeneratorSettings var2 = FlatWorldGeneratorSettings.of(this.world.getData().getGeneratorOptions());
            this.biomeSource = new FixedBiomeSource(Biome.byId(var2.getBiome(), Biome.DEFAULT), 0.5F);
        } else if (var1 == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.biomeSource = new FixedBiomeSource(Biome.PLAINS, 0.0F);
        } else {
            this.biomeSource = new BiomeSource(this.world);
        }
    }

    public ChunkSource createChunkGenerator() {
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

    public boolean isValidSpawnPoint(int var1, int var2) {
        return this.world.getSurfaceBlock(new BlockPos(var1, 0, var2)) == Blocks.GRASS;
    }

    public float getTimeOfDay(long var1, float var3) {
        int var4 = (int)(var1 % 24000L);
        float var5 = (var4 + var3) / 24000.0F - 0.25F;
        if (var5 < 0.0F) {
            var5++;
        }

        if (var5 > 1.0F) {
            var5--;
        }

        float var6 = var5;
        var5 = 1.0F - (float)((Math.cos(var5 * Math.PI) + 1.0) / 2.0);
        return var6 + (var5 - var6) / 3.0F;
    }

    public int getMoonPhase(long var1) {
        return (int)(var1 / 24000L % 8L + 8L) % 8;
    }

    public boolean isNatural() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public float[] getSunriseColor(float var1, float var2) {
        float var3 = 0.4F;
        float var4 = MathHelper.cos(var1 * (float) Math.PI * 2.0F) - 0.0F;
        float var5 = -0.0F;
        if (var4 >= var5 - var3 && var4 <= var5 + var3) {
            float var6 = (var4 - var5) / var3 * 0.5F + 0.5F;
            float var7 = 1.0F - (1.0F - MathHelper.sin(var6 * (float) Math.PI)) * 0.99F;
            var7 *= var7;
            this.sunriseColor[0] = var6 * 0.3F + 0.7F;
            this.sunriseColor[1] = var6 * var6 * 0.7F + 0.2F;
            this.sunriseColor[2] = var6 * var6 * 0.0F + 0.2F;
            this.sunriseColor[3] = var7;
            return this.sunriseColor;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getFogColor(float var1, float var2) {
        float var3 = MathHelper.cos(var1 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        float var4 = 0.7529412F;
        float var5 = 0.84705883F;
        float var6 = 1.0F;
        var4 *= var3 * 0.94F + 0.06F;
        var5 *= var3 * 0.94F + 0.06F;
        var6 *= var3 * 0.91F + 0.09F;
        return new Vec3d(var4, var5, var6);
    }

    public boolean hasSpawnPoint() {
        return true;
    }

    public static Dimension fromId(int var0) {
        if (var0 == -1) {
            return new NetherDimension();
        } else if (var0 == 0) {
            return new OverworldDimension();
        } else {
            return var0 == 1 ? new TheEndDimension() : null;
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

    public BlockPos getForcedSpawnPoint() {
        return null;
    }

    public int getMinSpawnY() {
        return this.generatorType == WorldGeneratorType.FLAT ? 4 : 64;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasFog() {
        return this.generatorType != WorldGeneratorType.FLAT && !this.noSky;
    }

    @Environment(EnvType.CLIENT)
    public double getFogSize() {
        return this.generatorType == WorldGeneratorType.FLAT ? 1.0 : 0.03125;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFogThick(int var1, int var2) {
        return false;
    }

    public abstract String getName();

    public abstract String getDataSuffix();

    public BiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    public boolean yeetsWater() {
        return this.yeetsWater;
    }

    public boolean hasNoSky() {
        return this.noSky;
    }

    public float[] getBrightnessTable() {
        return this.brightnessTable;
    }

    public int getId() {
        return this.id;
    }

    public WorldBorder createWorldBorder() {
        return new WorldBorder();
    }
}

