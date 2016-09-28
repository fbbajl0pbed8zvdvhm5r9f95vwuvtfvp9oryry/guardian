package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    public static final BooleanProperty EXPLODE = BooleanProperty.of("explode");

    public TntBlock() {
        super(Material.TNT);
        this.setDefaultState(this.stateDefinition.any().set(EXPLODE, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        super.onAdded(world, blockPos, blockState);
        if (world.hasNeighborSignal(blockPos)) {
            this.onBroken(world, blockPos, blockState.set(EXPLODE, true));
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (world.hasNeighborSignal(blockPos)) {
            this.onBroken(world, blockPos, blockState.set(EXPLODE, true));
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
        if (!world.isClient) {
            PrimedTntEntity primedTntEntity = new PrimedTntEntity(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, explosion.getSource());
            primedTntEntity.setFuseTimer((short)(world.random.nextInt(primedTntEntity.getFuse() / 4) + primedTntEntity.getFuse() / 8));
            world.addEntity(primedTntEntity);
        }
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        this.ignite(world, blockPos, blockState, null);
    }

    public void ignite(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity) {
        if (!world.isClient) {
            if (blockState.get(EXPLODE)) {
                PrimedTntEntity primedTntEntity = new PrimedTntEntity(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, livingEntity);
                world.addEntity(primedTntEntity);
                world.playSound(null, primedTntEntity.x, primedTntEntity.y, primedTntEntity.z, SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.BLOCKS, 1.0F, 1.0F);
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
        Direction direction,
        float f,
        float g,
        float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && (itemStack.getItem() == Items.FLINT_AND_STEEL || itemStack.getItem() == Items.FIRE_CHARGE)) {
            this.ignite(world, blockPos, blockState.set(EXPLODE, true), playerEntity);
            world.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
            if (itemStack.getItem() == Items.FLINT_AND_STEEL) {
                itemStack.takeDamageAndBreak(1, playerEntity);
            } else if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            return true;
        } else {
            return super.use(world, blockPos, blockState, playerEntity, interactionHand, direction, f, g, h);
        }
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient && entity instanceof AbstractArrowEntity) {
            AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
            if (abstractArrowEntity.isOnFire()) {
                this.ignite(
                    world,
                    blockPos,
                    world.getBlockState(blockPos).set(EXPLODE, true),
                    abstractArrowEntity.shooter instanceof LivingEntity ? (LivingEntity)abstractArrowEntity.shooter : null
                );
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(EXPLODE, (i & 1) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(EXPLODE) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, EXPLODE);
    }
}

