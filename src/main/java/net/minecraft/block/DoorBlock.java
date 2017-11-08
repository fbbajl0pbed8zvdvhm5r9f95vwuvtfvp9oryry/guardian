package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<DoorBlock.Hinge> HINGE = EnumProperty.of("hinge", DoorBlock.Hinge.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty<DoorBlock.Half> HALF = EnumProperty.of("half", DoorBlock.Half.class);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);

    protected DoorBlock(Material material) {
        super(material);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(FACING, Direction.NORTH)
                .set(OPEN, false)
                .set(HINGE, DoorBlock.Hinge.LEFT)
                .set(POWERED, false)
                .set(HALF, DoorBlock.Half.LOWER)
        );
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = blockState.resolveVirtualProperties(worldView, blockPos);
        Direction direction = blockState.get(FACING);
        boolean bl = !blockState.get(OPEN);
        boolean bl2 = blockState.get(HINGE) == DoorBlock.Hinge.RIGHT;
        switch (direction) {
            case EAST:
            default:
                return bl ? EAST_SHAPE : (bl2 ? NORTH_SHAPE : SOUTH_SHAPE);
            case SOUTH:
                return bl ? SOUTH_SHAPE : (bl2 ? EAST_SHAPE : WEST_SHAPE);
            case WEST:
                return bl ? WEST_SHAPE : (bl2 ? SOUTH_SHAPE : NORTH_SHAPE);
            case NORTH:
                return bl ? NORTH_SHAPE : (bl2 ? WEST_SHAPE : EAST_SHAPE);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return I18n.translate((this.getTranslationKey() + ".name").replaceAll("tile", "item"));
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return isOpen(getCombinedMetadata(worldView, blockPos));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    private int getClosingSound() {
        return this.material == Material.IRON ? 1011 : 1012;
    }

    private int getOpeningSound() {
        return this.material == Material.IRON ? 1005 : 1006;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.getBlock() == Blocks.IRON_DOOR) {
            return MapColor.IRON;
        } else if (blockState.getBlock() == Blocks.WOODEN_DOOR) {
            return PlanksBlock.Variant.OAK.getColor();
        } else if (blockState.getBlock() == Blocks.SPRUCE_DOOR) {
            return PlanksBlock.Variant.SPRUCE.getColor();
        } else if (blockState.getBlock() == Blocks.BIRCH_DOOR) {
            return PlanksBlock.Variant.BIRCH.getColor();
        } else if (blockState.getBlock() == Blocks.JUNGLE_DOOR) {
            return PlanksBlock.Variant.JUNGLE.getColor();
        } else if (blockState.getBlock() == Blocks.ACACIA_DOOR) {
            return PlanksBlock.Variant.ACACIA.getColor();
        } else {
            return blockState.getBlock() == Blocks.DARK_OAK_DOOR ? PlanksBlock.Variant.DARK_OAK.getColor() : super.getMapColor(blockState, worldView, blockPos);
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (this.material == Material.IRON) {
            return false;
        }

        BlockPos blockPos2 = blockState.get(HALF) == DoorBlock.Half.LOWER ? blockPos : blockPos.down();
        BlockState blockState2 = blockPos.equals(blockPos2) ? blockState : world.getBlockState(blockPos2);
        if (blockState2.getBlock() != this) {
            return false;
        }

        blockState = blockState2.next(OPEN);
        world.setBlockState(blockPos2, blockState, 10);
        world.notifyRegionChanged(blockPos2, blockPos);
        world.doEvent(playerEntity, blockState.get(OPEN) ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
        return true;
    }

    public void updateOpenState(World world, BlockPos blockPos, boolean bl) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this) {
            BlockPos blockPos2 = blockState.get(HALF) == DoorBlock.Half.LOWER ? blockPos : blockPos.down();
            BlockState blockState2 = blockPos == blockPos2 ? blockState : world.getBlockState(blockPos2);
            if (blockState2.getBlock() == this && blockState2.get(OPEN) != bl) {
                world.setBlockState(blockPos2, blockState2.set(OPEN, bl), 10);
                world.notifyRegionChanged(blockPos2, blockPos);
                world.doEvent(null, bl ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.get(HALF) == DoorBlock.Half.UPPER) {
            BlockPos blockPos3 = blockPos.down();
            BlockState blockState2 = world.getBlockState(blockPos3);
            if (blockState2.getBlock() != this) {
                world.removeBlock(blockPos);
            } else if (block != this) {
                blockState2.neighborChanged(world, blockPos3, block, blockPos2);
            }
        } else {
            boolean bl = false;
            BlockPos blockPos4 = blockPos.up();
            BlockState blockState3 = world.getBlockState(blockPos4);
            if (blockState3.getBlock() != this) {
                world.removeBlock(blockPos);
                bl = true;
            }

            if (!world.getBlockState(blockPos.down()).isFullBlock()) {
                world.removeBlock(blockPos);
                bl = true;
                if (blockState3.getBlock() == this) {
                    world.removeBlock(blockPos4);
                }
            }

            if (bl) {
                if (!world.isClient) {
                    this.dropItems(world, blockPos, blockState, 0);
                }
            } else {
                boolean bl2 = world.hasNeighborSignal(blockPos) || world.hasNeighborSignal(blockPos4);
                if (block != this && (bl2 || block.defaultState().isSignalSource()) && bl2 != blockState3.get(POWERED)) {
                    world.setBlockState(blockPos4, blockState3.set(POWERED, bl2), 2);
                    if (bl2 != blockState.get(OPEN)) {
                        world.setBlockState(blockPos, blockState.set(OPEN, bl2), 2);
                        world.notifyRegionChanged(blockPos, blockPos);
                        world.doEvent(null, bl2 ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return blockState.get(HALF) == DoorBlock.Half.UPPER ? Items.AIR : this.getItem();
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return blockPos.getY() >= 255
            ? false
            : world.getBlockState(blockPos.down()).isFullBlock() && super.canBePlaced(world, blockPos) && super.canBePlaced(world, blockPos.up());
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    public static int getCombinedMetadata(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        int i = blockState.getBlock().getMetadataFromState(blockState);
        boolean bl = isUpperHalf(i);
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        int j = blockState2.getBlock().getMetadataFromState(blockState2);
        int k = bl ? j : i;
        BlockState blockState3 = worldView.getBlockState(blockPos.up());
        int l = blockState3.getBlock().getMetadataFromState(blockState3);
        int m = bl ? i : l;
        boolean bl2 = (m & 1) != 0;
        boolean bl3 = (m & 2) != 0;
        return getLowerHalfMetadata(k) | (bl ? 8 : 0) | (bl2 ? 16 : 0) | (bl3 ? 32 : 0);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this.getItem());
    }

    private Item getItem() {
        if (this == Blocks.IRON_DOOR) {
            return Items.IRON_DOOR;
        } else if (this == Blocks.SPRUCE_DOOR) {
            return Items.SPRUCE_DOOR;
        } else if (this == Blocks.BIRCH_DOOR) {
            return Items.BIRCH_DOOR;
        } else if (this == Blocks.JUNGLE_DOOR) {
            return Items.JUNGLE_DOOR;
        } else if (this == Blocks.ACACIA_DOOR) {
            return Items.ACACIA_DOOR;
        } else {
            return this == Blocks.DARK_OAK_DOOR ? Items.DARK_OAK_DOOR : Items.WOODEN_DOOR;
        }
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        BlockPos blockPos2 = blockPos.down();
        BlockPos blockPos3 = blockPos.up();
        if (playerEntity.abilities.creativeMode && blockState.get(HALF) == DoorBlock.Half.UPPER && world.getBlockState(blockPos2).getBlock() == this) {
            world.removeBlock(blockPos2);
        }

        if (blockState.get(HALF) == DoorBlock.Half.LOWER && world.getBlockState(blockPos3).getBlock() == this) {
            if (playerEntity.abilities.creativeMode) {
                world.removeBlock(blockPos);
            }

            world.removeBlock(blockPos3);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (blockState.get(HALF) == DoorBlock.Half.LOWER) {
            BlockState blockState2 = worldView.getBlockState(blockPos.up());
            if (blockState2.getBlock() == this) {
                blockState = blockState.set(HINGE, blockState2.get(HINGE)).set(POWERED, blockState2.get(POWERED));
            }
        } else {
            BlockState blockState3 = worldView.getBlockState(blockPos.down());
            if (blockState3.getBlock() == this) {
                blockState = blockState.set(FACING, blockState3.get(FACING)).set(OPEN, blockState3.get(OPEN));
            }
        }

        return blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.get(HALF) != DoorBlock.Half.LOWER ? blockState : blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockMirror == BlockMirror.NONE ? blockState : blockState.rotate(blockMirror.rotation(blockState.get(FACING))).next(HINGE);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return (i & 8) > 0
            ? this.defaultState()
                .set(HALF, DoorBlock.Half.UPPER)
                .set(HINGE, (i & 1) > 0 ? DoorBlock.Hinge.RIGHT : DoorBlock.Hinge.LEFT)
                .set(POWERED, (i & 2) > 0)
            : this.defaultState().set(HALF, DoorBlock.Half.LOWER).set(FACING, Direction.byIdHorizontal(i & 3).counterClockwiseY()).set(OPEN, (i & 4) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(HALF) == DoorBlock.Half.UPPER) {
            i |= 8;
            if (blockState.get(HINGE) == DoorBlock.Hinge.RIGHT) {
                i |= 1;
            }

            if (blockState.get(POWERED)) {
                i |= 2;
            }
        } else {
            i |= blockState.get(FACING).clockwiseY().getIdHorizontal();
            if (blockState.get(OPEN)) {
                i |= 4;
            }
        }

        return i;
    }

    protected static int getLowerHalfMetadata(int i) {
        return i & 7;
    }

    public static boolean isOpen(WorldView worldView, BlockPos blockPos) {
        return isOpen(getCombinedMetadata(worldView, blockPos));
    }

    public static Direction getFacing(WorldView worldView, BlockPos blockPos) {
        return getFacing(getCombinedMetadata(worldView, blockPos));
    }

    public static Direction getFacing(int i) {
        return Direction.byIdHorizontal(i & 3).counterClockwiseY();
    }

    protected static boolean isOpen(int i) {
        return (i & 4) != 0;
    }

    protected static boolean isUpperHalf(int i) {
        return (i & 8) != 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, OPEN, HINGE, POWERED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public enum Half implements StringSerializable {
        UPPER,
        LOWER;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == UPPER ? "upper" : "lower";
        }
    }

    public enum Hinge implements StringSerializable {
        LEFT,
        RIGHT;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == LEFT ? "left" : "right";
        }
    }
}

