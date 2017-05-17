package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.locale.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class TippedArrowItem extends ArrowItem {
    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack defaultItem() {
        return PotionUtils.setPotion(super.defaultItem(), Potions.POISON);
    }

    @Override
    public AbstractArrowEntity asEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        ArrowEntity arrowEntity = new ArrowEntity(world, livingEntity);
        arrowEntity.setEffects(itemStack);
        return arrowEntity;
    }

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(PotionUtils.getPotion(itemStack).getName("tipped_arrow.effect."));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (Potion potion : Potion.REGISTRY) {
                if (!potion.getEffects().isEmpty()) {
                    defaultedList.add(PotionUtils.setPotion(new ItemStack(this), potion));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        PotionUtils.buildTooltip(itemStack, list, 0.125F);
    }
}

