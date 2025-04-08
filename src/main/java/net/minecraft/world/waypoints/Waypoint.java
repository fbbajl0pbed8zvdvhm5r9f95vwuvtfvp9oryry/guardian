package net.minecraft.world.waypoints;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public interface Waypoint {
    int MAX_RANGE = 60000000;
    AttributeModifier WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER = new AttributeModifier(
        ResourceLocation.withDefaultNamespace("waypoint_transmit_range_hide"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    static Item.Properties addHideAttribute(Item.Properties properties) {
        return properties.component(
            DataComponents.ATTRIBUTE_MODIFIERS,
            ItemAttributeModifiers.builder()
                .add(
                    Attributes.WAYPOINT_TRANSMIT_RANGE, WAYPOINT_TRANSMIT_RANGE_HIDE_MODIFIER, EquipmentSlotGroup.HEAD, ItemAttributeModifiers.Display.hidden()
                )
                .build()
        );
    }

    class Icon {
        public static final Codec<Waypoint.Icon> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Waypoint.Icon.Fade.CODEC.fieldOf("alpha_fade").forGetter(icon -> icon.alphaFade),
                    ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("color").forGetter(icon -> icon.color)
                )
                .apply(instance, Waypoint.Icon::new)
        );
        public static final StreamCodec<ByteBuf, Waypoint.Icon> STREAM_CODEC = StreamCodec.composite(
            Waypoint.Icon.Fade.STREAM_CODEC, icon -> icon.alphaFade, ByteBufCodecs.optional(ByteBufCodecs.RGB_COLOR), icon -> icon.color, Waypoint.Icon::new
        );
        public static final Waypoint.Icon NULL = new Waypoint.Icon();
        public Waypoint.Icon.Fade alphaFade = Waypoint.Icon.Fade.DEFAULT;
        public Optional<Integer> color = Optional.empty();

        public Icon() {
        }

        private Icon(Waypoint.Icon.Fade fade, Optional<Integer> optional) {
            this.alphaFade = fade;
            this.color = optional;
        }

        public Waypoint.Icon cloneAndAssignColor(LivingEntity livingEntity) {
            return this.color.isPresent()
                ? this
                : new Waypoint.Icon(
                    this.alphaFade,
                    Optional.ofNullable(livingEntity.getTeam())
                        .map(playerTeam -> playerTeam.getColor().getColor())
                        .map(integer -> integer == 0 ? -13619152 : integer)
                );
        }

        public record Fade(int nearDist, int farDist, float nearAlpha, float farAlpha) {
            private static final Function<Byte, Float> byteToFloat = byte_ -> (byte_ & 0xFF) / 255.0F;
            private static final Function<Float, Byte> floatToByte = float_ -> (byte)(float_ * 255.0F);
            public static final Codec<Waypoint.Icon.Fade> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("near_dist").forGetter(Waypoint.Icon.Fade::nearDist),
                        Codec.INT.fieldOf("far_dist").forGetter(Waypoint.Icon.Fade::farDist),
                        Codec.BYTE.xmap(byteToFloat, floatToByte).fieldOf("near_alpha").forGetter(Waypoint.Icon.Fade::nearAlpha),
                        Codec.BYTE.xmap(byteToFloat, floatToByte).fieldOf("far_alpha").forGetter(Waypoint.Icon.Fade::farAlpha)
                    )
                    .apply(instance, Waypoint.Icon.Fade::new)
            );
            public static final StreamCodec<ByteBuf, Waypoint.Icon.Fade> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT,
                Waypoint.Icon.Fade::nearDist,
                ByteBufCodecs.INT,
                Waypoint.Icon.Fade::farDist,
                ByteBufCodecs.BYTE.map(byteToFloat, floatToByte),
                Waypoint.Icon.Fade::nearAlpha,
                ByteBufCodecs.BYTE.map(byteToFloat, floatToByte),
                Waypoint.Icon.Fade::farAlpha,
                Waypoint.Icon.Fade::new
            );
            public static final Waypoint.Icon.Fade DEFAULT = new Waypoint.Icon.Fade(128, 332, 1.0F, 0.2F);

            public float lerpAlpha(float f) {
                return Mth.lerp((f - this.nearDist) / (this.farDist - this.nearDist), this.nearAlpha(), this.farAlpha());
            }
        }
    }
}

