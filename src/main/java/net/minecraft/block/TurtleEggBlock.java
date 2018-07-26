package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TurtleEggBlock extends Block {
    private static final VoxelShape ONE_SHAPE = Block.block(3.0, 0.0, 3.0, 12.0, 7.0, 12.0);
    private static final VoxelShape MULTIPLE_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);
    public static final IntegerProperty HATCH = net.minecraft.state.property.Properties.HATCH;
    public static final IntegerProperty EGGS = net.minecraft.state.property.Properties.EGGS;

    public TurtleEggBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(HATCH, 0).set(EGGS, 1));
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        this.trample(world, blockPos, entity, 100);
        super.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        if (!(entity instanceof ZombieEntity)) {
            this.trample(world, blockPos, entity, 3);
        }

        super.onFallenOn(world, blockPos, entity, f);
    }

    private void trample(World world, BlockPos blockPos, Entity entity, int i) {
        if (!this.canTrample(world, entity)) {
            super.onSteppedOn(world, blockPos, entity);
        } else {
            if (!world.isClient && world.random.nextInt(i) == 0) {
                this.decrease(world, blockPos, world.getBlockState(blockPos));
            }
        }
    }

    private void decrease(World world, BlockPos blockPos, BlockState blockState) {
        world.playSound(null, blockPos, SoundEvents.ENTITY_TURTLE_EGG_BREAK, SoundCategory.BLOCKS, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
        int i = blockState.get(EGGS);
        if (i <= 1) {
            world.breakBlock(blockPos, false);
        } else {
            world.setBlockState(blockPos, blockState.set(EGGS, i - 1), 2);
            world.doEvent(2001, blockPos, Block.serialize(blockState));
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (this.shouldUpdateHatch(world) && this.canSurvive(world, blockPos)) {
            int i = blockState.get(HATCH);
            if (i < 2) {
                world.playSound(null, blockPos, SoundEvents.ENTITY_TURTLE_EGG_CRACK, SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
                world.setBlockState(blockPos, blockState.set(HATCH, i + 1), 2);
            } else {
                world.playSound(null, blockPos, SoundEvents.ENTITY_TURTLE_EGG_HATCH, SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
                world.removeBlock(blockPos);
                if (!world.isClient) {
                    for (int j = 0; j < blockState.get(EGGS); j++) {
                        world.doEvent(2001, blockPos, Block.serialize(blockState));
                        TurtleEntity turtleEntity = new TurtleEntity(world);
                        turtleEntity.setBreedingAge(-24000);
                        turtleEntity.setHomePos(blockPos);
                        turtleEntity.setPositionAndAngles(blockPos.getX() + 0.3 + j * 0.2, blockPos.getY(), blockPos.getZ() + 0.3, 0.0F, 0.0F);
                        world.addEntity(turtleEntity);
                    }
                }
            }
        }
    }

    private boolean canSurvive(BlockView blockView, BlockPos blockPos) {
        return blockView.getBlockState(blockPos.down()).getBlock() == Blocks.SAND;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (this.canSurvive(world, blockPos) && !world.isClient) {
            world.doEvent(2005, blockPos, 0);
        }
    }

    private boolean shouldUpdateHatch(World world) {
        float f = world.getTimeOfDay(1.0F);
        return f < 0.69 && f > 0.65 ? true : world.random.nextInt(500) == 0;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        this.decrease(world, blockPos, blockState);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return blockPlaceContext.getItem().getItem() == this.asItem() && blockState.get(EGGS) < 4 ? true : super.canBeReplaced(blockState, blockPlaceContext);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        return blockState.getBlock() == this ? blockState.set(EGGS, Math.min(4, blockState.get(EGGS) + 1)) : super.getPlacementState(blockPlaceContext);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(EGGS) > 1 ? MULTIPLE_SHAPE : ONE_SHAPE;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH, EGGS);
    }

    private boolean canTrample(World world, Entity entity) {
        if (entity instanceof TurtleEntity) {
            return false;
        } else {
            return entity instanceof LivingEntity && !(entity instanceof PlayerEntity) ? world.getGameRules().getBoolean("mobGriefing") : true;
        }
    }
}

