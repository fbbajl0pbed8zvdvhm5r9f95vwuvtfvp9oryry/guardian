package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FlowerConfiguration;

public abstract class C_8824243 extends Feature<FlowerConfiguration> {
    public C_8824243(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        if (blockPos.getY() < 5) {
            return false;
        }

        int i = 2 + random.nextInt(2);
        int j = 2 + random.nextInt(2);

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-i, 0, -j), blockPos.add(i, 1, j))) {
            int k = blockPos.getX() - blockPos2.getX();
            int l = blockPos.getZ() - blockPos2.getZ();
            if (k * k + l * l <= random.nextFloat() * 10.0F - random.nextFloat() * 6.0F) {
                this.m_6020720(worldAccess, blockPos2, random);
            } else if (random.nextFloat() < 0.031) {
                this.m_6020720(worldAccess, blockPos2, random);
            }
        }

        return true;
    }

    private boolean m_0532222(WorldAccess worldAccess, BlockPos blockPos, Random random) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState = worldAccess.getBlockState(blockPos2);
        return blockState.getBlock() == Blocks.GRASS_PATH
            ? random.nextBoolean()
            : Block.isFaceFull(blockState.getCollisionShape(worldAccess, blockPos2), Direction.UP);
    }

    private void m_6020720(WorldAccess worldAccess, BlockPos blockPos, Random random) {
        if (worldAccess.isAir(blockPos) && this.m_0532222(worldAccess, blockPos, random)) {
            worldAccess.setBlockState(blockPos, this.m_0578791(worldAccess), 4);
        }
    }

    protected abstract BlockState m_0578791(WorldAccess worldAccess);
}

