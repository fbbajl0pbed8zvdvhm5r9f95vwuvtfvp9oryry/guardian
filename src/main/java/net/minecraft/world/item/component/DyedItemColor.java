package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public record DyedItemColor(int rgb) implements TooltipProvider {
    public static final Codec<DyedItemColor> CODEC = ExtraCodecs.RGB_COLOR_CODEC.xmap(DyedItemColor::new, DyedItemColor::rgb);
    public static final StreamCodec<ByteBuf, DyedItemColor> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, DyedItemColor::rgb, DyedItemColor::new);
    public static final int LEATHER_COLOR = -6265536;

    public static int getOrDefault(ItemStack itemStack, int i) {
        DyedItemColor dyedItemColor = itemStack.get(DataComponents.DYED_COLOR);
        return dyedItemColor != null ? ARGB.opaque(dyedItemColor.rgb()) : i;
    }

    public static ItemStack applyDyes(ItemStack itemStack, List<DyeItem> list) {
        if (!itemStack.is(ItemTags.DYEABLE)) {
            return ItemStack.EMPTY;
        }

        ItemStack itemStack2 = itemStack.copyWithCount(1);
        int i = 0;
        int j = 0;
        int k = 0;
        int l = 0;
        int m = 0;
        DyedItemColor dyedItemColor = itemStack2.get(DataComponents.DYED_COLOR);
        if (dyedItemColor != null) {
            int n = ARGB.red(dyedItemColor.rgb());
            int o = ARGB.green(dyedItemColor.rgb());
            int p = ARGB.blue(dyedItemColor.rgb());
            l += Math.max(n, Math.max(o, p));
            i += n;
            j += o;
            k += p;
            m++;
        }

        for (DyeItem dyeItem : list) {
            int q = dyeItem.getDyeColor().getTextureDiffuseColor();
            int r = ARGB.red(q);
            int s = ARGB.green(q);
            int t = ARGB.blue(q);
            l += Math.max(r, Math.max(s, t));
            i += r;
            j += s;
            k += t;
            m++;
        }

        int u = i / m;
        int v = j / m;
        int w = k / m;
        float f = (float)l / m;
        float g = Math.max(u, Math.max(v, w));
        u = (int)(u * f / g);
        v = (int)(v * f / g);
        w = (int)(w * f / g);
        int x = ARGB.color(0, u, v, w);
        itemStack2.set(DataComponents.DYED_COLOR, new DyedItemColor(x));
        return itemStack2;
    }

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        if (tooltipFlag.isAdvanced()) {
            consumer.accept(Component.translatable("item.color", String.format(Locale.ROOT, "#%06X", this.rgb)).withStyle(ChatFormatting.GRAY));
        } else {
            consumer.accept(Component.translatable("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}

