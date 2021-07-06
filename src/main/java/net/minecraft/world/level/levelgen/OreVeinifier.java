package net.minecraft.world.level.levelgen;

import java.util.Random;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class OreVeinifier {
    private static final float RARITY = 1.0F;
    private static final float RIDGE_NOISE_FREQUENCY = 4.0F;
    private static final float THICKNESS = 0.08F;
    private static final float VEININESS_THRESHOLD = 0.5F;
    private static final double VEININESS_FREQUENCY = 1.5;
    private static final int EDGE_ROUNDOFF_BEGIN = 20;
    private static final double MAX_EDGE_ROUNDOFF = 0.2;
    private static final float VEIN_SOLIDNESS = 0.7F;
    private static final float MIN_RICHNESS = 0.1F;
    private static final float MAX_RICHNESS = 0.3F;
    private static final float MAX_RICHNESS_THRESHOLD = 0.6F;
    private static final float CHANCE_OF_RAW_ORE_BLOCK = 0.02F;
    private static final float SKIP_ORE_IF_GAP_NOISE_IS_BELOW = -0.3F;
    private final int veinMaxY;
    private final int veinMinY;
    private final BlockState normalBlock;
    private final NormalNoise veininessNoiseSource;
    private final NormalNoise veinANoiseSource;
    private final NormalNoise veinBNoiseSource;
    private final NormalNoise gapNoise;
    private final int cellWidth;
    private final int cellHeight;

    public OreVeinifier(long seed, BlockState normalBlock, int cellWidth, int cellHeight, int minY) {
        Random random = new Random(seed);
        this.normalBlock = normalBlock;
        this.veininessNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.veinANoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.veinBNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.gapNoise = NormalNoise.create(new SimpleRandomSource(0L), -5, 1.0);
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.veinMaxY = Stream.of(OreVeinifier.VeinType.values()).mapToInt(veinType -> veinType.maxY).max().orElse(minY);
        this.veinMinY = Stream.of(OreVeinifier.VeinType.values()).mapToInt(veinType -> veinType.minY).min().orElse(minY);
    }

    public void fillVeininessNoiseColumn(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, this.veininessNoiseSource, 1.5, minCellY, cellCountY);
    }

    public void fillNoiseColumnA(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, this.veinANoiseSource, 4.0, minCellY, cellCountY);
    }

    public void fillNoiseColumnB(double[] noiseValues, int cellX, int cellZ, int minCellY, int cellCountY) {
        this.fillNoiseColumn(noiseValues, cellX, cellZ, this.veinBNoiseSource, 4.0, minCellY, cellCountY);
    }

    public void fillNoiseColumn(double[] noiseValues, int cellX, int cellZ, NormalNoise noise, double frequency, int minCellY, int cellCountY) {
        for (int i = 0; i < cellCountY; i++) {
            int j = i + minCellY;
            int k = cellX * this.cellWidth;
            int l = j * this.cellHeight;
            int m = cellZ * this.cellWidth;
            double d;
            if (l >= this.veinMinY && l <= this.veinMaxY) {
                d = noise.getValue(k * frequency, l * frequency, m * frequency);
            } else {
                d = 0.0;
            }

            noiseValues[i] = d;
        }
    }

    public BlockState oreVeinify(RandomSource random, int x, int y, int z, double veininess, double veinA, double veinB) {
        BlockState blockState = this.normalBlock;
        OreVeinifier.VeinType veinType = this.getVeinType(veininess, y);
        if (veinType == null) {
            return blockState;
        }

        if (random.nextFloat() > 0.7F) {
            return blockState;
        }

        if (this.isVein(veinA, veinB)) {
            double d = Mth.clampedMap(Math.abs(veininess), 0.5, 0.6F, 0.1F, 0.3F);
            if (random.nextFloat() < d && this.gapNoise.getValue(x, y, z) > -0.3F) {
                return random.nextFloat() < 0.02F ? veinType.rawOreBlock : veinType.ore;
            } else {
                return veinType.filler;
            }
        } else {
            return blockState;
        }
    }

    private boolean isVein(double veinA, double veinB) {
        double d = Math.abs(1.0 * veinA) - 0.08F;
        double e = Math.abs(1.0 * veinB) - 0.08F;
        return Math.max(d, e) < 0.0;
    }

    @Nullable
    private OreVeinifier.VeinType getVeinType(double veininess, int y) {
        OreVeinifier.VeinType veinType = veininess > 0.0 ? OreVeinifier.VeinType.COPPER : OreVeinifier.VeinType.IRON;
        int i = veinType.maxY - y;
        int j = y - veinType.minY;
        if (j >= 0 && i >= 0) {
            int k = Math.min(i, j);
            double d = Mth.clampedMap(k, 0.0, 20.0, -0.2, 0.0);
            return Math.abs(veininess) + d < 0.5 ? null : veinType;
        } else {
            return null;
        }
    }

    enum VeinType {
        COPPER(Blocks.COPPER_ORE.defaultBlockState(), Blocks.RAW_COPPER_BLOCK.defaultBlockState(), Blocks.GRANITE.defaultBlockState(), 0, 50),
        IRON(Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), Blocks.RAW_IRON_BLOCK.defaultBlockState(), Blocks.TUFF.defaultBlockState(), -60, -8);

        final BlockState ore;
        final BlockState rawOreBlock;
        final BlockState filler;
        final int minY;
        final int maxY;

        VeinType(BlockState ore, BlockState rawOreBlock, BlockState filler, int minY, int maxY) {
            this.ore = ore;
            this.rawOreBlock = rawOreBlock;
            this.filler = filler;
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}

