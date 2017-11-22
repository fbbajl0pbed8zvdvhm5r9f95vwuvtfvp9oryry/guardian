package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class MagmaBlock extends Block {
    public MagmaBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setLight(0.2F);
        this.setTicksRandomly(true);
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.NETHER;
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        if (!entity.isImmuneToFire() && entity instanceof LivingEntity && !EnchantmentHelper.getFrostWalkerLevel((LivingEntity)entity)) {
            entity.takeDamage(DamageSource.HOT_FLOOR, 1.0F);
        }

        super.onSteppedOn(world, blockPos, entity);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return 15728880;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        BlockPos blockPos2 = blockPos.up();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == Blocks.WATER || blockState2.getBlock() == Blocks.FLOWING_WATER) {
            world.removeBlock(blockPos2);
            world.playSound(
                null,
                blockPos,
                SoundEvents.BLOCK_FIRE_EXTINGUISH,
                SoundCategory.BLOCKS,
                0.5F,
                2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
            );
            if (world instanceof ServerWorld) {
                ((ServerWorld)world)
                    .addParticle(ParticleTypes.LARGE_SMOKE, blockPos2.getX() + 0.5, blockPos2.getY() + 0.25, blockPos2.getZ() + 0.5, 8, 0.5, 0.25, 0.5, 0.0);
            }
        }
    }

    @Override
    public boolean canSpawn(BlockState blockState, Entity entity) {
        return entity.isImmuneToFire();
    }
}

