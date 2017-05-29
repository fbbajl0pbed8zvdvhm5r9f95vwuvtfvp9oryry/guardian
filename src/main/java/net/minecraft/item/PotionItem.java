package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class PotionItem extends Item {
    public PotionItem() {
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack defaultItem() {
        return PotionUtils.setPotion(super.defaultItem(), Potions.WATER);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        PlayerEntity playerEntity = livingEntity instanceof PlayerEntity ? (PlayerEntity)livingEntity : null;
        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            itemStack.decrease(1);
        }

        if (playerEntity instanceof ServerPlayerEntity) {
            CriterionTriggers.CONSUME_ITEM.run((ServerPlayerEntity)playerEntity, itemStack);
        }

        if (!world.isClient) {
            for (StatusEffectInstance statusEffectInstance : PotionUtils.getPotionEffects(itemStack)) {
                if (statusEffectInstance.getEffect().isInstant()) {
                    statusEffectInstance.getEffect().affectHealth(playerEntity, playerEntity, livingEntity, statusEffectInstance.getAmplifier(), 1.0);
                } else {
                    livingEntity.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
                }
            }
        }

        if (playerEntity != null) {
            playerEntity.incrementStat(Stats.itemUsed(this));
        }

        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            if (itemStack.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }

            if (playerEntity != null) {
                playerEntity.inventory.addItem(new ItemStack(Items.GLASS_BOTTLE));
            }
        }

        return itemStack;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, playerEntity.getItemInHand(interactionHand));
    }

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(PotionUtils.getPotion(itemStack).getName("potion.effect."));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        PotionUtils.buildTooltip(itemStack, list, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return super.hasEnchantmentGlint(itemStack) || !PotionUtils.getPotionEffects(itemStack).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (Potion potion : Potion.REGISTRY) {
                if (potion != Potions.EMPTY) {
                    defaultedList.add(PotionUtils.setPotion(new ItemStack(this), potion));
                }
            }
        }
    }
}

