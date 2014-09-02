package net.minecraft.world.dimension;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SingletonBiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.DebugChunkGenerator;
import net.minecraft.world.chunk.FlatChunkGenerator;
import net.minecraft.world.chunk.SurfaceChunkGenerator;
import net.minecraft.world.gen.FlatWorldHelper;
import net.minecraft.world.level.LevelGeneratorType;

public abstract class Dimension {
    public static final float[] MOON_PHASE_TO_SIZE = new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};
    protected World world;
    private LevelGeneratorType generatorType;
    private String generatorOptions;
    protected LayeredBiomeSource biomeSource;
    protected boolean waterVaporizes;
    protected boolean hasNoSkylight;
    protected final float[] lightLevelToBrightness = new float[16];
    protected int dimensionType;
    private final float[] backgroundColor = new float[4];

    public final void copyFromWorld(World var1) {
        this.world = var1;
        this.generatorType = var1.getLevelProperties().getGeneratorType();
        this.generatorOptions = var1.getLevelProperties().getGeneratorOptions();
        this.init();
        this.initializeLightLevelToBrightness();
    }

    protected void initializeLightLevelToBrightness() {
        float var1 = 0.0F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.lightLevelToBrightness[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    protected void init() {
        LevelGeneratorType var1 = this.world.getLevelProperties().getGeneratorType();
        if (var1 == LevelGeneratorType.FLAT) {
            FlatWorldHelper var2 = FlatWorldHelper.getHelper(this.world.getLevelProperties().getGeneratorOptions());
            this.biomeSource = new SingletonBiomeSource(Biome.getBiomeById(var2.getBiomeId(), Biome.DEFAULT), 0.5F);
        } else if (var1 == LevelGeneratorType.DEBUG) {
            this.biomeSource = new SingletonBiomeSource(Biome.PLAINS, 0.0F);
        } else {
            this.biomeSource = new LayeredBiomeSource(this.world);
        }
    }

    public ChunkProvider createChunkGenerator() {
        if (this.generatorType == LevelGeneratorType.FLAT) {
            return new FlatChunkGenerator(this.world, this.world.getSeed(), this.world.getLevelProperties().hasStructures(), this.generatorOptions);
        } else if (this.generatorType == LevelGeneratorType.DEBUG) {
            return new DebugChunkGenerator(this.world);
        } else {
            return this.generatorType == LevelGeneratorType.CUSTOMIZED
                ? new SurfaceChunkGenerator(this.world, this.world.getSeed(), this.world.getLevelProperties().hasStructures(), this.generatorOptions)
                : new SurfaceChunkGenerator(this.world, this.world.getSeed(), this.world.getLevelProperties().hasStructures(), this.generatorOptions);
        }
    }

    public boolean isSpawnableBlock(int var1, int var2) {
        return this.world.getBlockAt(new BlockPos(var1, 0, var2)) == Blocks.GRASS;
    }

    public float getSkyAngle(long var1, float var3) {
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

    public boolean canPlayersSleep() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public float[] getBackgroundColor(float var1, float var2) {
        float var3 = 0.4F;
        float var4 = MathHelper.cos(var1 * (float) Math.PI * 2.0F) - 0.0F;
        float var5 = -0.0F;
        if (var4 >= var5 - var3 && var4 <= var5 + var3) {
            float var6 = (var4 - var5) / var3 * 0.5F + 0.5F;
            float var7 = 1.0F - (1.0F - MathHelper.sin(var6 * (float) Math.PI)) * 0.99F;
            var7 *= var7;
            this.backgroundColor[0] = var6 * 0.3F + 0.7F;
            this.backgroundColor[1] = var6 * var6 * 0.7F + 0.2F;
            this.backgroundColor[2] = var6 * var6 * 0.0F + 0.2F;
            this.backgroundColor[3] = var7;
            return this.backgroundColor;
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

    public boolean containsWorldSpawn() {
        return true;
    }

    public static Dimension getById(int var0) {
        if (var0 == -1) {
            return new TheNetherDimension();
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

    public int getAverageYLevel() {
        return this.generatorType == LevelGeneratorType.FLAT ? 4 : 64;
    }

    @Environment(EnvType.CLIENT)
    public double method_3994() {
        return this.generatorType == LevelGeneratorType.FLAT ? 1.0 : 0.03125;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFogThick(int var1, int var2) {
        return false;
    }

    public abstract String getName();

    public abstract String getPersistentStateSuffix();

    public LayeredBiomeSource getBiomeSource() {
        return this.biomeSource;
    }

    public boolean doesWaterVaporize() {
        return this.waterVaporizes;
    }

    public boolean hasNoSkylight() {
        return this.hasNoSkylight;
    }

    public float[] getLightLevelToBrightness() {
        return this.lightLevelToBrightness;
    }

    public int getType() {
        return this.dimensionType;
    }

    public WorldBorder createWorldBorder() {
        return new WorldBorder();
    }
}

