package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class SplashPotionItem extends PotionItem {
    public SplashPotionItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        ItemStack itemStack2 = playerEntity.abilities.creativeMode ? itemStack.copy() : itemStack.split(1);
        world.playSound(
            null,
            playerEntity.x,
            playerEntity.y,
            playerEntity.z,
            SoundEvents.ENTITY_SPLASH_POTION_THROW,
            SoundCategory.PLAYERS,
            0.5F,
            0.4F / (random.nextFloat() * 0.4F + 0.8F)
        );
        if (!world.isClient) {
            PotionEntity potionEntity = new PotionEntity(world, playerEntity);
            potionEntity.setItem(itemStack2);
            potionEntity.setVelocity(playerEntity, playerEntity.pitch, playerEntity.yaw, -20.0F, 0.5F, 1.0F);
            world.addEntity(potionEntity);
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

