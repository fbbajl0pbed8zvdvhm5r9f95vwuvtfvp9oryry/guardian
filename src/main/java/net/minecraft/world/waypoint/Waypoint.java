package net.minecraft.world.waypoint;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;

public interface Waypoint {
    int DEFAULT_PLAYER_RANGE = 60000000;
    EntityAttributeModifier DISABLE_TRACKING = new EntityAttributeModifier(
        Identifier.ofVanilla("waypoint_transmit_range_hide"), -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    static Item.Settings disableTracking(Item.Settings settings) {
        return settings.component(
            DataComponentTypes.ATTRIBUTE_MODIFIERS,
            AttributeModifiersComponent.builder()
                .add(EntityAttributes.WAYPOINT_TRANSMIT_RANGE, DISABLE_TRACKING, AttributeModifierSlot.HEAD, AttributeModifiersComponent.Display.getHidden())
                .build()
        );
    }

    class Config {
        public static final Codec<Waypoint.Config> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Waypoint.Config.AlphaFade.CODEC.fieldOf("alpha_fade").forGetter(config -> config.alphaFade),
                    Codecs.RGB.optionalFieldOf("color").forGetter(config -> config.color)
                )
                .apply(instance, Waypoint.Config::new)
        );
        public static final PacketCodec<ByteBuf, Waypoint.Config> PACKET_CODEC = PacketCodec.tuple(
            Waypoint.Config.AlphaFade.PACKET_CODEC,
            config -> config.alphaFade,
            PacketCodecs.optional(PacketCodecs.RGB),
            config -> config.color,
            Waypoint.Config::new
        );
        public static final Waypoint.Config DEFAULT = new Waypoint.Config();
        public Waypoint.Config.AlphaFade alphaFade = Waypoint.Config.AlphaFade.DEFAULT;
        public Optional<Integer> color = Optional.empty();

        public Config() {
        }

        private Config(Waypoint.Config.AlphaFade alphaFade, Optional<Integer> color) {
            this.alphaFade = alphaFade;
            this.color = color;
        }

        public Waypoint.Config withTeamColor(LivingEntity entity) {
            return this.color.isPresent()
                ? this
                : new Waypoint.Config(
                    this.alphaFade,
                    Optional.ofNullable(entity.getScoreboardTeam()).map(team -> team.getColor().getColorValue()).map(color -> color == 0 ? -13619152 : color)
                );
        }

        public record AlphaFade(int nearDist, int farDist, float nearAlpha, float farAlpha) {
            private static final Function<Byte, Float> BYTE_TO_FLOAT = value -> (value & 0xFF) / 255.0F;
            private static final Function<Float, Byte> FLOAT_TO_BYTE = value -> (byte)(value * 255.0F);
            public static final Codec<Waypoint.Config.AlphaFade> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                        Codec.INT.fieldOf("near_dist").forGetter(Waypoint.Config.AlphaFade::nearDist),
                        Codec.INT.fieldOf("far_dist").forGetter(Waypoint.Config.AlphaFade::farDist),
                        Codec.BYTE.xmap(BYTE_TO_FLOAT, FLOAT_TO_BYTE).fieldOf("near_alpha").forGetter(Waypoint.Config.AlphaFade::nearAlpha),
                        Codec.BYTE.xmap(BYTE_TO_FLOAT, FLOAT_TO_BYTE).fieldOf("far_alpha").forGetter(Waypoint.Config.AlphaFade::farAlpha)
                    )
                    .apply(instance, Waypoint.Config.AlphaFade::new)
            );
            public static final PacketCodec<ByteBuf, Waypoint.Config.AlphaFade> PACKET_CODEC = PacketCodec.tuple(
                PacketCodecs.INTEGER,
                Waypoint.Config.AlphaFade::nearDist,
                PacketCodecs.INTEGER,
                Waypoint.Config.AlphaFade::farDist,
                PacketCodecs.BYTE.xmap(BYTE_TO_FLOAT, FLOAT_TO_BYTE),
                Waypoint.Config.AlphaFade::nearAlpha,
                PacketCodecs.BYTE.xmap(BYTE_TO_FLOAT, FLOAT_TO_BYTE),
                Waypoint.Config.AlphaFade::farAlpha,
                Waypoint.Config.AlphaFade::new
            );
            public static final Waypoint.Config.AlphaFade DEFAULT = new Waypoint.Config.AlphaFade(128, 332, 1.0F, 0.2F);

            public float getFade(float distance) {
                return MathHelper.lerp((distance - this.nearDist) / (this.farDist - this.nearDist), this.nearAlpha(), this.farAlpha());
            }
        }
    }
}

