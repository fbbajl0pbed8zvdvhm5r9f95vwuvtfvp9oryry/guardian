package net.minecraft.world.gen;

public class GenerationStep {
    public enum C_28981615 {
        MAIN,
        POST_RAIN_HEIGHTMAP;
    }

    public enum Carving {
        AIR,
        LIQUID;
    }

    public enum Decoration {
        RAW_GENERATION(GenerationStep.C_28981615.MAIN),
        LOCAL_MODIFICATIONS(GenerationStep.C_28981615.MAIN),
        UNDERGROUND_STRUCTURES(GenerationStep.C_28981615.MAIN),
        SURFACE_STRUCTURES(GenerationStep.C_28981615.MAIN),
        UNDERGROUND_ORES(GenerationStep.C_28981615.MAIN),
        UNDERGROUND_DECORATION(GenerationStep.C_28981615.MAIN),
        VEGETAL_DECORATION(GenerationStep.C_28981615.MAIN),
        TOP_LAYER_MODIFICATION(GenerationStep.C_28981615.POST_RAIN_HEIGHTMAP);

        private final GenerationStep.C_28981615 f_81822532;

        Decoration(GenerationStep.C_28981615 c_28981615) {
            this.f_81822532 = c_28981615;
        }

        public GenerationStep.C_28981615 m_59977450() {
            return this.f_81822532;
        }
    }
}

