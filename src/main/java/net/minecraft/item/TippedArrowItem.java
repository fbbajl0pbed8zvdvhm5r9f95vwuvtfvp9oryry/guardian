package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.text.Text;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class TippedArrowItem extends ArrowItem {
    public TippedArrowItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack defaultItem() {
        return PotionUtils.setPotion(super.defaultItem(), Potions.POISON);
    }

    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (Potion potion : Registry.POTION) {
                if (!potion.getEffects().isEmpty()) {
                    defaultedList.add(PotionUtils.setPotion(new ItemStack(this), potion));
                }
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return PotionUtils.getPotion(itemStack).getName(this.getTranslationKey() + ".effect.");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        PotionUtils.buildTooltip(itemStack, list, 0.125F);
    }
}

