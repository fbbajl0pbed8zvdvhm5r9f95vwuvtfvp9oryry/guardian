package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0);
    protected static final Box SHAPE_ABOVE = new Box(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);

    protected FarmlandBlock() {
        super(Material.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(MOISTURE, 0));
        this.setTicksRandomly(true);
        this.setOpacity(255);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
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
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        int i = blockState.get(MOISTURE);
        if (!this.isNearWater(world, blockPos) && !world.isRaining(blockPos.up())) {
            if (i > 0) {
                world.setBlockState(blockPos, blockState.set(MOISTURE, i - 1), 2);
            } else if (!this.isUnderCrop(world, blockPos)) {
                this.setDirt(world, blockPos);
            }
        } else if (i < 7) {
            world.setBlockState(blockPos, blockState.set(MOISTURE, 7), 2);
        }
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        if (!world.isClient
            && world.random.nextFloat() < f - 0.5F
            && entity instanceof LivingEntity
            && (entity instanceof PlayerEntity || world.getGameRules().getBoolean("mobGriefing"))
            && entity.width * entity.width * entity.height > 0.512F) {
            this.setDirt(world, blockPos);
        }

        super.onFallenOn(world, blockPos, entity, f);
    }

    private void setDirt(World world, BlockPos blockPos) {
        BlockState blockState = Blocks.DIRT.defaultState();
        world.setBlockState(blockPos, blockState);
        Box box = SHAPE_ABOVE.move(blockPos);

        for (Entity entity : world.getEntities(null, box)) {
            double d = Math.min(box.maxY - box.minY, box.maxY - entity.getShape().minY);
            entity.setPosition(entity.x, entity.y + d + 0.001, entity.z);
        }
    }

    private boolean isUnderCrop(World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.up()).getBlock();
        return block instanceof WheatBlock || block instanceof StemBlock;
    }

    private boolean isNearWater(World world, BlockPos blockPos) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-4, 0, -4), blockPos.add(4, 1, 4))) {
            if (world.getBlockState(mutable).getMaterial() == Material.WATER) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        super.neighborChanged(blockState, world, blockPos, block, blockPos2);
        if (world.getBlockState(blockPos.up()).getMaterial().isSolid()) {
            this.setDirt(world, blockPos);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        if (world.getBlockState(blockPos.up()).getMaterial().isSolid()) {
            this.setDirt(world, blockPos);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        switch (direction) {
            case UP:
                return true;
            case NORTH:
            case SOUTH:
            case WEST:
            case EAST:
                BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
                Block block = blockState2.getBlock();
                return !blockState2.isSolidRender() && block != Blocks.FARMLAND && block != Blocks.GRASS_PATH;
            default:
                return super.shouldRenderFace(blockState, worldView, blockPos, direction);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Blocks.DIRT.getDropItem(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT), random, i);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(MOISTURE, i & 7);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(MOISTURE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, MOISTURE);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

