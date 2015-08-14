package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<DoorBlock.Hinge> HINGE = EnumProperty.of("hinge", DoorBlock.Hinge.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty<DoorBlock.Half> HALF = EnumProperty.of("half", DoorBlock.Half.class);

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
    public String getName() {
        return I18n.translate((this.getTranslationKey() + ".name").replaceAll("tile", "item"));
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return isOpen(getCombinedMetadata(worldView, blockPos));
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World world, BlockPos blockPos) {
        this.updateShape(world, blockPos);
        return super.getOutlineShape(world, blockPos);
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        this.updateShape(world, blockPos);
        return super.getCollisionShape(world, blockPos, blockState);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        this.updateShape(getCombinedMetadata(worldView, blockPos));
    }

    private void updateShape(int i) {
        float f = 0.1875F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        Direction direction = getFacing(i);
        boolean bl = isOpen(i);
        boolean bl2 = isRightHinge(i);
        if (bl) {
            if (direction == Direction.EAST) {
                if (!bl2) {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
                } else {
                    this.setShape(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
                }
            } else if (direction == Direction.SOUTH) {
                if (!bl2) {
                    this.setShape(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
                }
            } else if (direction == Direction.WEST) {
                if (!bl2) {
                    this.setShape(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
                }
            } else if (direction == Direction.NORTH) {
                if (!bl2) {
                    this.setShape(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
                } else {
                    this.setShape(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        } else if (direction == Direction.EAST) {
            this.setShape(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
        } else if (direction == Direction.SOUTH) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
        } else if (direction == Direction.WEST) {
            this.setShape(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else if (direction == Direction.NORTH) {
            this.setShape(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (this.material == Material.IRON) {
            return true;
        }

        BlockPos blockPos2 = blockState.get(HALF) == DoorBlock.Half.LOWER ? blockPos : blockPos.down();
        BlockState blockState2 = blockPos.equals(blockPos2) ? blockState : world.getBlockState(blockPos2);
        if (blockState2.getBlock() != this) {
            return false;
        }

        blockState = blockState2.next(OPEN);
        world.setBlockState(blockPos2, blockState, 2);
        world.notifyRegionChanged(blockPos2, blockPos);
        world.doEvent(playerEntity, blockState.get(OPEN) ? 1003 : 1006, blockPos, 0);
        return true;
    }

    public void updateOpenState(World world, BlockPos blockPos, boolean bl) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this) {
            BlockPos blockPos2 = blockState.get(HALF) == DoorBlock.Half.LOWER ? blockPos : blockPos.down();
            BlockState blockState2 = blockPos == blockPos2 ? blockState : world.getBlockState(blockPos2);
            if (blockState2.getBlock() == this && blockState2.get(OPEN) != bl) {
                world.setBlockState(blockPos2, blockState2.set(OPEN, bl), 2);
                world.notifyRegionChanged(blockPos2, blockPos);
                world.doEvent(null, bl ? 1003 : 1006, blockPos, 0);
            }
        }
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (blockState.get(HALF) == DoorBlock.Half.UPPER) {
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState2 = world.getBlockState(blockPos2);
            if (blockState2.getBlock() != this) {
                world.removeBlock(blockPos);
            } else if (block != this) {
                this.neighborChanged(world, blockPos2, blockState2, block);
            }
        } else {
            boolean bl = false;
            BlockPos blockPos3 = blockPos.up();
            BlockState blockState3 = world.getBlockState(blockPos3);
            if (blockState3.getBlock() != this) {
                world.removeBlock(blockPos);
                bl = true;
            }

            if (!World.hasSolidTop(world, blockPos.down())) {
                world.removeBlock(blockPos);
                bl = true;
                if (blockState3.getBlock() == this) {
                    world.removeBlock(blockPos3);
                }
            }

            if (bl) {
                if (!world.isClient) {
                    this.dropItems(world, blockPos, blockState, 0);
                }
            } else {
                boolean bl2 = world.hasNeighborSignal(blockPos) || world.hasNeighborSignal(blockPos3);
                if ((bl2 || block.isSignalSource()) && block != this && bl2 != blockState3.get(POWERED)) {
                    world.setBlockState(blockPos3, blockState3.set(POWERED, bl2), 2);
                    if (bl2 != blockState.get(OPEN)) {
                        world.setBlockState(blockPos, blockState.set(OPEN, bl2), 2);
                        world.notifyRegionChanged(blockPos, blockPos);
                        world.doEvent(null, bl2 ? 1003 : 1006, blockPos, 0);
                    }
                }
            }
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return blockState.get(HALF) == DoorBlock.Half.UPPER ? null : this.getItem();
    }

    @Override
    public HitResult rayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        this.updateShape(world, blockPos);
        return super.rayTrace(world, blockPos, vec3d, vec3d2);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return blockPos.getY() >= 255
            ? false
            : World.hasSolidTop(world, blockPos.down()) && super.canBePlaced(world, blockPos) && super.canBePlaced(world, blockPos.up());
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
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
        if (playerEntity.abilities.creativeMode && blockState.get(HALF) == DoorBlock.Half.UPPER && world.getBlockState(blockPos2).getBlock() == this) {
            world.removeBlock(blockPos2);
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
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() == this && blockState.get(HALF) == DoorBlock.Half.LOWER
            ? blockState.set(FACING, rotation.apply(blockState.get(FACING)))
            : blockState;
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() == this && blockState.get(HALF) == DoorBlock.Half.LOWER
            ? this.rotate(blockState, mirror.rotation(blockState.get(FACING)))
            : blockState;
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

    protected static boolean isRightHinge(int i) {
        return (i & 16) != 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, OPEN, HINGE, POWERED);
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

