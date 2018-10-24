package net.minecraft.world.gen;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class GenerationStep {
    public enum Carving {
        AIR("air"),
        LIQUID("liquid");

        private static final Map<String, GenerationStep.Carving> f_18866726 = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Carving::m_17544543, carving -> (GenerationStep.Carving)carving));
        private final String f_19787848;

        Carving(String string) {
            this.f_19787848 = string;
        }

        public String m_17544543() {
            return this.f_19787848;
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

        private static final Map<String, GenerationStep.Decoration> f_96250973 = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Decoration::m_38479843, decoration -> (GenerationStep.Decoration)decoration));
        private final String f_02390318;

        Decoration(String string) {
            this.f_02390318 = string;
        }

        public String m_38479843() {
            return this.f_02390318;
        }
    }
}

