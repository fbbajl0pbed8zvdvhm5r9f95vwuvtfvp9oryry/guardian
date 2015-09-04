package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireBlock extends Block {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty SUSPENDED = BooleanProperty.of("suspended");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty DISARMED = BooleanProperty.of("disarmed");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");

    public TripwireBlock() {
        super(Material.DECORATION);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(POWERED, false)
                .set(SUSPENDED, false)
                .set(ATTACHED, false)
                .set(DISARMED, false)
                .set(NORTH, false)
                .set(EAST, false)
                .set(SOUTH, false)
                .set(WEST, false)
        );
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.15625F, 1.0F);
        this.setTicksRandomly(true);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(NORTH, shouldConnectTo(worldView, blockPos, blockState, Direction.NORTH))
            .set(EAST, shouldConnectTo(worldView, blockPos, blockState, Direction.EAST))
            .set(SOUTH, shouldConnectTo(worldView, blockPos, blockState, Direction.SOUTH))
            .set(WEST, shouldConnectTo(worldView, blockPos, blockState, Direction.WEST));
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.STRING;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.STRING);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        boolean bl = blockState.get(SUSPENDED);
        boolean bl2 = !World.hasSolidTop(world, blockPos.down());
        if (bl != bl2) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        boolean bl = blockState.get(ATTACHED);
        boolean bl2 = blockState.get(SUSPENDED);
        if (!bl2) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.09375F, 1.0F);
        } else if (!bl) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0625F, 0.0F, 1.0F, 0.15625F, 1.0F);
        }
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        blockState = blockState.set(SUSPENDED, !World.hasSolidTop(world, blockPos.down()));
        world.setBlockState(blockPos, blockState, 3);
        this.updateTripwireHooks(world, blockPos, blockState);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        this.updateTripwireHooks(world, blockPos, blockState.set(POWERED, true));
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!world.isClient) {
            if (playerEntity.getItemInMainHand() != null && playerEntity.getItemInMainHand().getItem() == Items.SHEARS) {
                world.setBlockState(blockPos, blockState.set(DISARMED, true), 4);
            }
        }
    }

    private void updateTripwireHooks(World world, BlockPos blockPos, BlockState blockState) {
        for (Direction direction : new Direction[]{Direction.SOUTH, Direction.WEST}) {
            for (int k = 1; k < 42; k++) {
                BlockPos blockPos2 = blockPos.offset(direction, k);
                BlockState blockState2 = world.getBlockState(blockPos2);
                if (blockState2.getBlock() == Blocks.TRIPWIRE_HOOK) {
                    if (blockState2.get(TripwireHookBlock.FACING) == direction.getOpposite()) {
                        Blocks.TRIPWIRE_HOOK.updateState(world, blockPos2, blockState2, false, true, k, blockState);
                    }
                    break;
                }

                if (blockState2.getBlock() != Blocks.TRIPWIRE) {
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient) {
            if (!blockState.get(POWERED)) {
                this.updateOutputState(world, blockPos);
            }
        }
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (world.getBlockState(blockPos).get(POWERED)) {
                this.updateOutputState(world, blockPos);
            }
        }
    }

    private void updateOutputState(World world, BlockPos blockPos) {
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = blockState.get(POWERED);
        boolean bl2 = false;
        List<? extends Entity> list = world.getEntities(
            null,
            new Box(
                blockPos.getX() + this.minX,
                blockPos.getY() + this.minY,
                blockPos.getZ() + this.minZ,
                blockPos.getX() + this.maxX,
                blockPos.getY() + this.maxY,
                blockPos.getZ() + this.maxZ
            )
        );
        if (!list.isEmpty()) {
            for (Entity entity : list) {
                if (!entity.canAvoidTraps()) {
                    bl2 = true;
                    break;
                }
            }
        }

        if (bl2 != bl) {
            blockState = blockState.set(POWERED, bl2);
            world.setBlockState(blockPos, blockState, 3);
            this.updateTripwireHooks(world, blockPos, blockState);
        }

        if (bl2) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    public static boolean shouldConnectTo(WorldView worldView, BlockPos blockPos, BlockState blockState, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        Block block = blockState2.getBlock();
        if (block == Blocks.TRIPWIRE_HOOK) {
            Direction direction2 = direction.getOpposite();
            return blockState2.get(TripwireHookBlock.FACING) == direction2;
        } else if (block == Blocks.TRIPWIRE) {
            boolean bl = blockState.get(SUSPENDED);
            boolean bl2 = blockState2.get(SUSPENDED);
            return bl == bl2;
        } else {
            return false;
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(POWERED, (i & 1) > 0).set(SUSPENDED, (i & 2) > 0).set(ATTACHED, (i & 4) > 0).set(DISARMED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(POWERED)) {
            i |= 1;
        }

        if (blockState.get(SUSPENDED)) {
            i |= 2;
        }

        if (blockState.get(ATTACHED)) {
            i |= 4;
        }

        if (blockState.get(DISARMED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (mirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, mirror);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED, SUSPENDED, ATTACHED, DISARMED, NORTH, EAST, WEST, SOUTH);
    }
}

