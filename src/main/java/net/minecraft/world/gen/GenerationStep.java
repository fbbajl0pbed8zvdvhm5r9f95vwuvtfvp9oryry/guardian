package net.minecraft.world.gen;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class GenerationStep {
    public enum Carving {
        AIR("air"),
        LIQUID("liquid");

        private static final Map<String, GenerationStep.Carving> f_2974711 = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Carving::m_5606303, carving -> (GenerationStep.Carving)carving));
        private final String f_5804315;

        Carving(String string) {
            this.f_5804315 = string;
        }

        public String m_5606303() {
            return this.f_5804315;
        }
    }

    public enum Decoration {
        RAW_GENERATION("raw_generation"),
        LOCAL_MODIFICATIONS("local_modifications"),
        UNDERGROUND_STRUCTURES("underground_structures"),
        SURFACE_STRUCTURES("surface_structures"),
        UNDERGROUND_ORES("underground_ores"),
        UNDERGROUND_DECORATION("underground_decoration"),
        VEGETAL_DECORATION("vegetal_decoration"),
        TOP_LAYER_MODIFICATION("top_layer_modification");

        private static final Map<String, GenerationStep.Decoration> f_1975194 = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Decoration::m_8873590, decoration -> (GenerationStep.Decoration)decoration));
        private final String f_4132964;

        Decoration(String string) {
            this.f_4132964 = string;
        }

        public String m_8873590() {
            return this.f_4132964;
        }
    }
}

