package net.minecraft.world.level.levelgen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class NetherWorldCarver extends CaveWorldCarver {
    public NetherWorldCarver(Codec<CarverConfiguration> codec) {
        super(codec);
        this.replaceableBlocks = ImmutableSet.of(Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.GRASS_BLOCK, Blocks.NETHERRACK, Blocks.SOUL_SAND, Blocks.SOUL_SOIL, Blocks.CRIMSON_NYLIUM, Blocks.WARPED_NYLIUM, Blocks.NETHER_WART_BLOCK, Blocks.WARPED_WART_BLOCK, Blocks.BASALT, Blocks.BLACKSTONE);
        this.liquids = ImmutableSet.of(Fluids.LAVA, Fluids.WATER);
    }

    protected int getCaveBound() {
        return 10;
    }

    protected float getThickness(Random random) {
        return (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
    }

    protected double getYScale() {
        return 5.0;
    }

    protected int getCaveY(CarvingContext carvingContext, Random random) {
        return random.nextInt(carvingContext.getGenDepth());
    }

    protected boolean carveBlock(CarvingContext carvingContext, CarverConfiguration carverConfiguration, ChunkAccess chunkAccess, Function<BlockPos, Biome> function, BitSet bitSet, Random random, BlockPos.MutableBlockPos mutableBlockPos, BlockPos.MutableBlockPos mutableBlockPos2, int i, MutableBoolean mutableBoolean) {
        if (this.canReplaceBlock(chunkAccess.getBlockState(mutableBlockPos))) {
            BlockState blockState2;
            if (mutableBlockPos.getY() <= carvingContext.getMinGenY() + 31) {
                blockState2 = LAVA.createLegacyBlock();
            } else {
                blockState2 = CAVE_AIR;
            }

            chunkAccess.setBlockState(mutableBlockPos, blockState2, false);
            return true;
        } else {
            return false;
        }
    }
}

