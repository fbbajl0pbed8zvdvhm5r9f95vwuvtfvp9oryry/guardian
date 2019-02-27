package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class ExperienceBottleItem extends Item {
    public ExperienceBottleItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
        }

        world.playSound(
            null,
            playerEntity.x,
            playerEntity.y,
            playerEntity.z,
            SoundEvents.ENTITY_EXPERIENCE_BOTTLE_THROW,
            SoundCategory.ANIMALS,
            0.5F,
            0.4F / (random.nextFloat() * 0.4F + 0.8F)
        );
        if (!world.isClient) {
            ExperienceBottleEntity experienceBottleEntity = new ExperienceBottleEntity(world, playerEntity);
            experienceBottleEntity.m_49164479(itemStack);
            experienceBottleEntity.setVelocity(playerEntity, playerEntity.pitch, playerEntity.yaw, -20.0F, 0.7F, 1.0F);
            world.addEntity(experienceBottleEntity);
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

