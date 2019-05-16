package net.minecraft.block;

import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.crafting.recipe.CampfireRecipe;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.unmapped.C_95330409;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class CampfireBlock extends BlockWithBlockEntity implements C_95330409 {
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 7.0, 16.0);
    public static final BooleanProperty LIT = net.minecraft.state.property.Properties.LIT;
    public static final BooleanProperty FIRE_SIGNAL = net.minecraft.state.property.Properties.FIRE_SIGNAL_CAMPFIRE;
    public static final BooleanProperty WATERLOGGED = net.minecraft.state.property.Properties.WATERLOGGED;
    public static final DirectionProperty FACING = net.minecraft.state.property.Properties.HORIZONTAL_FACING;

    public CampfireBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LIT, true).set(FIRE_SIGNAL, false).set(WATERLOGGED, false).set(FACING, Direction.NORTH));
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (blockState.get(LIT)) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CampfireBlockEntity) {
                CampfireBlockEntity campfireBlockEntity = (CampfireBlockEntity)blockEntity;
                ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
                Optional<CampfireRecipe> optional = campfireBlockEntity.m_35423947(itemStack);
                if (optional.isPresent()) {
                    if (!world.isClient
                        && campfireBlockEntity.m_53269266(playerEntity.abilities.creativeMode ? itemStack.copy() : itemStack, optional.get().getTime())) {
                        playerEntity.incrementStat(Stats.INTERACT_WITH_CAMPFIRE);
                    }

                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!entity.isImmuneToFire() && blockState.get(LIT) && entity instanceof LivingEntity && !EnchantmentHelper.getFrostWalkerLevel((LivingEntity)entity)) {
            entity.takeDamage(DamageSource.FIRE, 1.0F);
        }

        super.onEntityCollision(blockState, world, blockPos, entity);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof CampfireBlockEntity) {
                InventoryUtils.m_04932775(world, blockPos, ((CampfireBlockEntity)blockEntity).m_51422921());
            }

            super.onRemoved(blockState, world, blockPos, blockState2, bl);
        }
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        WorldAccess worldAccess = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        boolean bl = worldAccess.getFluidState(blockPos).getFluid() == Fluids.WATER;
        return this.defaultState()
            .set(WATERLOGGED, bl)
            .set(FIRE_SIGNAL, this.isBelowBlockHayBale(worldAccess.getBlockState(blockPos.down())))
            .set(LIT, !bl)
            .set(FACING, blockPlaceContext.getFacing());
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickRate(worldAccess));
        }

        return direction == Direction.DOWN
            ? blockState.set(FIRE_SIGNAL, this.isBelowBlockHayBale(blockState2))
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    private boolean isBelowBlockHayBale(BlockState blockState) {
        return blockState.getBlock() == Blocks.HAY;
    }

    @Override
    public int getLight(BlockState blockState) {
        return blockState.get(LIT) ? super.getLight(blockState) : 0;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LIT)) {
            if (random.nextInt(10) == 0) {
                world.playSound(
                    blockPos.getX() + 0.5F,
                    blockPos.getY() + 0.5F,
                    blockPos.getZ() + 0.5F,
                    SoundEvents.BLOCK_CAMPFIRE_CRACKLE,
                    SoundCategory.BLOCKS,
                    0.5F + random.nextFloat(),
                    random.nextFloat() * 0.7F + 0.6F,
                    false
                );
            }

            if (random.nextInt(5) == 0) {
                for (int i = 0; i < random.nextInt(1) + 1; i++) {
                    world.addParticle(
                        ParticleTypes.LAVA,
                        blockPos.getX() + 0.5F,
                        blockPos.getY() + 0.5F,
                        blockPos.getZ() + 0.5F,
                        random.nextFloat() / 2.0F,
                        5.0E-5,
                        random.nextFloat() / 2.0F
                    );
                }
            }
        }
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(net.minecraft.state.property.Properties.WATERLOGGED) && fluidState.getFluid() == Fluids.WATER) {
            boolean bl = blockState.get(LIT);
            if (bl) {
                if (worldAccess.isClient()) {
                    for (int i = 0; i < 20; i++) {
                        m_90225143(worldAccess.getWorld(), blockPos, blockState.get(FIRE_SIGNAL), true);
                    }
                } else {
                    worldAccess.playSound(null, blockPos, SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }

                BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                if (blockEntity instanceof CampfireBlockEntity) {
                    ((CampfireBlockEntity)blockEntity).m_30850290();
                }
            }

            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true).set(LIT, false), 3);
            worldAccess.getFluidTicks().scheduleTick(blockPos, fluidState.getFluid(), fluidState.getFluid().getTickRate(worldAccess));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void m_58009607(World world, BlockState blockState, BlockHitResult blockHitResult, Entity entity) {
        if (!world.isClient && entity instanceof AbstractArrowEntity) {
            AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
            if (abstractArrowEntity.isOnFire() && !blockState.get(LIT) && !blockState.get(WATERLOGGED)) {
                BlockPos blockPos = blockHitResult.getPos();
                world.setBlockState(blockPos, blockState.set(net.minecraft.state.property.Properties.LIT, true), 11);
            }
        }
    }

    public static void m_90225143(World world, BlockPos blockPos, boolean bl, boolean bl2) {
        Random random = world.getRandom();
        SimpleParticleType simpleParticleType = bl ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE;
        world.m_13125295(
            simpleParticleType,
            true,
            blockPos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
            blockPos.getY() + random.nextDouble() + random.nextDouble(),
            blockPos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
            0.0,
            0.07,
            0.0
        );
        if (bl2) {
            world.addParticle(
                ParticleTypes.SMOKE,
                blockPos.getX() + 0.25 + random.nextDouble() / 2.0 * (random.nextBoolean() ? 1 : -1),
                blockPos.getY() + 0.4,
                blockPos.getZ() + 0.25 + random.nextDouble() / 2.0 * (random.nextBoolean() ? 1 : -1),
                0.0,
                0.005,
                0.0
            );
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.WATER.asSource(false) : super.getFluidState(blockState);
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
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FIRE_SIGNAL, WATERLOGGED, FACING);
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new CampfireBlockEntity();
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

