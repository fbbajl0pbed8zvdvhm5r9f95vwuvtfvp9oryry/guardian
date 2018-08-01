package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    public static final BooleanProperty UNSTABLE = net.minecraft.state.property.Properties.UNSTABLE;

    public TntBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.defaultState().set(UNSTABLE, false));
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (world.hasNeighborSignal(blockPos)) {
                this.ignite(world, blockPos);
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (world.hasNeighborSignal(blockPos)) {
            this.ignite(world, blockPos);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!blockState.get(UNSTABLE)) {
            super.dropItems(blockState, world, blockPos, f, i);
        }
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (!world.isClient() && !playerEntity.isCreative() && blockState.get(UNSTABLE)) {
            this.ignite(world, blockPos);
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
        if (!world.isClient) {
            PrimedTntEntity primedTntEntity = new PrimedTntEntity(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, explosion.getSource());
            primedTntEntity.setFuseTimer((short)(world.random.nextInt(primedTntEntity.getFuse() / 4) + primedTntEntity.getFuse() / 8));
            world.addEntity(primedTntEntity);
        }
    }

    public void ignite(World world, BlockPos blockPos) {
        this.ignite(world, blockPos, null);
    }

    private void ignite(World world, BlockPos blockPos, @Nullable LivingEntity livingEntity) {
        if (!world.isClient) {
            PrimedTntEntity primedTntEntity = new PrimedTntEntity(world, blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F, livingEntity);
            world.addEntity(primedTntEntity);
            world.playSound(null, primedTntEntity.x, primedTntEntity.y, primedTntEntity.z, SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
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
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        Item item = itemStack.getItem();
        if (item != Items.FLINT_AND_STEEL && item != Items.FIRE_CHARGE) {
            return super.use(blockState, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
        }

        this.ignite(world, blockPos, playerEntity);
        world.setBlockState(blockPos, Blocks.AIR.defaultState(), 11);
        if (item == Items.FLINT_AND_STEEL) {
            itemStack.takeDamageAndBreak(1, playerEntity);
        } else {
            itemStack.decrease(1);
        }

        return true;
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (!world.isClient && entity instanceof AbstractArrowEntity) {
            AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
            Entity entity2 = abstractArrowEntity.getEntity();
            if (abstractArrowEntity.isOnFire()) {
                this.ignite(world, blockPos, entity2 instanceof LivingEntity ? (LivingEntity)entity2 : null);
                world.removeBlock(blockPos);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return false;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UNSTABLE);
    }
}

