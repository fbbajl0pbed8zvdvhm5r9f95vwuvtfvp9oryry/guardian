package net.minecraft.world.gen;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.StringIdentifiable;

public class GenerationStep {
    public enum Carver implements StringIdentifiable {
        AIR("air"),
        LIQUID("liquid");

        public static final Codec<GenerationStep.Carver> field_24770 = StringIdentifiable.createCodec(
            GenerationStep.Carver::values, GenerationStep.Carver::method_28546
        );
        private static final Map<String, GenerationStep.Carver> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(GenerationStep.Carver::getName, carver -> (GenerationStep.Carver)carver));
        private final String name;

        Carver(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Nullable
        public static GenerationStep.Carver method_28546(String string) {
            return BY_NAME.get(string);
        }

        @Override
        public String asString() {
            return this.name;
        }
    }

    public enum Feature {
        RAW_GENERATION,
        LAKES,
        LOCAL_MODIFICATIONS,
        UNDERGROUND_STRUCTURES,
        SURFACE_STRUCTURES,
        STRONGHOLDS,
        UNDERGROUND_ORES,
        UNDERGROUND_DECORATION,
        VEGETAL_DECORATION,
        TOP_LAYER_MODIFICATION;
    }
}

