package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

public class FireworksChargeItem extends Item {
    public FireworksChargeItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        NbtCompound nbtCompound = itemStack.getNbt("Explosion");
        if (nbtCompound != null) {
            addExplosionInfo(nbtCompound, list);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void addExplosionInfo(NbtCompound nbtCompound, List<Text> list) {
        FireworksItem.Shape shape = FireworksItem.Shape.byIdOrDefault(nbtCompound.getByte("Type"));
        list.add(new TranslatableText("item.minecraft.firework_star.shape." + shape.getKey()).setFormatting(Formatting.GRAY));
        int[] is = nbtCompound.getIntArray("Colors");
        if (is.length > 0) {
            list.add(appendCustomColorInfo(new LiteralText("").setFormatting(Formatting.GRAY), is));
        }

        int[] js = nbtCompound.getIntArray("FadeColors");
        if (js.length > 0) {
            list.add(appendCustomColorInfo(new TranslatableText("item.minecraft.firework_star.fade_to").append(" ").setFormatting(Formatting.GRAY), js));
        }

        if (nbtCompound.getBoolean("Trail")) {
            list.add(new TranslatableText("item.minecraft.firework_star.trail").setFormatting(Formatting.GRAY));
        }

        if (nbtCompound.getBoolean("Flicker")) {
            list.add(new TranslatableText("item.minecraft.firework_star.flicker").setFormatting(Formatting.GRAY));
        }
    }

    @Environment(EnvType.CLIENT)
    private static Text appendCustomColorInfo(Text text, int[] is) {
        for (int i = 0; i < is.length; i++) {
            if (i > 0) {
                text.append(", ");
            }

            text.append(getColorInfo(is[i]));
        }

        return text;
    }

    @Environment(EnvType.CLIENT)
    private static Text getColorInfo(int i) {
        DyeColor dyeColor = DyeColor.byFireworkColor(i);
        return dyeColor == null
            ? new TranslatableText("item.minecraft.firework_star.custom_color")
            : new TranslatableText("item.minecraft.firework_star." + dyeColor.getKey());
    }
}

