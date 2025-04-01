package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.apache.commons.lang3.StringUtils;

public record RoomerinoComponentino(ResourceLocation id) implements TooltipProvider {
    public static final Codec<RoomerinoComponentino> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(ResourceLocation.CODEC.fieldOf("structure").forGetter(RoomerinoComponentino::id))
            .apply(instance, RoomerinoComponentino::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, RoomerinoComponentino> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC, RoomerinoComponentino::id, RoomerinoComponentino::new
    );
    public static final String STRUCTURE_PREFIX = "hub/room/";
    public static final String LANGUAGE_PREFIX = "room";

    public ResourceLocation structureId() {
        return idToStructure(this.id);
    }

    @Override
    public void addToTooltip(
        Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
    ) {
        String string = this.id.toLanguageKey("room");
        consumer.accept(Component.translatable("item.minecraft.shimmering_key.room", Component.translatable(string)).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    public static ResourceLocation structureToId(ResourceLocation resourceLocation) {
        return resourceLocation.withPath(string -> StringUtils.removeStart(string, "hub/room/"));
    }

    public static ResourceLocation idToStructure(ResourceLocation resourceLocation) {
        return resourceLocation.withPrefix("hub/room/");
    }
}

