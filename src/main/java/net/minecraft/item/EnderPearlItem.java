package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class EnderPearlItem extends Item {
    public EnderPearlItem(Item.Properties properties) {
        super(properties);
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
            SoundEvents.ENTITY_ENDERPEARL_THROW,
            SoundCategory.ANIMALS,
            0.5F,
            0.4F / (random.nextFloat() * 0.4F + 0.8F)
        );
        playerEntity.getItemCooldownManager().set(this, 20);
        if (!world.isClient) {
            EnderPearlEntity enderPearlEntity = new EnderPearlEntity(world, playerEntity);
            enderPearlEntity.m_49164479(itemStack);
            enderPearlEntity.setVelocity(playerEntity, playerEntity.pitch, playerEntity.yaw, 0.0F, 1.5F, 1.0F);
            world.addEntity(enderPearlEntity);
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

