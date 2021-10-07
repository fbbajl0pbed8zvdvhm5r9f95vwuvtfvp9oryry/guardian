package net.minecraft.world.gen;

import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.math.noise.InterpolatedNoiseSampler;
import net.minecraft.util.math.noise.NoiseSampler;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.biome.source.TheEndBiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.minecraft.world.biome.source.util.TerrainNoisePoint;
import net.minecraft.world.biome.source.util.VanillaTerrainParameters;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.ChunkRandom;
import net.minecraft.world.gen.random.RandomDeriver;

/**
 * Samples noise values for use in chunk generation.
 */
public class NoiseColumnSampler implements MultiNoiseUtil.MultiNoiseSampler {
    private static final float field_34658 = 1.0F;
    private static final float field_34668 = 0.08F;
    private static final float field_34669 = 0.4F;
    private static final double field_34670 = 1.5;
    private static final int field_34671 = 20;
    private static final double field_34672 = 0.2;
    private static final float field_34673 = 0.7F;
    private static final float field_34674 = 0.1F;
    private static final float field_34675 = 0.3F;
    private static final float field_34676 = 0.6F;
    private static final float field_34677 = 0.02F;
    private static final float field_34678 = -0.3F;
    private static final double field_34679 = 1.5;
    private final int verticalNoiseResolution;
    private final int noiseSizeY;
    private final GenerationShapeConfig config;
    private final ChunkNoiseSampler.ColumnSampler noise;
    @Nullable
    private final SimplexNoiseSampler islandNoise;
    private final DoublePerlinNoiseSampler field_34681;
    private final double densityFactor;
    private final double densityOffset;
    private final int field_34682;
    private final DoublePerlinNoiseSampler field_34683;
    private final DoublePerlinNoiseSampler field_35131;
    private final DoublePerlinNoiseSampler field_35132;
    private final DoublePerlinNoiseSampler field_34685;
    private final RandomDeriver field_34686;
    private final NoiseSampler noiseSampler;
    private final DoublePerlinNoiseSampler field_34633;
    private final DoublePerlinNoiseSampler field_34634;
    private final DoublePerlinNoiseSampler field_34635;
    private final DoublePerlinNoiseSampler field_34636;
    private final DoublePerlinNoiseSampler field_34637;
    private final DoublePerlinNoiseSampler field_34638;
    private final DoublePerlinNoiseSampler field_34639;
    private final DoublePerlinNoiseSampler field_34640;
    private final DoublePerlinNoiseSampler field_34641;
    private final DoublePerlinNoiseSampler field_34642;
    private final DoublePerlinNoiseSampler field_34643;
    private final DoublePerlinNoiseSampler field_34644;
    private final DoublePerlinNoiseSampler field_34645;
    private final DoublePerlinNoiseSampler field_34646;
    private final DoublePerlinNoiseSampler field_34647;
    private final DoublePerlinNoiseSampler field_34648;
    private final DoublePerlinNoiseSampler temperatureNoise;
    private final DoublePerlinNoiseSampler humidityNoise;
    private final DoublePerlinNoiseSampler continentalnessNoise;
    private final DoublePerlinNoiseSampler erosionNoise;
    private final DoublePerlinNoiseSampler weirdnessNoise;
    private final DoublePerlinNoiseSampler shiftNoise;
    private final VanillaTerrainParameters terrainParameters = new VanillaTerrainParameters();
    private final DoublePerlinNoiseSampler field_34656;
    private final ChunkNoiseSampler.ValueSamplerFactory intialNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory oreFrequencyNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory firstOrePlacementNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory secondOrePlacementNoiseSampler;
    private final RandomDeriver field_34662;
    private final ChunkNoiseSampler.ValueSamplerFactory noodleCavesFrequencyNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory noodleCavesWeightReducingNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory noodleCavesFirstWeightNoiseSampler;
    private final ChunkNoiseSampler.ValueSamplerFactory noodleCavesSecondWeightNoiseSampler;
    private final boolean hasNoiseCaves;

    public NoiseColumnSampler(
        int horizontalNoiseResolution,
        int verticalNoiseResolution,
        int noiseSizeY,
        GenerationShapeConfig config,
        MultiNoiseParameters noiseParameters,
        boolean hasNoiseCaves,
        long seed,
        ChunkRandom.RandomProvider randomProvider
    ) {
        this.verticalNoiseResolution = verticalNoiseResolution;
        this.noiseSizeY = noiseSizeY;
        this.config = config;
        this.densityFactor = config.getDensityFactor();
        this.densityOffset = config.getDensityOffset();
        int i = config.getMinimumY();
        this.field_34682 = MathHelper.floorDiv(i, verticalNoiseResolution);
        AbstractRandom abstractRandom = randomProvider.create(seed);
        AbstractRandom abstractRandom2 = randomProvider.create(seed);
        AbstractRandom abstractRandom3 = config.method_38413() ? abstractRandom2 : abstractRandom.derive();
        this.noise = new InterpolatedNoiseSampler(abstractRandom3, config.getSampling(), horizontalNoiseResolution, verticalNoiseResolution);
        this.noiseSampler = config.hasSimplexSurfaceNoise()
            ? new OctaveSimplexNoiseSampler(abstractRandom2, IntStream.rangeClosed(-3, 0))
            : new OctavePerlinNoiseSampler(abstractRandom2, IntStream.rangeClosed(-3, 0));
        if (config.hasIslandNoiseOverride()) {
            AbstractRandom abstractRandom4 = randomProvider.create(seed);
            abstractRandom4.skip(17292);
            this.islandNoise = new SimplexNoiseSampler(abstractRandom4);
        } else {
            this.islandNoise = null;
        }

        AbstractRandom abstractRandom5 = abstractRandom.derive();
        this.field_34683 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -3, 1.0);
        this.field_35131 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 1.0);
        this.field_34685 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -1, 1.0, 0.0);
        this.field_34686 = abstractRandom5.createBlockPosRandomDeriver();
        this.field_35132 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -4, 1.0);
        abstractRandom5 = abstractRandom.derive();
        this.field_34634 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 1.0, 1.0);
        this.field_34635 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34636 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34637 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 1.0);
        this.field_34638 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34639 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -11, 1.0);
        this.field_34640 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -11, 1.0);
        this.field_34641 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 1.0);
        this.field_34642 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 1.0);
        this.field_34643 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -11, 1.0);
        this.field_34644 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34645 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -5, 1.0);
        this.field_34646 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34647 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -7, 0.4, 0.5, 1.0);
        this.field_34633 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 1.0);
        this.field_34648 = DoublePerlinNoiseSampler.create(abstractRandom5.derive(), -8, 0.5, 1.0, 2.0, 1.0, 2.0, 1.0, 0.0, 2.0, 0.0);
        this.hasNoiseCaves = hasNoiseCaves;
        this.temperatureNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed), noiseParameters.temperature());
        this.humidityNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed + 1L), noiseParameters.humidity());
        this.continentalnessNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed + 2L), noiseParameters.continentalness());
        this.erosionNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed + 3L), noiseParameters.erosion());
        this.weirdnessNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed + 4L), noiseParameters.weirdness());
        this.shiftNoise = DoublePerlinNoiseSampler.create(randomProvider.create(seed + 5L), noiseParameters.shift());
        this.field_34681 = DoublePerlinNoiseSampler.create(
            randomProvider.create(seed + 6L), -16, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0
        );
        this.intialNoiseSampler = chunkNoiseSampler -> chunkNoiseSampler.createNoiseInterpolator(
            (x, y, z) -> this.sampleNoiseColumn(x, y, z, chunkNoiseSampler.getTerrainNoisePoint(BiomeCoords.fromBlock(x), BiomeCoords.fromBlock(z)))
        );
        int j = Stream.of(NoiseColumnSampler.VeinType.values()).mapToInt(veinType -> veinType.minY).min().orElse(i);
        int k = Stream.of(NoiseColumnSampler.VeinType.values()).mapToInt(veinType -> veinType.maxY).max().orElse(i);
        float f = 4.0F;
        AbstractRandom abstractRandom7 = abstractRandom.derive();
        this.oreFrequencyNoiseSampler = createNoiseSamplerFactory(j, k, 0, 1.5, abstractRandom7.derive(), -8, 1.0);
        this.firstOrePlacementNoiseSampler = createNoiseSamplerFactory(j, k, 0, 4.0, abstractRandom7.derive(), -7, 1.0);
        this.secondOrePlacementNoiseSampler = createNoiseSamplerFactory(j, k, 0, 4.0, abstractRandom7.derive(), -7, 1.0);
        this.field_34656 = DoublePerlinNoiseSampler.create(abstractRandom7.derive(), -5, 1.0);
        this.field_34662 = abstractRandom7.createBlockPosRandomDeriver();
        double d = 2.6666666666666665;
        AbstractRandom abstractRandom8 = abstractRandom.derive();
        int l = i + 4;
        int m = i + config.getHeight();
        this.noodleCavesFrequencyNoiseSampler = createNoiseSamplerFactory(l, m, -1, 1.0, abstractRandom8.derive(), -8, 1.0);
        this.noodleCavesWeightReducingNoiseSampler = createNoiseSamplerFactory(l, m, 0, 1.0, abstractRandom8.derive(), -8, 1.0);
        this.noodleCavesFirstWeightNoiseSampler = createNoiseSamplerFactory(l, m, 0, 2.6666666666666665, abstractRandom8.derive(), -7, 1.0);
        this.noodleCavesSecondWeightNoiseSampler = createNoiseSamplerFactory(l, m, 0, 2.6666666666666665, abstractRandom8.derive(), -7, 1.0);
    }

    private static ChunkNoiseSampler.ValueSamplerFactory createNoiseSamplerFactory(
        int minY, int maxY, int alternative, double noiseScale, AbstractRandom random, int offset, double... octaves
    ) {
        DoublePerlinNoiseSampler doublePerlinNoiseSampler = DoublePerlinNoiseSampler.create(random, offset, octaves);
        ChunkNoiseSampler.ColumnSampler columnSampler = (x, y, z) -> y <= maxY && y >= minY
            ? doublePerlinNoiseSampler.sample(x * noiseScale, y * noiseScale, z * noiseScale)
            : alternative;
        return chunkNoiseSampler -> chunkNoiseSampler.createNoiseInterpolator(columnSampler);
    }

    private double sampleNoiseColumn(int x, int y, int z, TerrainNoisePoint point) {
        double d = this.noise.calculateNoise(x, y, z);
        boolean bl = !this.hasNoiseCaves;
        return this.sampleNoiseColumn(x, y, z, point, d, bl);
    }

    private double sampleNoiseColumn(int x, int y, int z, TerrainNoisePoint point, double noise, boolean hasNoNoiseCaves) {
        double d;
        if (this.densityFactor == 0.0 && this.densityOffset == -0.030078125) {
            d = 0.0;
        } else {
            double e = this.method_38409(point.peaks(), x, z);
            double f = this.getDepth(y);
            double g = (f + point.offset() + e) * point.factor();
            d = g * (g > 0.0 ? 4 : 1);
        }

        double i = d + noise;
        double j = 1.5625;
        double t;
        double u;
        double s;
        if (!hasNoNoiseCaves && !(i < -64.0)) {
            double n = i - 1.5625;
            boolean bl = n < 0.0;
            double o = this.method_38398(x, y, z);
            double p = this.method_38411(x, y, z);
            double q = this.method_38408(x, y, z);
            double r = Math.min(o, q + p);
            if (bl) {
                s = i;
                t = r * 5.0;
                u = -64.0;
            } else {
                double v = this.method_38405(x, y, z);
                if (v > 64.0) {
                    s = 64.0;
                } else {
                    double ab = this.field_34648.sample(x, y / 1.5, z);
                    double bb = MathHelper.clamp(ab + 0.27, -1.0, 1.0);
                    double cb = n * 1.28;
                    double db = bb + MathHelper.clampedLerp(0.5, 0.0, cb);
                    s = db + v;
                }

                double fb = this.method_38410(x, y, z);
                t = Math.min(r, fb + p);
                u = this.method_38402(x, y, z);
            }
        } else {
            s = i;
            t = 64.0;
            u = -64.0;
        }

        double ib = Math.max(Math.min(s, t), u);
        ib = this.applySlides(ib, y / this.verticalNoiseResolution);
        return MathHelper.clamp(ib, -64.0, 64.0);
    }

    private double method_38409(double d, double e, double f) {
        if (d == 0.0) {
            return 0.0;
        }

        float g = 1500.0F;
        double h = this.field_34681.sample(e * 1500.0, 0.0, f * 1500.0);
        return h > 0.0 ? d * h : d / 2.0 * h;
    }

    private double getDepth(double d) {
        double e = 1.0 - d / 128.0;
        return e * this.densityFactor + this.densityOffset;
    }

    /**
     * Interpolates the noise at the top and bottom of the world.
     */
    private double applySlides(double noise, int y) {
        int i = y - this.field_34682;
        noise = this.config.getTopSlide().method_38414(noise, this.noiseSizeY - i);
        return this.config.getBottomSlide().method_38414(noise, i);
    }

    protected ChunkNoiseSampler.BlockStateSampler createInitialNoiseBlockStateSampler(
        ChunkNoiseSampler chunkNoiseSampler, ChunkNoiseSampler.ColumnSampler columnSampler, boolean hasNoodleCaves
    ) {
        ChunkNoiseSampler.ValueSampler valueSampler = this.intialNoiseSampler.create(chunkNoiseSampler);
        ChunkNoiseSampler.ValueSampler valueSampler2 = hasNoodleCaves ? this.noodleCavesFrequencyNoiseSampler.create(chunkNoiseSampler) : () -> -1.0;
        ChunkNoiseSampler.ValueSampler valueSampler3 = hasNoodleCaves ? this.noodleCavesWeightReducingNoiseSampler.create(chunkNoiseSampler) : () -> 0.0;
        ChunkNoiseSampler.ValueSampler valueSampler4 = hasNoodleCaves ? this.noodleCavesFirstWeightNoiseSampler.create(chunkNoiseSampler) : () -> 0.0;
        ChunkNoiseSampler.ValueSampler valueSampler5 = hasNoodleCaves ? this.noodleCavesSecondWeightNoiseSampler.create(chunkNoiseSampler) : () -> 0.0;
        return (x, y, z) -> {
            double d = valueSampler.sample();
            double e = d;
            e = MathHelper.clamp(e * 0.64, -1.0, 1.0);
            e = e / 2.0 - e * e * e / 24.0;
            if (valueSampler2.sample() >= 0.0) {
                double f = 0.05;
                double g = 0.1;
                double h = MathHelper.clampedLerpFromProgress(valueSampler3.sample(), -1.0, 1.0, 0.05, 0.1);
                double i = Math.abs(1.5 * valueSampler4.sample()) - h;
                double j = Math.abs(1.5 * valueSampler5.sample()) - h;
                e = Math.min(e, Math.max(i, j));
            }

            e += columnSampler.calculateNoise(x, y, z);
            return chunkNoiseSampler.getAquiferSampler().apply(x, y, z, d, e);
        };
    }

    protected ChunkNoiseSampler.BlockStateSampler createOreVeinSampler(ChunkNoiseSampler chunkNoiseSampler, boolean hasOreVeins) {
        if (!hasOreVeins) {
            return (x, y, z) -> null;
        }

        ChunkNoiseSampler.ValueSampler valueSampler = this.oreFrequencyNoiseSampler.create(chunkNoiseSampler);
        ChunkNoiseSampler.ValueSampler valueSampler2 = this.firstOrePlacementNoiseSampler.create(chunkNoiseSampler);
        ChunkNoiseSampler.ValueSampler valueSampler3 = this.secondOrePlacementNoiseSampler.create(chunkNoiseSampler);
        BlockState blockState = null;
        return (x, y, z) -> {
            AbstractRandom abstractRandom = this.field_34662.createRandom(x, y, z);
            double d = valueSampler.sample();
            NoiseColumnSampler.VeinType veinType = this.getVeinType(d, y);
            if (veinType == null) {
                return blockState;
            }

            if (abstractRandom.nextFloat() > 0.7F) {
                return blockState;
            }

            if (this.shouldPlaceOreVeinBlock(valueSampler2.sample(), valueSampler3.sample())) {
                double e = MathHelper.clampedLerpFromProgress(Math.abs(d), 0.4F, 0.6F, 0.1F, 0.3F);
                if (abstractRandom.nextFloat() < e && this.field_34656.sample(x, y, z) > -0.3F) {
                    return abstractRandom.nextFloat() < 0.02F ? veinType.rawBlock : veinType.ore;
                } else {
                    return veinType.stone;
                }
            } else {
                return blockState;
            }
        };
    }

    protected int method_38383(int x, int z, TerrainNoisePoint point) {
        for (int i = this.field_34682 + this.noiseSizeY; i >= this.field_34682; i--) {
            int j = i * this.verticalNoiseResolution;
            double d = -0.703125;
            double e = this.sampleNoiseColumn(x, j, z, point, -0.703125, true);
            if (e > 0.390625) {
                return j;
            }
        }

        return Integer.MAX_VALUE;
    }

    protected AquiferSampler createAquiferSampler(
        ChunkNoiseSampler chunkNoiseSampler, int x, int z, int minimumY, int height, AquiferSampler.FluidLevelSampler fluidLevelSampler, boolean hasAquifers
    ) {
        if (!hasAquifers) {
            return AquiferSampler.seaLevel(fluidLevelSampler);
        }

        int i = ChunkSectionPos.getSectionCoord(x);
        int j = ChunkSectionPos.getSectionCoord(z);
        return AquiferSampler.aquifer(
            chunkNoiseSampler,
            new ChunkPos(i, j),
            this.field_34683,
            this.field_35131,
            this.field_35132,
            this.field_34685,
            this.field_34686,
            this,
            minimumY * this.verticalNoiseResolution,
            height * this.verticalNoiseResolution,
            fluidLevelSampler
        );
    }

    protected NoiseSampler getNoiseSampler() {
        return this.noiseSampler;
    }

    @Override
    public MultiNoiseUtil.NoiseValuePoint sample(int x, int y, int z) {
        double d = x + this.sampleShiftNoise(x, 0, z);
        double e = z + this.sampleShiftNoise(z, x, 0);
        float f = (float)this.sampleContinentalnessNoise(d, 0.0, e);
        float g = (float)this.sampleErosionNoise(d, 0.0, e);
        float h = (float)this.sampleWeirdnessNoise(d, 0.0, e);
        double i = this.terrainParameters.getOffset(this.terrainParameters.createNoisePoint(f, g, h));
        return this.method_38378(x, y, z, d, e, f, g, h, i);
    }

    protected MultiNoiseUtil.NoiseValuePoint method_38378(
        int x, int y, int z, double noiseX, double noiseZ, float continentalness, float erosion, float weirdness, double offset
    ) {
        double d = y + this.sampleShiftNoise(y, z, x);
        double e = this.getDepth(BiomeCoords.toBlock(y)) + offset;
        return MultiNoiseUtil.createNoiseValuePoint(
            (float)this.sampleTemperatureNoise(noiseX, d, noiseZ),
            (float)this.sampleHumidityNoise(noiseX, d, noiseZ),
            continentalness,
            erosion,
            (float)e,
            weirdness
        );
    }

    public TerrainNoisePoint createTerrainNoisePoint(int x, int z, float continentalness, float weirdness, float erosion) {
        if (this.islandNoise != null) {
            double d = TheEndBiomeSource.getNoiseAt(this.islandNoise, x / 8, z / 8) - 8.0F;
            double e;
            if (d > 0.0) {
                e = 0.001953125;
            } else {
                e = 0.0078125;
            }

            return new TerrainNoisePoint(d, e, 0.0);
        } else {
            VanillaTerrainParameters.NoisePoint noisePoint = this.terrainParameters.createNoisePoint(continentalness, erosion, weirdness);
            return new TerrainNoisePoint(
                this.terrainParameters.getOffset(noisePoint), this.terrainParameters.getFactor(noisePoint), this.terrainParameters.getPeak(noisePoint)
            );
        }
    }

    public double sampleShiftNoise(int x, int y, int z) {
        return this.shiftNoise.sample(x, y, z) * 4.0;
    }

    public double sampleTemperatureNoise(double x, double y, double z) {
        return this.temperatureNoise.sample(x, 0.0, z);
    }

    public double sampleHumidityNoise(double x, double y, double z) {
        return this.humidityNoise.sample(x, 0.0, z);
    }

    public double sampleContinentalnessNoise(double x, double y, double z) {
        if (SharedConstants.DEBUG_BIOME_SOURCE) {
            if (SharedConstants.method_37896((int)x * 4, (int)z * 4)) {
                return -1.0;
            }

            double d = MathHelper.fractionalPart(x / 2048.0) * 2.0 - 1.0;
            return d * d * (d < 0.0 ? -1 : 1);
        } else if (SharedConstants.field_34372) {
            double e = x * 0.005;
            return Math.sin(e + 0.5 * Math.sin(e));
        } else {
            return this.continentalnessNoise.sample(x, y, z);
        }
    }

    public double sampleErosionNoise(double x, double y, double z) {
        if (SharedConstants.DEBUG_BIOME_SOURCE) {
            if (SharedConstants.method_37896((int)x * 4, (int)z * 4)) {
                return -1.0;
            }

            double d = MathHelper.fractionalPart(z / 256.0) * 2.0 - 1.0;
            return d * d * (d < 0.0 ? -1 : 1);
        } else if (SharedConstants.field_34372) {
            double e = z * 0.005;
            return Math.sin(e + 0.5 * Math.sin(e));
        } else {
            return this.erosionNoise.sample(x, y, z);
        }
    }

    public double sampleWeirdnessNoise(double x, double y, double z) {
        return this.weirdnessNoise.sample(x, y, z);
    }

    private double method_38398(int x, int y, int z) {
        double d = 0.75;
        double e = 0.5;
        double f = 0.37;
        double g = this.field_34647.sample(x * 0.75, y * 0.5, z * 0.75) + 0.37;
        int i = -10;
        double h = (y - -10) / 40.0;
        double j = 0.3;
        return g + MathHelper.clampedLerp(0.3, 0.0, h);
    }

    private double method_38402(int x, int y, int z) {
        double d = 0.0;
        double e = 2.0;
        double f = NoiseHelper.lerpFromProgress(this.field_34635, x, y, z, 0.0, 2.0);
        double g = 0.0;
        double h = 1.1;
        double i = NoiseHelper.lerpFromProgress(this.field_34636, x, y, z, 0.0, 1.1);
        i = Math.pow(i, 3.0);
        double j = 25.0;
        double k = 0.3;
        double l = this.field_34634.sample(x * 25.0, y * 0.3, z * 25.0);
        l = i * (l * 2.0 - f);
        return l > 0.03 ? l : Double.NEGATIVE_INFINITY;
    }

    private double method_38405(int x, int y, int z) {
        double d = this.field_34633.sample(x, y * 8, z);
        return MathHelper.square(d) * 4.0;
    }

    private double method_38408(int x, int y, int z) {
        double d = this.field_34643.sample(x * 2, y, z * 2);
        double e = NoiseColumnSampler.CaveScaler.scaleTunnels(d);
        double f = 0.065;
        double g = 0.088;
        double h = NoiseHelper.lerpFromProgress(this.field_34644, x, y, z, 0.065, 0.088);
        double i = sample(this.field_34641, x, y, z, e);
        double j = Math.abs(e * i) - h;
        double k = sample(this.field_34642, x, y, z, e);
        double l = Math.abs(e * k) - h;
        return method_38395(Math.max(j, l));
    }

    private double method_38410(int x, int y, int z) {
        double d = this.field_34639.sample(x * 2, y, z * 2);
        double e = NoiseColumnSampler.CaveScaler.scaleCaves(d);
        double f = 0.6;
        double g = 1.3;
        double h = NoiseHelper.lerpFromProgress(this.field_34640, x * 2, y, z * 2, 0.6, 1.3);
        double i = sample(this.field_34637, x, y, z, e);
        double j = 0.083;
        double k = Math.abs(e * i) - 0.083 * h;
        int l = this.field_34682;
        int m = 8;
        double n = NoiseHelper.lerpFromProgress(this.field_34638, x, 0.0, z, l, 8.0);
        double o = Math.abs(n - y / 8.0) - 1.0 * h;
        o = o * o * o;
        return method_38395(Math.max(o, k));
    }

    private double method_38411(int x, int y, int z) {
        double d = NoiseHelper.lerpFromProgress(this.field_34646, x, y, z, 0.0, 0.1);
        return (0.4 - Math.abs(this.field_34645.sample(x, y, z))) * d;
    }

    private static double method_38395(double d) {
        return MathHelper.clamp(d, -1.0, 1.0);
    }

    private static double sample(DoublePerlinNoiseSampler sampler, double x, double y, double z, double d) {
        return sampler.sample(x / d, y / d, z / d);
    }

    private boolean shouldPlaceOreVeinBlock(double firstOrePlacementNoise, double secondOrePlacementNoise) {
        double d = Math.abs(1.0 * firstOrePlacementNoise) - 0.08F;
        double e = Math.abs(1.0 * secondOrePlacementNoise) - 0.08F;
        return Math.max(d, e) < 0.0;
    }

    @Nullable
    private NoiseColumnSampler.VeinType getVeinType(double oreFrequencyNoise, int y) {
        NoiseColumnSampler.VeinType veinType = oreFrequencyNoise > 0.0 ? NoiseColumnSampler.VeinType.COPPER : NoiseColumnSampler.VeinType.IRON;
        int i = veinType.maxY - y;
        int j = y - veinType.minY;
        if (j >= 0 && i >= 0) {
            int k = Math.min(i, j);
            double d = MathHelper.clampedLerpFromProgress(k, 0.0, 20.0, -0.2, 0.0);
            return Math.abs(oreFrequencyNoise) + d < 0.4F ? null : veinType;
        } else {
            return null;
        }
    }

    static final class CaveScaler {
        private CaveScaler() {
        }

        static double scaleCaves(double value) {
            if (value < -0.75) {
                return 0.5;
            } else if (value < -0.5) {
                return 0.75;
            } else if (value < 0.5) {
                return 1.0;
            } else {
                return value < 0.75 ? 2.0 : 3.0;
            }
        }

        static double scaleTunnels(double value) {
            if (value < -0.5) {
                return 0.75;
            } else if (value < 0.0) {
                return 1.0;
            } else {
                return value < 0.5 ? 1.5 : 2.0;
            }
        }
    }

    enum VeinType {
        COPPER(Blocks.COPPER_ORE.getDefaultState(), Blocks.RAW_COPPER_BLOCK.getDefaultState(), Blocks.GRANITE.getDefaultState(), 0, 50),
        IRON(Blocks.DEEPSLATE_IRON_ORE.getDefaultState(), Blocks.RAW_IRON_BLOCK.getDefaultState(), Blocks.TUFF.getDefaultState(), -60, -8);

        final BlockState ore;
        final BlockState rawBlock;
        final BlockState stone;
        final int minY;
        final int maxY;

        VeinType(BlockState ore, BlockState rawBlock, BlockState stone, int minY, int maxY) {
            this.ore = ore;
            this.rawBlock = rawBlock;
            this.stone = stone;
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}

