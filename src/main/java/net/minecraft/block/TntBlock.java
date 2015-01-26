package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (world.hasNeighborSignal(blockPos)) {
            this.onBroken(world, blockPos, blockState.set(EXPLODE, true));
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
        if (!world.isClient) {
            PrimedTntEntity primedTntEntity = new PrimedTntEntity(
                world, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, explosion.getSource()
            );
            primedTntEntity.fuseTimer = world.random.nextInt(primedTntEntity.fuseTimer / 4) + primedTntEntity.fuseTimer / 8;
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
                PrimedTntEntity primedTntEntity = new PrimedTntEntity(
                    world, blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, livingEntity
                );
                world.addEntity(primedTntEntity);
                world.playSound(primedTntEntity, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean use(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity, Direction direction, float f, float g, float h) {
        if (playerEntity.getItemInHand() != null) {
            Item item = playerEntity.getItemInHand().getItem();
            if (item == Items.FLINT_AND_STEEL || item == Items.FIRE_CHARGE) {
                this.ignite(world, blockPos, blockState.set(EXPLODE, true), playerEntity);
                world.removeBlock(blockPos);
                if (item == Items.FLINT_AND_STEEL) {
                    playerEntity.getItemInHand().takeDamageAndBreak(1, playerEntity);
                } else if (!playerEntity.abilities.creativeMode) {
                    playerEntity.getItemInHand().size--;
                }

                return true;
            }
        }

        return super.use(world, blockPos, blockState, playerEntity, direction, f, g, h);
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient && entity instanceof ArrowEntity) {
            ArrowEntity arrowEntity = (ArrowEntity)entity;
            if (arrowEntity.isOnFire()) {
                this.ignite(
                    world,
                    blockPos,
                    world.getBlockState(blockPos).set(EXPLODE, true),
                    arrowEntity.shooter instanceof LivingEntity ? (LivingEntity)arrowEntity.shooter : null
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

