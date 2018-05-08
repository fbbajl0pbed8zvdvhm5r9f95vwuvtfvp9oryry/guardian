package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class FishBucketItem extends BucketItem {
    private final EntityType<?> type;

    public FishBucketItem(EntityType<?> entityType, Fluid fluid, Item.Properties properties) {
        super(fluid, properties);
        this.type = entityType;
    }

    @Override
    public void afterPlacement(World world, ItemStack itemStack, BlockPos blockPos) {
        if (!world.isClient) {
            this.spawn(world, itemStack, blockPos);
        }
    }

    @Override
    protected void playEmptySound(@Nullable PlayerEntity playerEntity, WorldAccess worldAccess, BlockPos blockPos) {
        worldAccess.playSound(playerEntity, blockPos, SoundEvents.ITEM_BUCKET_EMPTY_FISH, SoundCategory.ANIMALS, 1.0F, 1.0F);
    }

    private void spawn(World world, ItemStack itemStack, BlockPos blockPos) {
        Entity entity = null;
        if (this.type == EntityType.PUFFERFISH) {
            entity = ((SpawnEggItem)Items.PUFFERFISH_SPAWN_EGG).spawnEntity(world, itemStack, null, blockPos, true, false);
        } else if (this.type == EntityType.SALMON) {
            entity = ((SpawnEggItem)Items.SALMON_SPAWN_EGG).spawnEntity(world, itemStack, null, blockPos, true, false);
        } else if (this.type == EntityType.COD) {
            entity = ((SpawnEggItem)Items.COD_SPAWN_EGG).spawnEntity(world, itemStack, null, blockPos, true, false);
        } else if (this.type == EntityType.TROPICAL_FISH) {
            entity = ((SpawnEggItem)Items.TROPICAL_FISH_SPAWN_EGG).spawnEntity(world, itemStack, null, blockPos, true, false);
        }

        if (entity != null) {
            ((FishEntity)entity).setFromBucket(true);
        }
    }
}

