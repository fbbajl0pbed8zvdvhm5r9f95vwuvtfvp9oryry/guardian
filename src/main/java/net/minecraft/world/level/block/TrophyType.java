package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

public enum TrophyType implements StringRepresentable, TooltipProvider {
    GOLD("gold"),
    MEGA_SPUD("mega_spud"),
    NO_MEDAL("no_medal");

    public static final Codec<TrophyType> CODEC = StringRepresentable.fromEnum(TrophyType::values);
    public static final StreamCodec<ByteBuf, TrophyType> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Enum::ordinal);
    private final String name;

    TrophyType(final String string) {
        this.name = string;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        consumer.accept(Component.translatable("trophy." + this.name).withStyle(ChatFormatting.GRAY));
    }
}

