package net.minecraft.block;

import java.util.Optional;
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
import net.minecraft.block.state.property.BedPart;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.explosion.Explosion;

public class BedBlock extends HorizontalFacingBlock implements BlockEntityProvider {
    public static final EnumProperty<BedPart> PART = net.minecraft.state.property.Properties.BED_PART;
    public static final BooleanProperty OCCUPIED = net.minecraft.state.property.Properties.OCCUPIED;
    protected static final VoxelShape f_15727873 = Block.block(0.0, 3.0, 0.0, 16.0, 9.0, 16.0);
    protected static final VoxelShape f_98563681 = Block.block(0.0, 0.0, 0.0, 3.0, 3.0, 3.0);
    protected static final VoxelShape f_52202834 = Block.block(0.0, 0.0, 13.0, 3.0, 3.0, 16.0);
    protected static final VoxelShape f_82211270 = Block.block(13.0, 0.0, 0.0, 16.0, 3.0, 3.0);
    protected static final VoxelShape f_13941959 = Block.block(13.0, 0.0, 13.0, 16.0, 3.0, 16.0);
    protected static final VoxelShape f_07630343 = VoxelShapes.m_19519917(f_15727873, f_98563681, f_82211270);
    protected static final VoxelShape f_43105172 = VoxelShapes.m_19519917(f_15727873, f_52202834, f_13941959);
    protected static final VoxelShape f_53168933 = VoxelShapes.m_19519917(f_15727873, f_98563681, f_52202834);
    protected static final VoxelShape f_49284540 = VoxelShapes.m_19519917(f_15727873, f_82211270, f_13941959);
    private final DyeColor color;

    public BedBlock(DyeColor dyeColor, Block.Properties properties) {
        super(properties);
        this.color = dyeColor;
        this.setDefaultState(this.stateDefinition.any().set(PART, BedPart.FOOT).set(OCCUPIED, false));
    }

    @Override
    public MapColor getMapColor(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(PART) == BedPart.FOOT ? this.color.getMapColor() : MapColor.WEB;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static Direction m_86268873(BlockView blockView, BlockPos blockPos) {
        BlockState blockState = blockView.getBlockState(blockPos);
        return blockState.getBlock() instanceof BedBlock ? blockState.get(FACING) : null;
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (world.isClient) {
            return true;
        }

        if (blockState.get(PART) != BedPart.HEAD) {
            blockPos = blockPos.offset(blockState.get(FACING));
            blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() != this) {
                return true;
            }
        }

        if (!world.dimension.hasSpawnPoint() || world.getBiome(blockPos) == Biomes.HELL) {
            world.removeBlock(blockPos, false);
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            if (world.getBlockState(blockPos2).getBlock() == this) {
                world.removeBlock(blockPos2, false);
            }

            world.explode(
                null, DamageSource.m_11973270(), blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 5.0F, true, Explosion.C_95624445.DESTROY
            );
            return true;
        } else if (blockState.get(OCCUPIED)) {
            playerEntity.addMessage(new TranslatableText("block.minecraft.bed.occupied"), true);
            return true;
        } else {
            playerEntity.trySleep(blockPos).ifLeft(sleepAllowedStatus -> {
                if (sleepAllowedStatus != null) {
                    playerEntity.addMessage(sleepAllowedStatus.m_10075735(), true);
                }
            });
            return true;
        }
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        super.onFallenOn(world, blockPos, entity, f * 0.5F);
    }

    @Override
    public void beforeCollision(BlockView blockView, Entity entity) {
        if (entity.isSneaking()) {
            super.beforeCollision(blockView, entity);
        } else {
            Vec3d vec3d = entity.m_94091929();
            if (vec3d.y < 0.0) {
                double d = entity instanceof LivingEntity ? 1.0 : 0.8;
                entity.m_32166403(vec3d.x, -vec3d.y * 0.66F * d, vec3d.z);
            }
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == getConnectedDirection(blockState.get(PART), blockState.get(FACING))) {
            return blockState2.getBlock() == this && blockState2.get(PART) != blockState.get(PART)
                ? blockState.set(OCCUPIED, blockState2.get(OCCUPIED))
                : Blocks.AIR.defaultState();
        } else {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }
    }

    private static Direction getConnectedDirection(BedPart bedPart, Direction direction) {
        return bedPart == BedPart.FOOT ? direction : direction.getOpposite();
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, Blocks.AIR.defaultState(), blockEntity, itemStack);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        BedPart bedPart = blockState.get(PART);
        BlockPos blockPos2 = blockPos.offset(getConnectedDirection(bedPart, blockState.get(FACING)));
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(PART) != bedPart) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 35);
            world.m_92696259(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            if (!world.isClient && !playerEntity.isCreative()) {
                ItemStack itemStack = playerEntity.getItemInMainHand();
                dropItems(blockState, world, blockPos, null, playerEntity, itemStack);
                dropItems(blockState2, world, blockPos2, null, playerEntity, itemStack);
            }

            playerEntity.incrementStat(Stats.MINED.get(this));
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getFacing();
        BlockPos blockPos = blockPlaceContext.getPos();
        BlockPos blockPos2 = blockPos.offset(direction);
        return blockPlaceContext.getWorld().getBlockState(blockPos2).canBeReplaced(blockPlaceContext) ? this.defaultState().set(FACING, direction) : null;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        Direction direction = blockState.get(FACING);
        Direction direction2 = blockState.get(PART) == BedPart.HEAD ? direction : direction.getOpposite();
        switch (direction2) {
            case NORTH:
                return f_07630343;
            case SOUTH:
                return f_43105172;
            case WEST:
                return f_53168933;
            default:
                return f_49284540;
        }
    }

    public static Optional<Vec3d> getSpawnPoint(EntityType<?> entityType, WorldView worldView, BlockPos blockPos, int i) {
        Direction direction = worldView.getBlockState(blockPos).get(FACING);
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
                    Optional<Vec3d> optional = isValidSpawnPos(entityType, worldView, blockPos2);
                    if (optional.isPresent()) {
                        if (i <= 0) {
                            return optional;
                        }

                        i--;
                    }
                }
            }
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return true;
    }

    protected static Optional<Vec3d> isValidSpawnPos(EntityType<?> entityType, WorldView worldView, BlockPos blockPos) {
        VoxelShape voxelShape = worldView.getBlockState(blockPos).getCollisionShape(worldView, blockPos);
        if (voxelShape.max(Direction.Axis.Y) > 0.4375) {
            return Optional.empty();
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        while (mutable.getY() >= 0 && blockPos.getY() - mutable.getY() <= 2 && worldView.getBlockState(mutable).getCollisionShape(worldView, mutable).isEmpty()) {
            mutable.move(Direction.DOWN);
        }

        VoxelShape voxelShape2 = worldView.getBlockState(mutable).getCollisionShape(worldView, mutable);
        if (voxelShape2.isEmpty()) {
            return Optional.empty();
        }

        double d = mutable.getY() + voxelShape2.max(Direction.Axis.Y) + 2.0E-7;
        if (blockPos.getY() - d > 2.0) {
            return Optional.empty();
        }

        float f = entityType.m_20079164() / 2.0F;
        Vec3d vec3d = new Vec3d(mutable.getX() + 0.5, d, mutable.getZ() + 0.5);
        return worldView.m_66858147(new Box(vec3d.x - f, vec3d.y, vec3d.z - f, vec3d.x + f, vec3d.y + entityType.m_39357292(), vec3d.z + f))
            ? Optional.of(vec3d)
            : Optional.empty();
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
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new BedBlockEntity(this.color);
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
        super.onPlaced(world, blockPos, blockState, livingEntity, itemStack);
        if (!world.isClient) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING));
            world.setBlockState(blockPos2, blockState.set(PART, BedPart.HEAD), 3);
            world.onBlockChanged(blockPos, Blocks.AIR);
            blockState.updateNeighborShapes(world, blockPos, 3);
        }
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        return this.color;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getSeed(BlockState blockState, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.offset(blockState.get(FACING), blockState.get(PART) == BedPart.HEAD ? 0 : 1);
        return MathHelper.hashCode(blockPos2.getX(), blockPos.getY(), blockPos2.getZ());
    }
}

