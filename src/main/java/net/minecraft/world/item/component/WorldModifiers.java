package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.mines.WorldEffect;

public record WorldModifiers(List<WorldEffect> effects, boolean includeDescription) implements TooltipProvider {
    public static final Codec<WorldModifiers> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                WorldEffect.CODEC.listOf().fieldOf("effects").forGetter(WorldModifiers::effects),
                Codec.BOOL.fieldOf("include_description").forGetter(WorldModifiers::includeDescription)
            )
            .apply(instance, WorldModifiers::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, WorldModifiers> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.registry(Registries.WORLD_EFFECT).apply(ByteBufCodecs.list()),
        WorldModifiers::effects,
        ByteBufCodecs.BOOL,
        WorldModifiers::includeDescription,
        WorldModifiers::new
    );
    public static final WorldModifiers EMPTY = new WorldModifiers(List.of(), false);
    private static final Component LOCKED_DESCRIPTION = Component.literal("???");
    private static final Component WON = Component.literal("Won").withStyle(ChatFormatting.GREEN);
    private static final Component LOST = Component.literal("Lost").withStyle(ChatFormatting.RED);
    private static final Style HINT_STYLE = Style.EMPTY.withColor(ChatFormatting.GRAY);

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        Boolean boolean_ = itemStack.get(DataComponents.MINE_COMPLETED);
        if (boolean_ != null) {
            consumer.accept(Component.literal("Status: ").append(boolean_ ? WON : LOST).withStyle(ChatFormatting.GRAY));
            consumer.accept(CommonComponents.EMPTY);
        }

        boolean bl = itemStack.get(DataComponents.WORLD_EFFECT_HINT) != null;
        boolean bl2 = itemStack.get(DataComponents.WORLD_EFFECT_UNLOCK) != null;
        if (this.includeDescription) {
            for (WorldEffect worldEffect : this.effects) {
                consumer.accept(wrapWithModifier(worldEffect, this.describeEffect(player, worldEffect, bl, bl2)));
            }
        } else {
            consumer.accept(Component.literal("Effects:"));

            for (WorldEffect worldEffect2 : this.effects) {
                Component component = wrapWithModifier(worldEffect2, worldEffect2.name());
                consumer.accept(Component.literal("  ").append(component));
            }
        }
    }

    private Component describeEffect(@Nullable Player player, WorldEffect worldEffect, boolean bl, boolean bl2) {
        boolean bl3 = player != null && player.level().isEffectUnlocked(worldEffect);
        if (!bl3 && bl2) {
            return LOCKED_DESCRIPTION;
        } else if (bl) {
            Component component = ComponentUtils.mergeStyles(worldEffect.unlockHint().copy(), HINT_STYLE);
            return Component.translatable("unlocks.screen.hint", component);
        } else {
            return worldEffect.description();
        }
    }

    private static Component wrapWithModifier(WorldEffect worldEffect, Component component) {
        float f = worldEffect.experienceModifier();
        return f != 1.0F ? Component.translatable("world.effect.experience_modifier", component, f) : component;
    }
}

