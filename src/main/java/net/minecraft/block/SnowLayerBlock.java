package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SnowLayerBlock extends Block {
    public static final IntegerProperty LAYERS = IntegerProperty.of("layers", 1, 8);

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setDefaultState(this.stateDefinition.any().set(LAYERS, 1));
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.resetShape();
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos).get(LAYERS) < 5;
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        int i = blockState.get(LAYERS) - 1;
        float f = 0.125F;
        Box box = blockState.getShape();
        return new Box(
            blockPos.getX() + box.minX,
            blockPos.getY() + box.minY,
            blockPos.getZ() + box.minZ,
            blockPos.getX() + box.maxX,
            blockPos.getY() + i * f,
            blockPos.getZ() + box.maxZ
        );
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        this.updateShape(blockState.get(LAYERS));
    }

    protected void updateShape(int i) {
        this.setShape(new Box(0.0, 0.0, 0.0, 1.0, i / 8.0F, 1.0));
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos.down());
        Block block = blockState.getBlock();
        if (block != Blocks.ICE && block != Blocks.PACKED_ICE) {
            if (blockState.getMaterial() == Material.LEAVES) {
                return true;
            } else {
                return block == this && blockState.get(LAYERS) >= 7 ? true : blockState.isSolidRender() && blockState.getMaterial().blocksMovement();
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canBePlaced(world, blockPos)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack
    ) {
        dropItem(world, blockPos, new ItemStack(Items.SNOWBALL, blockState.get(LAYERS) + 1, 0));
        world.removeBlock(blockPos);
        playerEntity.incrementStat(Stats.blockMined(Block.getId(this)));
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.SNOWBALL;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (world.getLight(LightType.BLOCK, blockPos) > 11) {
            this.dropItems(world, blockPos, world.getBlockState(blockPos), 0);
            world.removeBlock(blockPos);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return direction == Direction.UP ? true : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(LAYERS, (i & 7) + 1);
    }

    @Override
    public boolean canBeReplaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos).get(LAYERS) == 1;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(LAYERS) - 1;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, LAYERS);
    }
}

