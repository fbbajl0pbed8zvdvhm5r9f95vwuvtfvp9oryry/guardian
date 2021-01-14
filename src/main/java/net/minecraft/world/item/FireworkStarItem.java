package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    @Environment(EnvType.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag compoundTag = stack.getTagElement("Explosion");
        if (compoundTag != null) {
            appendHoverText(compoundTag, tooltip);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void appendHoverText(CompoundTag compound, List<Component> tooltipComponents) {
        FireworkRocketItem.Shape shape = FireworkRocketItem.Shape.byId(compound.getByte("Type"));
        tooltipComponents.add(new TranslatableComponent("item.minecraft.firework_star.shape." + shape.getName()).withStyle(ChatFormatting.GRAY));
        int[] is = compound.getIntArray("Colors");
        if (is.length > 0) {
            tooltipComponents.add(appendColors(new TextComponent("").withStyle(ChatFormatting.GRAY), is));
        }

        int[] js = compound.getIntArray("FadeColors");
        if (js.length > 0) {
            tooltipComponents.add(
                appendColors(new TranslatableComponent("item.minecraft.firework_star.fade_to").append(" ").withStyle(ChatFormatting.GRAY), js)
            );
        }

        if (compound.getBoolean("Trail")) {
            tooltipComponents.add(new TranslatableComponent("item.minecraft.firework_star.trail").withStyle(ChatFormatting.GRAY));
        }

        if (compound.getBoolean("Flicker")) {
            tooltipComponents.add(new TranslatableComponent("item.minecraft.firework_star.flicker").withStyle(ChatFormatting.GRAY));
        }
    }

    @Environment(EnvType.CLIENT)
    private static Component appendColors(MutableComponent tooltipComponent, int[] colors) {
        for (int i = 0; i < colors.length; i++) {
            if (i > 0) {
                tooltipComponent.append(", ");
            }

            tooltipComponent.append(getColorName(colors[i]));
        }

        return tooltipComponent;
    }

    @Environment(EnvType.CLIENT)
    private static Component getColorName(int color) {
        DyeColor dyeColor = DyeColor.byFireworkColor(color);
        return dyeColor == null
            ? new TranslatableComponent("item.minecraft.firework_star.custom_color")
            : new TranslatableComponent("item.minecraft.firework_star." + dyeColor.getName());
    }
}

