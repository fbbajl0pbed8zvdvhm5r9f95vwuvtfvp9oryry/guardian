package net.minecraft.world.level.levelgen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class UnderwaterCaveWorldCarver extends CaveWorldCarver {
    public UnderwaterCaveWorldCarver(Codec<CaveCarverConfiguration> codec) {
        super(codec);
        this.replaceableBlocks = ImmutableSet.of(
            Blocks.STONE,
            Blocks.GRANITE,
            Blocks.DIORITE,
            Blocks.ANDESITE,
            Blocks.DIRT,
            Blocks.COARSE_DIRT,
            Blocks.PODZOL,
            Blocks.GRASS_BLOCK,
            Blocks.TERRACOTTA,
            Blocks.WHITE_TERRACOTTA,
            Blocks.ORANGE_TERRACOTTA,
            Blocks.MAGENTA_TERRACOTTA,
            Blocks.LIGHT_BLUE_TERRACOTTA,
            Blocks.YELLOW_TERRACOTTA,
            Blocks.LIME_TERRACOTTA,
            Blocks.PINK_TERRACOTTA,
            Blocks.GRAY_TERRACOTTA,
            Blocks.LIGHT_GRAY_TERRACOTTA,
            Blocks.CYAN_TERRACOTTA,
            Blocks.PURPLE_TERRACOTTA,
            Blocks.BLUE_TERRACOTTA,
            Blocks.BROWN_TERRACOTTA,
            Blocks.GREEN_TERRACOTTA,
            Blocks.RED_TERRACOTTA,
            Blocks.BLACK_TERRACOTTA,
            Blocks.SANDSTONE,
            Blocks.RED_SANDSTONE,
            Blocks.MYCELIUM,
            Blocks.SNOW,
            Blocks.SAND,
            Blocks.GRAVEL,
            Blocks.WATER,
            Blocks.LAVA,
            Blocks.OBSIDIAN,
            Blocks.PACKED_ICE
        );
    }

    @Override
    protected boolean hasDisallowedLiquid(ChunkAccess chunk, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        return false;
    }

    /**
     * Carves a single block, replacing it with the appropiate state if possible, and handles replacing exposed dirt with grass.
     * 
     * @param pos The position to carve at. The method does not mutate this position.
     * @param checkPos An additional mutable block position object to be used and modified by the method
     * @param reachedSurface Set to true if the block carved was the surface, which is checked as being either grass or mycelium
     */
    protected boolean carveBlock(
        CarvingContext context,
        CaveCarverConfiguration config,
        ChunkAccess chunk,
        Function<BlockPos, Biome> biomeAccessor,
        BitSet carvingMask,
        Random random,
        BlockPos.MutableBlockPos pos,
        BlockPos.MutableBlockPos checkPos,
        Aquifer aquifer,
        MutableBoolean reachedSurface
    ) {
        return carveBlock(this, chunk, random, pos, checkPos, aquifer);
    }

    protected static boolean carveBlock(
        WorldCarver<?> carver, ChunkAccess chunk, Random random, BlockPos.MutableBlockPos pos, BlockPos.MutableBlockPos mutablePos, Aquifer aquifer
    ) {
        if (aquifer.computeState(WorldCarver.STONE_SOURCE, pos.getX(), pos.getY(), pos.getZ(), Double.NEGATIVE_INFINITY).isAir()) {
            return false;
        }

        BlockState blockState = chunk.getBlockState(pos);
        if (!carver.canReplaceBlock(blockState)) {
            return false;
        }

        if (pos.getY() == 10) {
            float f = random.nextFloat();
            if (f < 0.25) {
                chunk.setBlockState(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), false);
                chunk.getBlockTicks().scheduleTick(pos, Blocks.MAGMA_BLOCK, 0);
            } else {
                chunk.setBlockState(pos, Blocks.OBSIDIAN.defaultBlockState(), false);
            }

            return true;
        } else {
            if (pos.getY() < 10) {
                chunk.setBlockState(pos, Blocks.LAVA.defaultBlockState(), false);
                return false;
            }

            chunk.setBlockState(pos, WATER.createLegacyBlock(), false);
            int i = chunk.getPos().x;
            int j = chunk.getPos().z;

            for (Direction direction : LiquidBlock.POSSIBLE_FLOW_DIRECTIONS) {
                mutablePos.setWithOffset(pos, direction);
                if (SectionPos.blockToSectionCoord(mutablePos.getX()) != i
                    || SectionPos.blockToSectionCoord(mutablePos.getZ()) != j
                    || chunk.getBlockState(mutablePos).isAir()) {
                    chunk.getLiquidTicks().scheduleTick(pos, WATER.getType(), 0);
                    break;
                }
            }

            return true;
        }
    }
}

