package net.minecraft.world.gen;

public class GenerationStep {
    public enum C_0732163 {
        f_1255508,
        f_0639201;
    }

    public enum Carving {
        AIR,
        LIQUID;
    }

    public enum Decoration {
        RAW_GENERATION(GenerationStep.C_0732163.f_1255508),
        LOCAL_MODIFICATIONS(GenerationStep.C_0732163.f_1255508),
        UNDERGROUND_STRUCTURES(GenerationStep.C_0732163.f_1255508),
        SURFACE_STRUCTURES(GenerationStep.C_0732163.f_1255508),
        UNDERGROUND_ORES(GenerationStep.C_0732163.f_1255508),
        UNDERGROUND_DECORATION(GenerationStep.C_0732163.f_1255508),
        VEGETAL_DECORATION(GenerationStep.C_0732163.f_1255508),
        TOP_LAYER_MODIFICATION(GenerationStep.C_0732163.f_0639201);

        private final GenerationStep.C_0732163 f_8679017;

        Decoration(GenerationStep.C_0732163 c_0732163) {
            this.f_8679017 = c_0732163;
        }

        public GenerationStep.C_0732163 m_5828104() {
            return this.f_8679017;
        }
    }
}

