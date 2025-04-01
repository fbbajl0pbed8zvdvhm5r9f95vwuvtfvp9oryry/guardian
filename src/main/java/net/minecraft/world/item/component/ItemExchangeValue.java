package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public record ItemExchangeValue(float value) implements TooltipProvider {
    public static final Codec<ItemExchangeValue> CODEC = ExtraCodecs.NON_NEGATIVE_FLOAT.xmap(ItemExchangeValue::new, ItemExchangeValue::value);
    public static final StreamCodec<ByteBuf, ItemExchangeValue> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, ItemExchangeValue::value, ItemExchangeValue::new
    );

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        if (!itemStack.has(DataComponents.WORLD_MODIFIERS)) {
            float f = this.getValue(player, itemStack);
            double d = Math.round(f * 1000.0) / 1000.0;
            consumer.accept(
                Component.translatable("item.exchange_value", Component.literal(d + "").withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.YELLOW)
            );
            consumer.accept(Component.translatable("world.effect.convert"));
        }
    }

    public float getValue(@Nullable Player player, ItemStack itemStack) {
        float f = this.value;
        if (player != null) {
            for (Holder<PlayerUnlock> holder : BuiltInRegistries.PLAYER_UNLOCK.listElements().toList()) {
                if (player.isActive(holder)) {
                    for (Entry<TagKey<Item>, Float> entry : holder.value().experienceFactorForItemTag().entrySet()) {
                        if (itemStack.is(entry.getKey())) {
                            f *= entry.getValue();
                        }
                    }

                    for (Entry<Item, Float> entry2 : holder.value().experienceFactorForItem().entrySet()) {
                        if (itemStack.is(entry2.getKey())) {
                            f *= entry2.getValue();
                        }
                    }
                }
            }
        }

        f += this.getValueSum(player, itemStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems());
        f += this.getValueSum(player, itemStack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).items());
        return itemStack.getCount() * f;
    }

    private float getValueSum(@Nullable Player player, Iterable<ItemStack> iterable) {
        float f = 0.0F;

        for (ItemStack itemStack : iterable) {
            f += itemStack.getOrDefault(DataComponents.EXCHANGE_VALUE, Item.NO_EXCHANGE).getValue(player, itemStack);
        }

        return f;
    }
}

