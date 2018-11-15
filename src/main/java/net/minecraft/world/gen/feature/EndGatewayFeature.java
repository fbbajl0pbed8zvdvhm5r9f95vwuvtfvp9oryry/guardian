package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class EndGatewayFeature extends Feature<EndGatewayConfiguration> {
    public EndGatewayFeature(Function<Dynamic<?>, ? extends EndGatewayConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        EndGatewayConfiguration endGatewayConfiguration
    ) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-1, -2, -1), blockPos.add(1, 2, 1))) {
            boolean bl = mutable.getX() == blockPos.getX();
            boolean bl2 = mutable.getY() == blockPos.getY();
            boolean bl3 = mutable.getZ() == blockPos.getZ();
            boolean bl4 = Math.abs(mutable.getY() - blockPos.getY()) == 2;
            if (bl && bl2 && bl3) {
                BlockPos blockPos2 = mutable.immutable();
                this.setBlockState(worldAccess, blockPos2, Blocks.END_GATEWAY.defaultState());
                if (endGatewayConfiguration.isExitExact()) {
                    BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos2);
                    if (blockEntity instanceof EndGatewayBlockEntity) {
                        EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
                        endGatewayBlockEntity.setExitPos(TheEndDimension.SPAWN_POINT);
                    }
                }
            } else if (bl2) {
                this.setBlockState(worldAccess, mutable, Blocks.AIR.defaultState());
            } else if (bl4 && bl && bl3) {
                this.setBlockState(worldAccess, mutable, Blocks.BEDROCK.defaultState());
            } else if ((bl || bl3) && !bl4) {
                this.setBlockState(worldAccess, mutable, Blocks.BEDROCK.defaultState());
            } else {
                this.setBlockState(worldAccess, mutable, Blocks.AIR.defaultState());
            }
        }

        BlockEntity blockEntity2 = worldAccess.getBlockEntity(blockPos);
        if (blockEntity2 instanceof EndGatewayBlockEntity) {
            EndGatewayBlockEntity endGatewayBlockEntity2 = (EndGatewayBlockEntity)blockEntity2;
            endGatewayBlockEntity2.setExitPos(((TheEndChunkGenerator)abstractChunkGenerator).getSpawnPoint());
        }

        return true;
    }
}

