package net.minecraft.block;

import com.google.common.cache.LoadingCache;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PortalBlock extends TransparentBlock {
    public static final EnumProperty<Direction.Axis> AXIS = EnumProperty.of("axis", Direction.Axis.class, Direction.Axis.X, Direction.Axis.Z);
    protected static final Box SHAPE_X = new Box(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
    protected static final Box SHAPE_Z = new Box(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
    protected static final Box SHAPE_Y = new Box(0.375, 0.0, 0.375, 0.625, 1.0, 0.625);

    public PortalBlock() {
        super(Material.PORTAL, false);
        this.setDefaultState(this.stateDefinition.any().set(AXIS, Direction.Axis.X));
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction.Axis)blockState.get(AXIS)) {
            case X:
                return SHAPE_X;
            case Y:
            default:
                return SHAPE_Y;
            case Z:
                return SHAPE_Z;
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        super.tick(world, blockPos, blockState, random);
        if (world.dimension.isNatural() && world.getGameRules().getBoolean("doMobSpawning") && random.nextInt(2000) < world.getDifficulty().getId()) {
            int i = blockPos.getY();
            BlockPos blockPos2 = blockPos;

            while (!world.getBlockState(blockPos2).isFullBlock() && blockPos2.getY() > 0) {
                blockPos2 = blockPos2.down();
            }

            if (i > 0 && !world.getBlockState(blockPos2.up()).isSolid()) {
                Entity entity = SpawnEggItem.spawnEntity(
                    world, Entities.getId(ZombiePigmanEntity.class), blockPos2.getX() + 0.5, blockPos2.getY() + 1.1, blockPos2.getZ() + 0.5
                );
                if (entity != null) {
                    entity.portalCooldown = entity.getPortalCooldown();
                }
            }
        }
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    public static int getMetadata(Direction.Axis axis) {
        if (axis == Direction.Axis.X) {
            return 1;
        } else {
            return axis == Direction.Axis.Z ? 2 : 0;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    public boolean create(World world, BlockPos blockPos) {
        PortalBlock.PortalBuilder portalBuilder = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.X);
        if (portalBuilder.isValid() && portalBuilder.foundPortalBlocks == 0) {
            portalBuilder.build();
            return true;
        } else {
            PortalBlock.PortalBuilder portalBuilder2 = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.Z);
            if (portalBuilder2.isValid() && portalBuilder2.foundPortalBlocks == 0) {
                portalBuilder2.build();
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        Direction.Axis axis = blockState.get(AXIS);
        if (axis == Direction.Axis.X) {
            PortalBlock.PortalBuilder portalBuilder = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.X);
            if (!portalBuilder.isValid() || portalBuilder.foundPortalBlocks < portalBuilder.width * portalBuilder.height) {
                world.setBlockState(blockPos, Blocks.AIR.defaultState());
            }
        } else if (axis == Direction.Axis.Z) {
            PortalBlock.PortalBuilder portalBuilder2 = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.Z);
            if (!portalBuilder2.isValid() || portalBuilder2.foundPortalBlocks < portalBuilder2.width * portalBuilder2.height) {
                world.setBlockState(blockPos, Blocks.AIR.defaultState());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        blockPos = blockPos.offset(direction);
        Direction.Axis axis = null;
        if (blockState.getBlock() == this) {
            axis = blockState.get(AXIS);
            if (axis == null) {
                return false;
            }

            if (axis == Direction.Axis.Z && direction != Direction.EAST && direction != Direction.WEST) {
                return false;
            }

            if (axis == Direction.Axis.X && direction != Direction.SOUTH && direction != Direction.NORTH) {
                return false;
            }
        }

        boolean bl = worldView.getBlockState(blockPos.west()).getBlock() == this && worldView.getBlockState(blockPos.west(2)).getBlock() != this;
        boolean bl2 = worldView.getBlockState(blockPos.east()).getBlock() == this && worldView.getBlockState(blockPos.east(2)).getBlock() != this;
        boolean bl3 = worldView.getBlockState(blockPos.north()).getBlock() == this && worldView.getBlockState(blockPos.north(2)).getBlock() != this;
        boolean bl4 = worldView.getBlockState(blockPos.south()).getBlock() == this && worldView.getBlockState(blockPos.south(2)).getBlock() != this;
        boolean bl5 = bl || bl2 || axis == Direction.Axis.X;
        boolean bl6 = bl3 || bl4 || axis == Direction.Axis.Z;
        if (bl5 && direction == Direction.WEST) {
            return true;
        } else if (bl5 && direction == Direction.EAST) {
            return true;
        } else {
            return bl6 && direction == Direction.NORTH ? true : bl6 && direction == Direction.SOUTH;
        }
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!entity.isRiding() && !entity.hasPassengers() && entity.canUsePortals()) {
            entity.onPortalCollision(blockPos);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(100) == 0) {
            world.playSound(
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5,
                SoundEvents.BLOCK_PORTAL_AMBIENT,
                SoundCategory.BLOCKS,
                0.5F,
                random.nextFloat() * 0.4F + 0.8F,
                false
            );
        }

        for (int i = 0; i < 4; i++) {
            double d = blockPos.getX() + random.nextFloat();
            double e = blockPos.getY() + random.nextFloat();
            double f = blockPos.getZ() + random.nextFloat();
            double g = (random.nextFloat() - 0.5) * 0.5;
            double h = (random.nextFloat() - 0.5) * 0.5;
            double j = (random.nextFloat() - 0.5) * 0.5;
            int k = random.nextInt(2) * 2 - 1;
            if (world.getBlockState(blockPos.west()).getBlock() != this && world.getBlockState(blockPos.east()).getBlock() != this) {
                d = blockPos.getX() + 0.5 + 0.25 * k;
                g = random.nextFloat() * 2.0F * k;
            } else {
                f = blockPos.getZ() + 0.5 + 0.25 * k;
                j = random.nextFloat() * 2.0F * k;
            }

            world.addParticle(ParticleTypes.PORTAL, d, e, f, g, h, j);
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AXIS, (i & 3) == 2 ? Direction.Axis.Z : Direction.Axis.X);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return getMetadata(blockState.get(AXIS));
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                switch ((Direction.Axis)blockState.get(AXIS)) {
                    case X:
                        return blockState.set(AXIS, Direction.Axis.Z);
                    case Z:
                        return blockState.set(AXIS, Direction.Axis.X);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }

    public BlockPattern.Match findPortalShape(World world, BlockPos blockPos) {
        Direction.Axis axis = Direction.Axis.Z;
        PortalBlock.PortalBuilder portalBuilder = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.X);
        LoadingCache<BlockPos, BlockPointer> loadingCache = BlockPattern.createBlockCache(world, true);
        if (!portalBuilder.isValid()) {
            axis = Direction.Axis.X;
            portalBuilder = new PortalBlock.PortalBuilder(world, blockPos, Direction.Axis.Z);
        }

        if (!portalBuilder.isValid()) {
            return new BlockPattern.Match(blockPos, Direction.NORTH, Direction.UP, loadingCache, 1, 1, 1);
        }

        int[] is = new int[Direction.AxisDirection.values().length];
        Direction direction = portalBuilder.right.counterClockwiseY();
        BlockPos blockPos2 = portalBuilder.bottomLeft.up(portalBuilder.getHeight() - 1);

        for (Direction.AxisDirection axisDirection : Direction.AxisDirection.values()) {
            BlockPattern.Match match = new BlockPattern.Match(
                direction.getAxisDirection() == axisDirection ? blockPos2 : blockPos2.offset(portalBuilder.right, portalBuilder.getWidth() - 1),
                Direction.of(axisDirection, axis),
                Direction.UP,
                loadingCache,
                portalBuilder.getWidth(),
                portalBuilder.getHeight(),
                1
            );

            for (int i = 0; i < portalBuilder.getWidth(); i++) {
                for (int j = 0; j < portalBuilder.getHeight(); j++) {
                    BlockPointer blockPointer = match.getBlock(i, j, 1);
                    if (blockPointer.getState() != null && blockPointer.getState().getMaterial() != Material.AIR) {
                        is[axisDirection.ordinal()]++;
                    }
                }
            }
        }

        Direction.AxisDirection axisDirection2 = Direction.AxisDirection.POSITIVE;

        for (Direction.AxisDirection axisDirection3 : Direction.AxisDirection.values()) {
            if (is[axisDirection3.ordinal()] < is[axisDirection2.ordinal()]) {
                axisDirection2 = axisDirection3;
            }
        }

        return new BlockPattern.Match(
            direction.getAxisDirection() == axisDirection2 ? blockPos2 : blockPos2.offset(portalBuilder.right, portalBuilder.getWidth() - 1),
            Direction.of(axisDirection2, axis),
            Direction.UP,
            loadingCache,
            portalBuilder.getWidth(),
            portalBuilder.getHeight(),
            1
        );
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public static class PortalBuilder {
        private final World world;
        private final Direction.Axis axis;
        private final Direction right;
        private final Direction left;
        private int foundPortalBlocks;
        private BlockPos bottomLeft;
        private int height;
        private int width;

        public PortalBuilder(World world, BlockPos blockPos, Direction.Axis axis) {
            this.world = world;
            this.axis = axis;
            if (axis == Direction.Axis.X) {
                this.left = Direction.EAST;
                this.right = Direction.WEST;
            } else {
                this.left = Direction.NORTH;
                this.right = Direction.SOUTH;
            }

            BlockPos blockPos2 = blockPos;

            while (
                blockPos.getY() > blockPos2.getY() - 21 && blockPos.getY() > 0 && this.canBeReplacedByPortal(world.getBlockState(blockPos.down()).getBlock())
            ) {
                blockPos = blockPos.down();
            }

            int i = this.findWidth(blockPos, this.left) - 1;
            if (i >= 0) {
                this.bottomLeft = blockPos.offset(this.left, i);
                this.width = this.findWidth(this.bottomLeft, this.right);
                if (this.width < 2 || this.width > 21) {
                    this.bottomLeft = null;
                    this.width = 0;
                }
            }

            if (this.bottomLeft != null) {
                this.height = this.findHeight();
            }
        }

        protected int findWidth(BlockPos blockPos, Direction direction) {
            int i;
            for (i = 0; i < 22; i++) {
                BlockPos blockPos2 = blockPos.offset(direction, i);
                if (!this.canBeReplacedByPortal(this.world.getBlockState(blockPos2).getBlock())
                    || this.world.getBlockState(blockPos2.down()).getBlock() != Blocks.OBSIDIAN) {
                    break;
                }
            }

            Block block = this.world.getBlockState(blockPos.offset(direction, i)).getBlock();
            return block == Blocks.OBSIDIAN ? i : 0;
        }

        public int getHeight() {
            return this.height;
        }

        public int getWidth() {
            return this.width;
        }

        protected int findHeight() {
            label56:
            for (this.height = 0; this.height < 21; this.height++) {
                for (int i = 0; i < this.width; i++) {
                    BlockPos blockPos = this.bottomLeft.offset(this.right, i).up(this.height);
                    Block block = this.world.getBlockState(blockPos).getBlock();
                    if (!this.canBeReplacedByPortal(block)) {
                        break label56;
                    }

                    if (block == Blocks.NETHER_PORTAL) {
                        this.foundPortalBlocks++;
                    }

                    if (i == 0) {
                        block = this.world.getBlockState(blockPos.offset(this.left)).getBlock();
                        if (block != Blocks.OBSIDIAN) {
                            break label56;
                        }
                    } else if (i == this.width - 1) {
                        block = this.world.getBlockState(blockPos.offset(this.right)).getBlock();
                        if (block != Blocks.OBSIDIAN) {
                            break label56;
                        }
                    }
                }
            }

            for (int j = 0; j < this.width; j++) {
                if (this.world.getBlockState(this.bottomLeft.offset(this.right, j).up(this.height)).getBlock() != Blocks.OBSIDIAN) {
                    this.height = 0;
                    break;
                }
            }

            if (this.height <= 21 && this.height >= 3) {
                return this.height;
            }

            this.bottomLeft = null;
            this.width = 0;
            this.height = 0;
            return 0;
        }

        protected boolean canBeReplacedByPortal(Block block) {
            return block.material == Material.AIR || block == Blocks.FIRE || block == Blocks.NETHER_PORTAL;
        }

        public boolean isValid() {
            return this.bottomLeft != null && this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
        }

        public void build() {
            for (int i = 0; i < this.width; i++) {
                BlockPos blockPos = this.bottomLeft.offset(this.right, i);

                for (int j = 0; j < this.height; j++) {
                    this.world.setBlockState(blockPos.up(j), Blocks.NETHER_PORTAL.defaultState().set(PortalBlock.AXIS, this.axis), 2);
                }
            }
        }
    }
}

