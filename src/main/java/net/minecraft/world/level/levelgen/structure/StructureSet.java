package net.minecraft.world.level.levelgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

public record StructureSet(List<StructureSelectionEntry> structures, StructurePlacement placement) {
    public static final Codec<StructureSet> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(StructureSet.StructureSelectionEntry.CODEC.listOf().fieldOf("structures").forGetter(StructureSet::structures), StructurePlacement.CODEC.fieldOf("placement").forGetter(StructureSet::placement)).apply(instance, (BiFunction)(StructureSet::new));
    });
    public static final Codec<Holder<StructureSet>> CODEC;

    public StructureSet(Holder<ConfiguredStructureFeature<?, ?>> holder, StructurePlacement structurePlacement) {
        this(List.of(new StructureSelectionEntry(holder, 1)), structurePlacement);
    }

    public StructureSet(List<StructureSelectionEntry> list, StructurePlacement structurePlacement) {
        this.structures = list;
        this.placement = structurePlacement;
    }

    public static StructureSelectionEntry entry(Holder<ConfiguredStructureFeature<?, ?>> holder, int i) {
        return new StructureSelectionEntry(holder, i);
    }

    public static StructureSelectionEntry entry(Holder<ConfiguredStructureFeature<?, ?>> holder) {
        return new StructureSelectionEntry(holder, 1);
    }

    public List<StructureSelectionEntry> structures() {
        return this.structures;
    }

    public StructurePlacement placement() {
        return this.placement;
    }

    static {
        CODEC = RegistryFileCodec.create(Registry.STRUCTURE_SET_REGISTRY, DIRECT_CODEC);
    }

    public static record StructureSelectionEntry(Holder<ConfiguredStructureFeature<?, ?>> structure, int weight) {
        public static final Codec<StructureSelectionEntry> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ConfiguredStructureFeature.CODEC.fieldOf("structure").forGetter(StructureSelectionEntry::structure), ExtraCodecs.POSITIVE_INT.fieldOf("weight").forGetter(StructureSelectionEntry::weight)).apply(instance, (BiFunction)(StructureSelectionEntry::new));
        });

        public StructureSelectionEntry(Holder<ConfiguredStructureFeature<?, ?>> holder, int i) {
            this.structure = holder;
            this.weight = i;
        }

        public boolean generatesInMatchingBiome(Predicate<Holder<Biome>> predicate) {
            HolderSet<Biome> holderSet = ((ConfiguredStructureFeature)this.structure().value()).biomes();
            return holderSet.stream().anyMatch(predicate);
        }

        public Holder<ConfiguredStructureFeature<?, ?>> structure() {
            return this.structure;
        }

        public int weight() {
            return this.weight;
        }
    }
}

