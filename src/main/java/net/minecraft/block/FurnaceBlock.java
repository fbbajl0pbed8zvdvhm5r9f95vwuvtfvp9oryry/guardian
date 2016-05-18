package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private final boolean lit;
    private static boolean ignoreBlockRemoval;

    protected FurnaceBlock(boolean bl) {
        super(Material.STONE);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.lit = bl;
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.updateFacing(world, blockPos, blockState);
    }

    private void updateFacing(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient) {
            BlockState blockState2 = world.getBlockState(blockPos.north());
            BlockState blockState3 = world.getBlockState(blockPos.south());
            BlockState blockState4 = world.getBlockState(blockPos.west());
            BlockState blockState5 = world.getBlockState(blockPos.east());
            Direction direction = blockState.get(FACING);
            if (direction == Direction.NORTH && blockState2.isOpaque() && !blockState3.isOpaque()) {
                direction = Direction.SOUTH;
            } else if (direction == Direction.SOUTH && blockState3.isOpaque() && !blockState2.isOpaque()) {
                direction = Direction.NORTH;
            } else if (direction == Direction.WEST && blockState4.isOpaque() && !blockState5.isOpaque()) {
                direction = Direction.EAST;
            } else if (direction == Direction.EAST && blockState5.isOpaque() && !blockState4.isOpaque()) {
                direction = Direction.WEST;
            }

            world.setBlockState(blockPos, blockState.set(FACING, direction), 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (this.lit) {
            Direction direction = blockState.get(FACING);
            double d = blockPos.getX() + 0.5;
            double e = blockPos.getY() + random.nextDouble() * 6.0 / 16.0;
            double f = blockPos.getZ() + 0.5;
            double g = 0.52;
            double h = random.nextDouble() * 0.6 - 0.3;
            if (random.nextDouble() < 0.1) {
                world.playSound(
                    blockPos.getX() + 0.5,
                    blockPos.getY(),
                    blockPos.getZ() + 0.5,
                    SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE,
                    SoundCategory.BLOCKS,
                    1.0F,
                    1.0F,
                    false
                );
            }

            switch (direction) {
                case WEST:
                    world.addParticle(ParticleType.SMOKE_NORMAL, d - 0.52, e, f + h, 0.0, 0.0, 0.0);
                    world.addParticle(ParticleType.FLAME, d - 0.52, e, f + h, 0.0, 0.0, 0.0);
                    break;
                case EAST:
                    world.addParticle(ParticleType.SMOKE_NORMAL, d + 0.52, e, f + h, 0.0, 0.0, 0.0);
                    world.addParticle(ParticleType.FLAME, d + 0.52, e, f + h, 0.0, 0.0, 0.0);
                    break;
                case NORTH:
                    world.addParticle(ParticleType.SMOKE_NORMAL, d + h, e, f - 0.52, 0.0, 0.0, 0.0);
                    world.addParticle(ParticleType.FLAME, d + h, e, f - 0.52, 0.0, 0.0, 0.0);
                    break;
                case SOUTH:
                    world.addParticle(ParticleType.SMOKE_NORMAL, d + h, e, f + 0.52, 0.0, 0.0, 0.0);
                    world.addParticle(ParticleType.FLAME, d + h, e, f + 0.52, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        @Nullable ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof FurnaceBlockEntity) {
            playerEntity.openChestMenu((FurnaceBlockEntity)blockEntity);
            playerEntity.incrementStat(Stats.FURNACE_INTERACTIONS);
        }

        return true;
    }

    public static void updateLitState(boolean bl, World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        ignoreBlockRemoval = true;
        if (bl) {
            world.setBlockState(blockPos, Blocks.LIT_FURNACE.defaultState().set(FACING, blockState.get(FACING)), 3);
            world.setBlockState(blockPos, Blocks.LIT_FURNACE.defaultState().set(FACING, blockState.get(FACING)), 3);
        } else {
            world.setBlockState(blockPos, Blocks.FURNACE.defaultState().set(FACING, blockState.get(FACING)), 3);
            world.setBlockState(blockPos, Blocks.FURNACE.defaultState().set(FACING, blockState.get(FACING)), 3);
        }

        ignoreBlockRemoval = false;
        if (blockEntity != null) {
            blockEntity.cancelRemoval();
            world.setBlockEntity(blockPos, blockEntity);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new FurnaceBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos, blockState.set(FACING, livingEntity.getHorizontalFacing().getOpposite()), 2);
        if (itemStack.hasCustomHoverName()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof FurnaceBlockEntity) {
                ((FurnaceBlockEntity)blockEntity).setCustomName(itemStack.getHoverName());
            }
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (!ignoreBlockRemoval) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof FurnaceBlockEntity) {
                InventoryUtils.dropItems(world, blockPos, (FurnaceBlockEntity)blockEntity);
                world.updateNeighborComparators(blockPos, this);
            }
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return InventoryMenu.getAnalogSignal(world.getBlockEntity(blockPos));
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Blocks.FURNACE);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction = Direction.byId(i);
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = Direction.NORTH;
        }

        return this.defaultState().set(FACING, direction);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

