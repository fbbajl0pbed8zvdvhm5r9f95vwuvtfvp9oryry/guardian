package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class PotionItem extends Item {
    public PotionItem() {
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        PlayerEntity playerEntity = livingEntity instanceof PlayerEntity ? (PlayerEntity)livingEntity : null;
        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        if (!world.isClient) {
            for (StatusEffectInstance statusEffectInstance : PotionUtils.getPotionEffects(itemStack)) {
                livingEntity.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
            }
        }

        if (playerEntity != null) {
            playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
        }

        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            if (itemStack.size <= 0) {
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
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return i > 0 ? 16777215 : PotionUtils.getColor(PotionUtils.getPotionEffects(itemStack));
    }

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(PotionUtils.getPotion(itemStack).getName("potion.effect."));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        PotionUtils.buildTooltip(itemStack, list, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return !PotionUtils.getPotionEffects(itemStack).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (Potion potion : Potion.REGISTRY) {
            list.add(PotionUtils.setPotion(new ItemStack(item), potion));
        }
    }
}

