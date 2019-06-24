package net.minecraft.world.gen;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class GenerationStep {
    public enum Carver {
        AIR("air"),
        LIQUID("liquid");

        private static final Map<String, GenerationStep.Carver> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Carver::getName, carver -> (GenerationStep.Carver)carver));
        private final String name;

        Carver(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }
    }

    public enum Feature {
        RAW_GENERATION("raw_generation"),
        LOCAL_MODIFICATIONS("local_modifications"),
        UNDERGROUND_STRUCTURES("underground_structures"),
        SURFACE_STRUCTURES("surface_structures"),
        UNDERGROUND_ORES("underground_ores"),
        UNDERGROUND_DECORATION("underground_decoration"),
        VEGETAL_DECORATION("vegetal_decoration"),
        TOP_LAYER_MODIFICATION("top_layer_modification");

        private static final Map<String, GenerationStep.Feature> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Feature::getName, feature -> (GenerationStep.Feature)feature));
        private final String name;

        Feature(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }
    }
}

