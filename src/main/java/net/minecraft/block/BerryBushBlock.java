package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class BerryBushBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_3;
    private static final VoxelShape SMALL_SHAPE = Block.block(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);
    private static final VoxelShape LARGE_SHAPE = Block.block(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public BerryBushBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.SWEET_BERRIES);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        if (blockState.get(AGE) == 0) {
            return SMALL_SHAPE;
        } else {
            return blockState.get(AGE) < 3 ? LARGE_SHAPE : super.getShape(blockState, blockView, blockPos, c_76113457);
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.tick(blockState, world, blockPos, random);
        int i = blockState.get(AGE);
        if (i < 3 && random.nextInt(5) == 0 && world.getLight(blockPos.up(), 0) >= 9) {
            world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
        }
    }

    @Override
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
        if (entity instanceof LivingEntity && entity.getType() != EntityType.FOX) {
            entity.onCobwebCollision(blockState, new Vec3d(0.8F, 0.75, 0.8F));
            if (!world.isClient && blockState.get(AGE) > 0 && (entity.prevX != entity.x || entity.prevZ != entity.z)) {
                double d = Math.abs(entity.x - entity.prevX);
                double e = Math.abs(entity.z - entity.prevZ);
                if (d >= 0.003F || e >= 0.003F) {
                    entity.takeDamage(DamageSource.SWEET_BERRY_BUSH, 1.0F);
                }
            }
        }
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        int i = blockState.get(AGE);
        boolean bl = i == 3;
        if (!bl && playerEntity.getItemInHand(interactionHand).getItem() == Items.BONE_MEAL) {
            return false;
        } else if (i > 1) {
            int j = 1 + world.random.nextInt(2);
            dropItem(world, blockPos, new ItemStack(Items.SWEET_BERRIES, j + (bl ? 1 : 0)));
            world.playSound(null, blockPos, SoundEvents.ITEM_SWEET_BERRIES_PICK_FROM_BUSH, SoundCategory.BLOCKS, 1.0F, 0.8F + world.random.nextFloat() * 0.4F);
            world.setBlockState(blockPos, blockState.set(AGE, 1), 2);
            return true;
        } else {
            return super.use(blockState, world, blockPos, playerEntity, interactionHand, blockHitResult);
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return blockState.get(AGE) < 3;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        int i = Math.min(3, blockState.get(AGE) + 1);
        world.setBlockState(blockPos, blockState.set(AGE, i), 2);
    }
}

