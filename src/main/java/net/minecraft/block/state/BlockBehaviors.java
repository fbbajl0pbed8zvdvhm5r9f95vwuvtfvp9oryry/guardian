package net.minecraft.block.state;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public interface BlockBehaviors {
    boolean doEvent(World world, BlockPos blockPos, int i, int j);

    void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2);

    void updateNeighborShapes(World world, BlockPos blockPos, int i);

    void updateIndirectNeighborShapes(World world, BlockPos blockPos, int i);

    void onAdded(World world, BlockPos blockPos, BlockState blockState);

    void onRemoved(World world, BlockPos blockPos, BlockState blockState);

    void tick(World world, BlockPos blockPos, Random random);

    void randomTick(World world, BlockPos blockPos, Random random);

    void onEntityCollision(World world, BlockPos blockPos, Entity entity);

    void dropItems(World world, BlockPos blockPos, int i);

    void dropItems(World world, BlockPos blockPos, float f, int i);

    boolean use(World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, Direction direction, float f, float g, float h);

    void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity);
}

