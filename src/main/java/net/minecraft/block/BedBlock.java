package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.explosion.Explosion;

public class BedBlock extends HorizontalFacingBlock implements BlockEntityProvider {
    public static final EnumProperty<BedBlock.Part> PART = EnumProperty.of("part", BedBlock.Part.class);
    public static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.5625, 1.0);
    private final DyeColor color;

    public BedBlock(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.color = dyeColor;
        this.setDefaultState(this.stateDefinition.any().set(PART, BedBlock.Part.FOOT).set(OCCUPIED, false));
        this.hasBlockEntity = true;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return blockState.get(PART) == BedBlock.Part.FOOT ? this.color.getMapColor() : MapColor.WEB;
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        if (blockState.get(PART) != BedBlock.Part.HEAD) {
            blockPos = blockPos.offset(blockState.get(FACING));
            blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() != this) {
                return true;
            }
        }

        if (world.dimension.hasSpawnPoint() && world.getBiome(blockPos) != Biomes.HELL) {
            if (blockState.get(OCCUPIED)) {
                PlayerEntity playerEntity2 = this.getOccupant(world, blockPos);
                if (playerEntity2 != null) {
                    playerEntity.addMessage(new TranslatableText("block.minecraft.bed.occupied"), true);
                    return true;
                }

                blockState = blockState.set(OCCUPIED, false);
                world.setBlockState(blockPos, blockState, 4);
            }

            PlayerEntity.SleepAllowedStatus sleepAllowedStatus = playerEntity.trySleep(blockPos);
            if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.OK) {
                blockState = blockState.set(OCCUPIED, true);
                world.setBlockState(blockPos, blockState, 4);
                return true;
            }

            if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                playerEntity.addMessage(new TranslatableText("block.minecraft.bed.no_sleep"), true);
            } else if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.NOT_SAFE) {
                playerEntity.addMessage(new TranslatableText("block.minecraft.bed.not_safe"), true);
            } else if (sleepAllowedStatus == PlayerEntity.SleepAllowedStatus.TOO_FAR_AWAY) {
                playerEntity.addMessage(new TranslatableText("block.minecraft.bed.too_far_away"), true);
            }

            return true;
        } else {
            world.refreshFluidState(blockPos);
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            if (world.getBlockState(blockPos2).getBlock() == this) {
                world.refreshFluidState(blockPos2);
            }

            Explosion explosion = new Explosion(world, null, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 5.0F, true, true);
            explosion.setDamageSource(DamageSource.m_11973270());
            explosion.damageEntities();
            explosion.damageBlocks(true);
            return true;
        }
    }

    @Nullable
    private PlayerEntity getOccupant(World world, BlockPos blockPos) {
        for (PlayerEntity playerEntity : world.players) {
            if (playerEntity.isSleeping() && playerEntity.sleepingPos.equals(blockPos)) {
                return playerEntity;
            }
        }

        return null;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        super.onFallenOn(world, blockPos, entity, f * 0.5F);
    }

    @Override
    public void beforeCollision(World world, Entity entity) {
        if (entity.isSneaking()) {
            super.beforeCollision(world, entity);
        } else if (entity.velocityY < 0.0) {
            entity.velocityY = -entity.velocityY * 0.66F;
            if (!(entity instanceof LivingEntity)) {
                entity.velocityY *= 0.8;
            }
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos.down()).isFullBlock() && super.canBePlaced(blockState, worldView, blockPos);
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)) {
            return Blocks.AIR.defaultState();
        } else if (direction == getConnectedDirection(blockState.get(PART), blockState.get(FACING))) {
            return blockState2.getBlock() == this && blockState2.get(PART) != blockState.get(PART)
                ? blockState.set(OCCUPIED, blockState2.get(OCCUPIED))
                : Blocks.AIR.defaultState();
        } else {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }
    }

    private static Direction getConnectedDirection(BedBlock.Part part, Direction direction) {
        return part == BedBlock.Part.FOOT ? direction : direction.getOpposite();
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, Blocks.AIR.defaultState(), blockEntity, itemStack);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        BedBlock.Part part = blockState.get(PART);
        BlockPos blockPos2 = blockPos.offset(getConnectedDirection(part, blockState.get(FACING)));
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(PART) != part) {
            if (part == BedBlock.Part.HEAD) {
                this.beforeMinedByPlayer(world, blockPos2, blockState2, playerEntity);
                return;
            }

            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 3);
            world.doEvent(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            if (!world.isClient && !playerEntity.isCreative()) {
                blockState2.dropItems(world, blockPos2, 0);
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getFacing();
        BlockPos blockPos = blockPlaceContext.getPos();
        BlockPos blockPos2 = blockPos.offset(direction);
        return blockPlaceContext.getWorld().getBlockState(blockPos2).canBeReplaced(blockPlaceContext)
                && this.defaultState().canSurvive(blockPlaceContext.getWorld(), blockPos2)
            ? this.defaultState().set(FACING, direction)
            : null;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return blockState.get(PART) == BedBlock.Part.FOOT ? Items.AIR : super.getDropItem(blockState, world, blockPos, i);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    @Nullable
    public static BlockPos getSpawnPoint(World world, BlockPos blockPos, int i) {
        Direction direction = world.getBlockState(blockPos).get(FACING);
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();

        for (int m = 0; m <= 1; m++) {
            int n = j - direction.getOffsetX() * m - 1;
            int o = l - direction.getOffsetZ() * m - 1;
            int p = n + 2;
            int q = o + 2;

            for (int r = n; r <= p; r++) {
                for (int s = o; s <= q; s++) {
                    BlockPos blockPos2 = new BlockPos(r, k, s);
                    if (isValidSpawnPos(world, blockPos2)) {
                        if (i <= 0) {
                            return blockPos2;
                        }

                        i--;
                    }
                }
            }
        }

        return null;
    }

    protected static boolean isValidSpawnPos(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).isFullBlock()
            && !world.getBlockState(blockPos).getMaterial().isSolid()
            && !world.getBlockState(blockPos.up()).getMaterial().isSolid();
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, PART, OCCUPIED);
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new BedBlockEntity(this.color);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        if (!world.isClient) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING));
            world.setBlockState(blockPos2, blockState.set(PART, BedBlock.Part.HEAD), 3);
            world.onBlockChanged(blockPos, Blocks.AIR);
            blockState.updateNeighborShapes(world, blockPos, 3);
        }
    }

    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        return this.color;
    }

    public enum Part implements StringSerializable {
        HEAD("head"),
        FOOT("foot");

        private final String key;

        Part(String string) {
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

