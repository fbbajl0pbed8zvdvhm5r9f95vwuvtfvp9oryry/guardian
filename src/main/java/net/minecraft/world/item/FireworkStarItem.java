package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.level.Level;

public class FireworkStarItem extends Item {
    public FireworkStarItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag compoundTag = stack.getTagElement("Explosion");
        if (compoundTag != null) {
            appendHoverText(compoundTag, tooltip);
        }
    }

    public static void appendHoverText(CompoundTag compound, List<Component> tooltip) {
        FireworkRocketItem.Shape shape = FireworkRocketItem.Shape.byId(compound.getByte("Type"));
        tooltip.add(new TranslatableComponent("item.minecraft.firework_star.shape." + shape.getName()).withStyle(ChatFormatting.GRAY));
        int[] is = compound.getIntArray("Colors");
        if (is.length > 0) {
            tooltip.add(appendColors(new TextComponent("").withStyle(ChatFormatting.GRAY), is));
        }

        int[] js = compound.getIntArray("FadeColors");
        if (js.length > 0) {
            tooltip.add(appendColors(new TranslatableComponent("item.minecraft.firework_star.fade_to").append(" ").withStyle(ChatFormatting.GRAY), js));
        }

        if (compound.getBoolean("Trail")) {
            tooltip.add(new TranslatableComponent("item.minecraft.firework_star.trail").withStyle(ChatFormatting.GRAY));
        }

        if (compound.getBoolean("Flicker")) {
            tooltip.add(new TranslatableComponent("item.minecraft.firework_star.flicker").withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component appendColors(MutableComponent mutableComponent, int[] is) {
        for (int i = 0; i < is.length; i++) {
            if (i > 0) {
                mutableComponent.append(", ");
            }

            mutableComponent.append(getColorName(is[i]));
        }

        return mutableComponent;
    }

    private static Component getColorName(int i) {
        DyeColor dyeColor = DyeColor.byFireworkColor(i);
        return dyeColor == null
            ? new TranslatableComponent("item.minecraft.firework_star.custom_color")
            : new TranslatableComponent("item.minecraft.firework_star." + dyeColor.getName());
    }
}

