package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class FireworksChargeItem extends Item {
    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        NbtCompound nbtCompound = itemStack.getNbt("Explosion");
        if (nbtCompound != null) {
            addExplosionInfo(nbtCompound, list);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void addExplosionInfo(NbtCompound nbtCompound, List<String> list) {
        FireworksItem.Shape shape = FireworksItem.Shape.byIdOrDefault(nbtCompound.getByte("Type"));
        list.add(I18n.translate("item.minecraft.firework_star.shape." + shape.getKey()).trim());
        int[] is = nbtCompound.getIntArray("Colors");
        if (is.length > 0) {
            list.add(appendCustomColorInfo(new StringBuilder(), is).toString());
        }

        int[] js = nbtCompound.getIntArray("FadeColors");
        if (js.length > 0) {
            StringBuilder stringBuilder = new StringBuilder(I18n.translate("item.minecraft.firework_star.fade_to")).append(' ');
            list.add(appendCustomColorInfo(stringBuilder, js).toString());
        }

        if (nbtCompound.getBoolean("Trail")) {
            list.add(I18n.translate("item.minecraft.firework_star.trail"));
        }

        if (nbtCompound.getBoolean("Flicker")) {
            list.add(I18n.translate("item.minecraft.firework_star.flicker"));
        }
    }

    @Environment(EnvType.CLIENT)
    private static StringBuilder appendCustomColorInfo(StringBuilder stringBuilder, int[] is) {
        for (int i = 0; i < is.length; i++) {
            if (i > 0) {
                stringBuilder.append(", ");
            }

            stringBuilder.append(getColorInfo(is[i]));
        }

        return stringBuilder;
    }

    @Environment(EnvType.CLIENT)
    private static String getColorInfo(int i) {
        DyeColor dyeColor = DyeColor.byFireworkColor(i);
        return dyeColor == null
            ? I18n.translate("item.minecraft.firework_star.custom_color")
            : I18n.translate("item.minecraft.firework_star." + dyeColor.getKey());
    }
}

