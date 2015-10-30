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
import net.minecraft.world.World;

public class TippedArrowItem extends ArrowItem {
    @Override
    public AbstractArrowEntity asEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        ArrowEntity arrowEntity = new ArrowEntity(world, livingEntity);
        arrowEntity.setEffects(itemStack);
        return arrowEntity;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return i == 0 ? PotionUtils.getColor(PotionUtils.getPotionEffects(itemStack)) : 16777215;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (Potion potion : Potion.REGISTRY) {
            list.add(PotionUtils.setPotion(new ItemStack(item), potion));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        PotionUtils.buildTooltip(itemStack, list, 0.125F);
    }

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(PotionUtils.getPotion(itemStack).getName("tipped_arrow.effect."));
    }
}

