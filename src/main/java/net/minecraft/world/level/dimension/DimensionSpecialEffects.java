package net.minecraft.world.level.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.phys.Vec3;

public record DimensionSpecialEffects(
    Optional<Float> cloudLevel,
    boolean hasGround,
    Optional<DimensionSpecialEffects.Sky> sky,
    boolean forceBrightLightmap,
    boolean constantAmbientLight,
    DimensionSpecialEffects.FogScaler fogScaler,
    boolean isAlwaysFoggy,
    boolean hasSunriseAndSunset
) {
    public static final Codec<DimensionSpecialEffects> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.FLOAT.optionalFieldOf("cloud_level").forGetter(DimensionSpecialEffects::cloudLevel),
                Codec.BOOL.fieldOf("has_ground").forGetter(DimensionSpecialEffects::hasGround),
                DimensionSpecialEffects.Sky.CODEC.optionalFieldOf("sky_type").forGetter(DimensionSpecialEffects::sky),
                Codec.BOOL.fieldOf("force_bright_lightmap").forGetter(DimensionSpecialEffects::forceBrightLightmap),
                Codec.BOOL.fieldOf("constant_ambient_light").forGetter(DimensionSpecialEffects::constantAmbientLight),
                DimensionSpecialEffects.FogScaler.CODEC.fieldOf("fog_scaler").forGetter(DimensionSpecialEffects::fogScaler),
                Codec.BOOL.fieldOf("is_always_foggy").forGetter(DimensionSpecialEffects::isAlwaysFoggy),
                Codec.BOOL.fieldOf("has_sunrise_and_sunset").forGetter(DimensionSpecialEffects::hasSunriseAndSunset)
            )
            .apply(instance, DimensionSpecialEffects::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional),
        DimensionSpecialEffects::cloudLevel,
        ByteBufCodecs.BOOL,
        DimensionSpecialEffects::hasGround,
        DimensionSpecialEffects.Sky.STREAM_CODEC.apply(ByteBufCodecs::optional),
        DimensionSpecialEffects::sky,
        ByteBufCodecs.BOOL,
        DimensionSpecialEffects::forceBrightLightmap,
        ByteBufCodecs.BOOL,
        DimensionSpecialEffects::constantAmbientLight,
        DimensionSpecialEffects.FogScaler.STREAM_CODEC,
        DimensionSpecialEffects::fogScaler,
        ByteBufCodecs.BOOL,
        DimensionSpecialEffects::isAlwaysFoggy,
        ByteBufCodecs.BOOL,
        DimensionSpecialEffects::hasSunriseAndSunset,
        DimensionSpecialEffects::new
    );
    private static final float SUNRISE_AND_SUNSET_TIMESPAN = 0.4F;

    public DimensionSpecialEffects withSkyType(Optional<DimensionSpecialEffects.Sky> optional) {
        return new DimensionSpecialEffects(
            this.cloudLevel,
            this.hasGround,
            optional,
            this.forceBrightLightmap,
            this.constantAmbientLight,
            this.fogScaler,
            this.isAlwaysFoggy,
            this.hasSunriseAndSunset
        );
    }

    public boolean isSunriseOrSunset(float f) {
        if (!this.hasSunriseAndSunset) {
            return false;
        }

        float g = Mth.cos(f * (float) (Math.PI * 2));
        return g >= -0.4F && g <= 0.4F;
    }

    public int getSunriseOrSunsetColor(float f) {
        if (!this.hasSunriseAndSunset) {
            return 0;
        }

        float g = Mth.cos(f * (float) (Math.PI * 2));
        float h = g / 0.4F * 0.5F + 0.5F;
        float i = Mth.square(1.0F - (1.0F - Mth.sin(h * (float) Math.PI)) * 0.99F);
        return ARGB.colorFromFloat(i, h * 0.3F + 0.7F, h * h * 0.7F + 0.2F, 0.2F);
    }

    public float getCloudHeight() {
        return this.cloudLevel.orElse(Float.NaN);
    }

    public Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f) {
        return this.fogScaler.getBrightnessDependentFogColor(vec3, f);
    }

    public boolean isFoggyAt(int i, int j) {
        return this.isAlwaysFoggy;
    }

    public static class CodeSky implements DimensionSpecialEffects.Sky {
        public static final Component NAME = Component.translatable("sky.code");
        public static final DimensionSpecialEffects.CodeSky INSTANCE = new DimensionSpecialEffects.CodeSky();
        public static final MapCodec<DimensionSpecialEffects.CodeSky> MAP_CODEC = MapCodec.unit(INSTANCE);
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.CodeSky> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public DimensionSpecialEffects.SkyType type() {
            return DimensionSpecialEffects.SkyType.CODE;
        }

        @Override
        public Component displayName() {
            return NAME;
        }
    }

    public record CubeSky(ResourceLocation textureId, int repeats, float size, Component title) implements DimensionSpecialEffects.Sky {
        public static final MapCodec<DimensionSpecialEffects.CubeSky> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("texture").forGetter(DimensionSpecialEffects.CubeSky::textureId),
                    ExtraCodecs.POSITIVE_INT.fieldOf("repeats").forGetter(DimensionSpecialEffects.CubeSky::repeats),
                    Codec.FLOAT.fieldOf("size").forGetter(DimensionSpecialEffects.CubeSky::size),
                    ComponentSerialization.CODEC.fieldOf("name").forGetter(DimensionSpecialEffects.CubeSky::title)
                )
                .apply(instance, DimensionSpecialEffects.CubeSky::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.CubeSky> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            DimensionSpecialEffects.CubeSky::textureId,
            ByteBufCodecs.VAR_INT,
            DimensionSpecialEffects.CubeSky::repeats,
            ByteBufCodecs.FLOAT,
            DimensionSpecialEffects.CubeSky::size,
            ComponentSerialization.TRUSTED_STREAM_CODEC,
            DimensionSpecialEffects.CubeSky::title,
            DimensionSpecialEffects.CubeSky::new
        );

        @Override
        public DimensionSpecialEffects.SkyType type() {
            return DimensionSpecialEffects.SkyType.CUBE;
        }

        @Override
        public Component displayName() {
            return this.title;
        }
    }

    public static class EndSky implements DimensionSpecialEffects.Sky {
        public static final Component NAME = Component.translatable("sky.end");
        public static final DimensionSpecialEffects.EndSky INSTANCE = new DimensionSpecialEffects.EndSky();
        public static final MapCodec<DimensionSpecialEffects.EndSky> MAP_CODEC = MapCodec.unit(INSTANCE);
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.EndSky> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public DimensionSpecialEffects.SkyType type() {
            return DimensionSpecialEffects.SkyType.END;
        }

        @Override
        public Component displayName() {
            return NAME;
        }
    }

    public enum FogScaler implements StringRepresentable {
        UNSCALED(0, "unscaled") {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f) {
                return vec3;
            }
        },
        OVERWORLD(1, "overworld") {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f) {
                return vec3.multiply(f * 0.94F + 0.06F, f * 0.94F + 0.06F, f * 0.91F + 0.09F);
            }
        },
        END(2, "end") {
            @Override
            public Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f) {
                return vec3.scale(0.15F);
            }
        };

        private static final IntFunction<DimensionSpecialEffects.FogScaler> BY_ID = ByIdMap.continuous(
            fogScaler -> fogScaler.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
        );
        public static final Codec<DimensionSpecialEffects.FogScaler> CODEC = StringRepresentable.fromEnum(DimensionSpecialEffects.FogScaler::values);
        public static final StreamCodec<ByteBuf, DimensionSpecialEffects.FogScaler> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, fogScaler -> fogScaler.id);
        private final int id;
        private final String name;

        FogScaler(final int i, final String string) {
            this.id = i;
            this.name = string;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public abstract Vec3 getBrightnessDependentFogColor(Vec3 vec3, float f);
    }

    public static class OverworldSky implements DimensionSpecialEffects.Sky {
        public static final DimensionSpecialEffects.OverworldSky INSTANCE = new DimensionSpecialEffects.OverworldSky();
        public static final MapCodec<DimensionSpecialEffects.OverworldSky> MAP_CODEC = MapCodec.unit(INSTANCE);
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.OverworldSky> STREAM_CODEC = StreamCodec.unit(INSTANCE);
        public static final Component NAME = Component.translatable("sky.overworld");

        @Override
        public DimensionSpecialEffects.SkyType type() {
            return DimensionSpecialEffects.SkyType.OVERWORLD;
        }

        @Override
        public Component displayName() {
            return NAME;
        }
    }

    public static class Panorama implements DimensionSpecialEffects.Sky {
        public static final Component NAME = Component.translatable("sky.panorama");
        public static final DimensionSpecialEffects.Panorama INSTANCE = new DimensionSpecialEffects.Panorama();
        public static final MapCodec<DimensionSpecialEffects.Panorama> MAP_CODEC = MapCodec.unit(INSTANCE);
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.Panorama> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public DimensionSpecialEffects.SkyType type() {
            return DimensionSpecialEffects.SkyType.PANORAMA;
        }

        @Override
        public Component displayName() {
            return NAME;
        }
    }

    public interface Sky extends TooltipProvider {
        Codec<DimensionSpecialEffects.Sky> CODEC = DimensionSpecialEffects.SkyType.CODEC.dispatch(DimensionSpecialEffects.Sky::type, skyType -> skyType.codec);
        StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.Sky> STREAM_CODEC = DimensionSpecialEffects.SkyType.STREAM_CODEC
            .<RegistryFriendlyByteBuf>cast()
            .dispatch(DimensionSpecialEffects.Sky::type, skyType -> skyType.streamCodec);

        DimensionSpecialEffects.SkyType type();

        Component displayName();

        @Override
        default void addToTooltip(
            Item.TooltipContext tooltipContext, Consumer<Component> consumer, TooltipFlag tooltipFlag, @Nullable Player player, ItemStack itemStack
        ) {
            consumer.accept(Component.translatable("sky.tooltip", this.displayName()));
        }
    }

    public enum SkyType implements StringRepresentable {
        OVERWORLD(0, "overworld", DimensionSpecialEffects.OverworldSky.MAP_CODEC, DimensionSpecialEffects.OverworldSky.STREAM_CODEC),
        END(1, "end", DimensionSpecialEffects.EndSky.MAP_CODEC, DimensionSpecialEffects.EndSky.STREAM_CODEC),
        CUBE(2, "cube", DimensionSpecialEffects.CubeSky.MAP_CODEC, DimensionSpecialEffects.CubeSky.STREAM_CODEC),
        PANORAMA(3, "panorama", DimensionSpecialEffects.Panorama.MAP_CODEC, DimensionSpecialEffects.Panorama.STREAM_CODEC),
        CODE(4, "code", DimensionSpecialEffects.CodeSky.MAP_CODEC, DimensionSpecialEffects.CodeSky.STREAM_CODEC);

        private static final IntFunction<DimensionSpecialEffects.SkyType> BY_ID = ByIdMap.continuous(
            skyType -> skyType.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
        );
        public static final Codec<DimensionSpecialEffects.SkyType> CODEC = StringRepresentable.fromEnum(DimensionSpecialEffects.SkyType::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, DimensionSpecialEffects.SkyType> STREAM_CODEC = ByteBufCodecs.<DimensionSpecialEffects.SkyType>idMapper(
                BY_ID, skyType -> skyType.id
            )
            .cast();
        private final int id;
        private final String name;
        final MapCodec<? extends DimensionSpecialEffects.Sky> codec;
        final StreamCodec<? super RegistryFriendlyByteBuf, ? extends DimensionSpecialEffects.Sky> streamCodec;

        <T extends DimensionSpecialEffects.Sky> SkyType(
            final int i, final String string, final MapCodec<T> mapCodec, final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec
        ) {
            this.id = i;
            this.name = string;
            this.codec = mapCodec;
            this.streamCodec = streamCodec;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

