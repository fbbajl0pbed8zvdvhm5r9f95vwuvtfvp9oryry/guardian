package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.TooltipProvider;

public record MobTrophyInfo(Holder<EntityType<?>> type, boolean shiny) implements TooltipProvider {
    public static final Codec<MobTrophyInfo> CODEC = Codec.withAlternative(
        RecordCodecBuilder.create(
            instance -> instance.group(
                    RegistryFixedCodec.create(Registries.ENTITY_TYPE).fieldOf("type").forGetter(MobTrophyInfo::type),
                    Codec.BOOL.fieldOf("shiny").forGetter(MobTrophyInfo::shiny)
                )
                .apply(instance, MobTrophyInfo::new)
        ),
        RegistryFixedCodec.create(Registries.ENTITY_TYPE),
        holder -> new MobTrophyInfo(holder, false)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, MobTrophyInfo> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.holderRegistry(Registries.ENTITY_TYPE), MobTrophyInfo::type, ByteBufCodecs.BOOL, MobTrophyInfo::shiny, MobTrophyInfo::new
    );

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        consumer.accept(Component.translatable("item.minecraft.mob_trophy.entity", this.type.value().getDescription()));
        if (this.shiny) {
            consumer.accept(Component.translatable("item.minecraft.mob_trophy.shiny").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}

