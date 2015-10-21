package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.locale.I18n;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class LingeringPotionItem extends PotionItem {
    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate("lingering_" + getPotion(itemStack).getName());
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected String m_59939637(StatusEffectInstance statusEffectInstance) {
        return StatusEffect.getDurationString(statusEffectInstance, 0.25F);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (!playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        world.playSound((Entity)playerEntity, SoundEvents.ENTITY_LINGERINGPOTION_THROW, 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
        if (!world.isClient) {
            PotionEntity potionEntity = new PotionEntity(world, playerEntity, itemStack, true);
            potionEntity.thrown(playerEntity.pitch, playerEntity.yaw, -20.0F, 0.5F, 1.0F);
            world.addEntity(potionEntity);
        }

        playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

