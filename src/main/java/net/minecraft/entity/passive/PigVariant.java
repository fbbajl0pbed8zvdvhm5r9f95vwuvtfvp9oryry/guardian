package net.minecraft.entity.passive;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryCodecs;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryElementCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.function.ValueLists;
import net.minecraft.world.biome.Biome;

public class PigVariant {
    public static final Codec<PigVariant> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                PigVariant.Model.CODEC.optionalFieldOf("model", PigVariant.Model.NORMAL).forGetter(variant -> variant.model),
                Identifier.CODEC.fieldOf("texture").forGetter(variant -> variant.id),
                RegistryCodecs.entryList(RegistryKeys.BIOME).optionalFieldOf("biomes").forGetter(variant -> variant.biomes)
            )
            .apply(instance, PigVariant::new)
    );
    public static final PacketCodec<RegistryByteBuf, PigVariant> PACKET_CODEC = PacketCodec.tuple(
        PigVariant.Model.PACKET_CODEC,
        variant -> variant.model,
        Identifier.PACKET_CODEC,
        variant -> variant.id,
        PacketCodecs.registryEntryList(RegistryKeys.BIOME).collect(PacketCodecs::optional),
        variant -> variant.biomes,
        PigVariant::new
    );
    public static final Codec<RegistryEntry<PigVariant>> ENTRY_CODEC = RegistryElementCodec.of(RegistryKeys.PIG_VARIANT, CODEC);
    public static final PacketCodec<RegistryByteBuf, RegistryEntry<PigVariant>> ENTRY_PACKET_CODEC = PacketCodecs.registryEntry(
        RegistryKeys.PIG_VARIANT, PACKET_CODEC
    );
    private final PigVariant.Model model;
    private final Identifier id;
    private final Identifier textureId;
    private final Optional<RegistryEntryList<Biome>> biomes;

    public PigVariant(PigVariant.Model model, Identifier id, Optional<RegistryEntryList<Biome>> biomes) {
        this.model = model;
        this.id = id;
        this.textureId = id.withPath(path -> "textures/" + path + ".png");
        this.biomes = biomes;
    }

    public PigVariant.Model getModel() {
        return this.model;
    }

    public Identifier getTextureId() {
        return this.textureId;
    }

    public Optional<RegistryEntryList<Biome>> getBiomes() {
        return this.biomes;
    }

    @Override
    public boolean equals(Object o) {
        return !(o instanceof PigVariant pigVariant)
            ? false
            : this.model.equals(pigVariant.model) && this.id.equals(pigVariant.id) && this.biomes.equals(pigVariant.biomes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.model, this.id, this.biomes);
    }

    @Override
    public String toString() {
        return "PigVariant[model=" + this.model + ", texture=" + this.id + ", biomes=" + this.biomes + "]";
    }

    public enum Model implements StringIdentifiable {
        NORMAL(0, "normal"),
        COLD(1, "cold");

        public static final Codec<PigVariant.Model> CODEC = StringIdentifiable.createCodec(PigVariant.Model::values);
        private static final IntFunction<PigVariant.Model> BY_ID = ValueLists.createIndexToValueFunction(
            model -> model.id, values(), ValueLists.OutOfBoundsHandling.CLAMP
        );
        public static final PacketCodec<ByteBuf, PigVariant.Model> PACKET_CODEC = PacketCodecs.indexed(BY_ID, model -> model.id);
        private final int id;
        private final String name;

        Model(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String asString() {
            return this.name;
        }
    }
}

