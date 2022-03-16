package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.StringRepresentable;

public class GenerationStep {
    public enum Carving implements StringRepresentable {
        AIR("air"),
        LIQUID("liquid");

        public static final Codec<GenerationStep.Carving> CODEC = StringRepresentable.fromEnum(GenerationStep.Carving::values, GenerationStep.Carving::byName);
        private static final Map<String, GenerationStep.Carving> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Carving::getName, carving -> (GenerationStep.Carving)carving));
        private final String name;

        Carving(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        @Nullable
        public static GenerationStep.Carving byName(String string) {
            return BY_NAME.get(string);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public enum Decoration implements StringRepresentable {
        RAW_GENERATION("raw_generation"),
        LAKES("lakes"),
        LOCAL_MODIFICATIONS("local_modifications"),
        UNDERGROUND_STRUCTURES("underground_structures"),
        SURFACE_STRUCTURES("surface_structures"),
        STRONGHOLDS("strongholds"),
        UNDERGROUND_ORES("underground_ores"),
        UNDERGROUND_DECORATION("underground_decoration"),
        FLUID_SPRINGS("fluid_springs"),
        VEGETAL_DECORATION("vegetal_decoration"),
        TOP_LAYER_MODIFICATION("top_layer_modification");

        public static final Codec<GenerationStep.Decoration> CODEC = StringRepresentable.fromEnum(
            GenerationStep.Decoration::values, GenerationStep.Decoration::byName
        );
        private static final Map<String, GenerationStep.Decoration> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Decoration::getName, decoration -> (GenerationStep.Decoration)decoration));
        private final String name;

        Decoration(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }

        @Nullable
        public static GenerationStep.Decoration byName(String string) {
            return BY_NAME.get(string);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

