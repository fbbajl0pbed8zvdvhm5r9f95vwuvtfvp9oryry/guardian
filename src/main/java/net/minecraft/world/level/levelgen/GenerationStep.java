package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class GenerationStep {
    public static enum Carving {
        AIR("air"),
        LIQUID("liquid");

        private static final Map<String, Carving> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Carving::getName, (carving) -> {
            return carving;
        }));
        private final String name;

        private Carving(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }
    }

    public static enum Decoration {
        RAW_GENERATION("raw_generation"),
        LOCAL_MODIFICATIONS("local_modifications"),
        UNDERGROUND_STRUCTURES("underground_structures"),
        SURFACE_STRUCTURES("surface_structures"),
        UNDERGROUND_ORES("underground_ores"),
        UNDERGROUND_DECORATION("underground_decoration"),
        VEGETAL_DECORATION("vegetal_decoration"),
        TOP_LAYER_MODIFICATION("top_layer_modification");

        private static final Map<String, Decoration> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Decoration::getName, (decoration) -> {
            return decoration;
        }));
        private final String name;

        private Decoration(String string) {
            this.name = string;
        }

        public String getName() {
            return this.name;
        }
    }
}

