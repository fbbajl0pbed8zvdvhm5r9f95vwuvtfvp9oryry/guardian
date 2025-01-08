package net.minecraft.world.entity.animal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;

public class PigVariant {
    public static final Codec<PigVariant> DIRECT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                PigVariant.ModelType.CODEC.optionalFieldOf("model", PigVariant.ModelType.NORMAL).forGetter(pigVariant -> pigVariant.model),
                ResourceLocation.CODEC.fieldOf("texture").forGetter(pigVariant -> pigVariant.texture),
                RegistryCodecs.homogeneousList(Registries.BIOME).optionalFieldOf("biomes").forGetter(pigVariant -> pigVariant.biomes)
            )
            .apply(instance, PigVariant::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, PigVariant> DIRECT_STREAM_CODEC = StreamCodec.composite(
        PigVariant.ModelType.STREAM_CODEC,
        pigVariant -> pigVariant.model,
        ResourceLocation.STREAM_CODEC,
        pigVariant -> pigVariant.texture,
        ByteBufCodecs.holderSet(Registries.BIOME).apply(ByteBufCodecs::optional),
        pigVariant -> pigVariant.biomes,
        PigVariant::new
    );
    public static final Codec<Holder<PigVariant>> CODEC = RegistryFileCodec.create(Registries.PIG_VARIANT, DIRECT_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<PigVariant>> STREAM_CODEC = ByteBufCodecs.holder(
        Registries.PIG_VARIANT, DIRECT_STREAM_CODEC
    );
    private final PigVariant.ModelType model;
    private final ResourceLocation texture;
    private final ResourceLocation fullTexture;
    private final Optional<HolderSet<Biome>> biomes;

    public PigVariant(PigVariant.ModelType modelType, ResourceLocation resourceLocation, Optional<HolderSet<Biome>> optional) {
        this.model = modelType;
        this.texture = resourceLocation;
        this.fullTexture = resourceLocation.withPath(string -> "textures/" + string + ".png");
        this.biomes = optional;
    }

    public PigVariant.ModelType model() {
        return this.model;
    }

    public ResourceLocation fullTexture() {
        return this.fullTexture;
    }

    public Optional<HolderSet<Biome>> biomes() {
        return this.biomes;
    }

    @Override
    public boolean equals(Object object) {
        return !(object instanceof PigVariant pigVariant)
            ? false
            : this.model.equals(pigVariant.model) && this.texture.equals(pigVariant.texture) && this.biomes.equals(pigVariant.biomes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.model, this.texture, this.biomes);
    }

    @Override
    public String toString() {
        return "PigVariant[model=" + this.model + ", texture=" + this.texture + ", biomes=" + this.biomes + "]";
    }

    public enum ModelType implements StringRepresentable {
        NORMAL(0, "normal"),
        COLD(1, "cold");

        public static final Codec<PigVariant.ModelType> CODEC = StringRepresentable.fromEnum(PigVariant.ModelType::values);
        private static final IntFunction<PigVariant.ModelType> BY_ID = ByIdMap.continuous(
            modelType -> modelType.id, values(), ByIdMap.OutOfBoundsStrategy.CLAMP
        );
        public static final StreamCodec<ByteBuf, PigVariant.ModelType> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, modelType -> modelType.id);
        private final int id;
        private final String name;

        ModelType(final int i, final String string) {
            this.id = i;
            this.name = string;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

