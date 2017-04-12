package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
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
    protected static final Box[] SHAPES = new Box[]{
        new Box(0.0, 0.0, 0.0, 1.0, 0.0, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.125, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.25, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.375, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.625, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 0.875, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };

    protected SnowLayerBlock() {
        super(Material.SNOW_LAYER);
        this.setDefaultState(this.stateDefinition.any().set(LAYERS, 1));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES[blockState.get(LAYERS)];
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos).get(LAYERS) < 5;
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(LAYERS) == 8;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = blockState.get(LAYERS) - 1;
        float f = 0.125F;
        Box box = blockState.getShape(worldView, blockPos);
        return new Box(box.minX, box.minY, box.minZ, box.maxX, i * 0.125F, box.maxZ);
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
    public boolean canBePlaced(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos.down());
        Block block = blockState.getBlock();
        if (block != Blocks.ICE && block != Blocks.PACKED_ICE) {
            if (blockState.getMaterial() == Material.LEAVES) {
                return true;
            } else {
                return block == this && blockState.get(LAYERS) == 8 ? true : blockState.getFaceShape(world, blockPos.down(), Direction.UP) == FaceShape.SOLID;
            }
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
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
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        dropItem(world, blockPos, new ItemStack(Items.SNOWBALL, blockState.get(LAYERS) + 1, 0));
        world.removeBlock(blockPos);
        playerEntity.incrementStat(Stats.blockMined(this));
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
        if (direction == Direction.UP) {
            return true;
        }

        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        return blockState2.getBlock() == this && blockState2.get(LAYERS) >= blockState.get(LAYERS)
            ? false
            : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(LAYERS, (i & 7) + 1);
    }

    @Override
    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos).get(LAYERS) == 1;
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

