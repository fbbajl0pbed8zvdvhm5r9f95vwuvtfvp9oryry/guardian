package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.locale.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.world.World;

public class TippedArrowItem extends ArrowItem {
    @Override
    public AbstractArrowEntity asEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        return new ArrowEntity(world, livingEntity, itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return i == 0 ? PotionItem.getColor(PotionItem.getPotionEffects(itemStack)) : 16777215;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.NIGHT_VISION));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.INVISIBILITY));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.LEAPING));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.FIRE_RESISTANCE));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.SWIFTNESS));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.SLOWNESS));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.WATER_BREATHING));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.HEALING));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.HARMING));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.POISON));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.REGENERATION));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.STRENGTH));
        list.add(PotionItem.setPotion(new ItemStack(item), Potions.WEAKNESS));
    }

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate("tipped_arrow.effect." + Potion.REGISTRY.getKey(PotionItem.getPotion(itemStack)).getPath());
    }
}

