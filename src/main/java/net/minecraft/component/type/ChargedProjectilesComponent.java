package net.minecraft.component.type;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ChargedProjectilesComponent implements TooltipAppender {
    public static final ChargedProjectilesComponent DEFAULT = new ChargedProjectilesComponent(List.of());
    public static final Codec<ChargedProjectilesComponent> CODEC = ItemStack.CODEC
        .listOf()
        .xmap(ChargedProjectilesComponent::new, chargedProjectilesComponent -> chargedProjectilesComponent.projectiles);
    public static final PacketCodec<RegistryByteBuf, ChargedProjectilesComponent> PACKET_CODEC = ItemStack.PACKET_CODEC
        .collect(PacketCodecs.toList())
        .xmap(ChargedProjectilesComponent::new, component -> component.projectiles);
    private final List<ItemStack> projectiles;

    private ChargedProjectilesComponent(List<ItemStack> projectiles) {
        this.projectiles = projectiles;
    }

    public static ChargedProjectilesComponent of(ItemStack projectile) {
        return new ChargedProjectilesComponent(List.of(projectile.copy()));
    }

    public static ChargedProjectilesComponent of(List<ItemStack> projectiles) {
        return new ChargedProjectilesComponent(List.copyOf(Lists.transform(projectiles, ItemStack::copy)));
    }

    public boolean contains(Item item) {
        for (ItemStack itemStack : this.projectiles) {
            if (itemStack.isOf(item)) {
                return true;
            }
        }

        return false;
    }

    public List<ItemStack> getProjectiles() {
        return Lists.transform(this.projectiles, ItemStack::copy);
    }

    public boolean isEmpty() {
        return this.projectiles.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        return this == o
            ? true
            : o instanceof ChargedProjectilesComponent chargedProjectilesComponent
                && ItemStack.stacksEqual(this.projectiles, chargedProjectilesComponent.projectiles);
    }

    @Override
    public int hashCode() {
        return ItemStack.listHashCode(this.projectiles);
    }

    @Override
    public String toString() {
        return "ChargedProjectiles[items=" + this.projectiles + "]";
    }

    @Override
    public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
        for (ItemStack itemStack : this.projectiles) {
            textConsumer.accept(Text.translatable("item.minecraft.crossbow.projectile").append(ScreenTexts.SPACE).append(itemStack.toHoverableText()));
            TooltipDisplayComponent tooltipDisplayComponent = itemStack.getOrDefault(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplayComponent.DEFAULT);
            itemStack.appendTooltip(
                context,
                tooltipDisplayComponent,
                null,
                TooltipType.BASIC,
                text -> textConsumer.accept(Text.literal("  ").append(text).formatted(Formatting.GRAY))
            );
        }
    }
}

