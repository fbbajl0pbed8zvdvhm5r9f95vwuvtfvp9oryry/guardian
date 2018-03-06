package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FishBucketItem extends BucketItem {
    private final EntityType<?> type;

    public FishBucketItem(EntityType<?> entityType, Block block, Item.Properties properties) {
        super(block, properties);
        this.type = entityType;
    }

    @Override
    protected boolean afterPlacement(World world, ItemStack itemStack, BlockPos blockPos) {
        return !world.isClient && this.spawn(world, itemStack, blockPos) != null;
    }

    @Override
    protected ItemStack getItemAfterPlacement(ItemStack itemStack, PlayerEntity playerEntity) {
        return new ItemStack(Items.BUCKET);
    }

    @Override
    protected void playEmptySound(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos) {
        world.playSound(playerEntity, blockPos, SoundEvents.ITEM_BUCKET_EMPTY_FISH, SoundCategory.ANIMALS, 1.0F, 1.0F);
    }

    @Nullable
    private Entity spawn(World world, ItemStack itemStack, BlockPos blockPos) {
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

        return entity;
    }
}

