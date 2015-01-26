package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction.Plane.HORIZONTAL);
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<TrapdoorBlock.Half> HALF = EnumProperty.of("half", TrapdoorBlock.Half.class);

    protected TrapdoorBlock(Material material) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(OPEN, false).set(HALF, TrapdoorBlock.Half.BOTTOM));
        float f = 0.5F;
        float g = 1.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return !worldView.getBlockState(blockPos).get(OPEN);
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
        this.updateShape(worldView.getBlockState(blockPos));
    }

    @Override
    public void resetShape() {
        float f = 0.1875F;
        this.setShape(0.0F, 0.40625F, 0.0F, 1.0F, 0.59375F, 1.0F);
    }

    public void updateShape(BlockState blockState) {
        if (blockState.getBlock() == this) {
            boolean bl = blockState.get(HALF) == TrapdoorBlock.Half.TOP;
            Boolean boolean_ = blockState.get(OPEN);
            Direction direction = blockState.get(FACING);
            float f = 0.1875F;
            if (bl) {
                this.setShape(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
            } else {
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
            }

            if (boolean_) {
                if (direction == Direction.NORTH) {
                    this.setShape(0.0F, 0.0F, 0.8125F, 1.0F, 1.0F, 1.0F);
                }

                if (direction == Direction.SOUTH) {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F);
                }

                if (direction == Direction.WEST) {
                    this.setShape(0.8125F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }

                if (direction == Direction.EAST) {
                    this.setShape(0.0F, 0.0F, 0.0F, 0.1875F, 1.0F, 1.0F);
                }
            }
        }
    }

    @Override
    public boolean use(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity, Direction direction, float f, float g, float h) {
        if (this.material == Material.IRON) {
            return true;
        }

        blockState = blockState.next(OPEN);
        world.setBlockState(blockPos, blockState, 2);
        world.doEvent(playerEntity, blockState.get(OPEN) ? 1003 : 1006, blockPos, 0);
        return true;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (!world.isClient) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            if (!canBePlacedOn(world.getBlockState(blockPos2).getBlock())) {
                world.removeBlock(blockPos);
                this.dropItems(world, blockPos, blockState, 0);
            } else {
                boolean bl = world.hasNeighborSignal(blockPos);
                if (bl || block.isSignalSource()) {
                    boolean bl2 = blockState.get(OPEN);
                    if (bl2 != bl) {
                        world.setBlockState(blockPos, blockState.set(OPEN, bl), 2);
                        world.doEvent(null, bl ? 1003 : 1006, blockPos, 0);
                    }
                }
            }
        }
    }

    @Override
    public HitResult rayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        this.updateShape(world, blockPos);
        return super.rayTrace(world, blockPos, vec3d, vec3d2);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState();
        if (direction.getAxis().isHorizontal()) {
            blockState = blockState.set(FACING, direction).set(OPEN, false);
            blockState = blockState.set(HALF, g > 0.5F ? TrapdoorBlock.Half.TOP : TrapdoorBlock.Half.BOTTOM);
        }

        return blockState;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return !direction.getAxis().isVertical() && canBePlacedOn(world.getBlockState(blockPos.offset(direction.getOpposite())).getBlock());
    }

    protected static Direction getFacing(int i) {
        switch (i & 3) {
            case 0:
                return Direction.NORTH;
            case 1:
                return Direction.SOUTH;
            case 2:
                return Direction.WEST;
            case 3:
            default:
                return Direction.EAST;
        }
    }

    protected static int getMetadataClosed(Direction direction) {
        switch (direction) {
            case NORTH:
                return 0;
            case SOUTH:
                return 1;
            case WEST:
                return 2;
            case EAST:
            default:
                return 3;
        }
    }

    private static boolean canBePlacedOn(Block block) {
        return block.material.isSolidBlocking() && block.isCube() || block == Blocks.GLOWSTONE || block instanceof SlabBlock || block instanceof StairsBlock;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState()
            .set(FACING, getFacing(i))
            .set(OPEN, (i & 4) != 0)
            .set(HALF, (i & 8) == 0 ? TrapdoorBlock.Half.BOTTOM : TrapdoorBlock.Half.TOP);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= getMetadataClosed(blockState.get(FACING));
        if (blockState.get(OPEN)) {
            i |= 4;
        }

        if (blockState.get(HALF) == TrapdoorBlock.Half.TOP) {
            i |= 8;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, HALF);
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

