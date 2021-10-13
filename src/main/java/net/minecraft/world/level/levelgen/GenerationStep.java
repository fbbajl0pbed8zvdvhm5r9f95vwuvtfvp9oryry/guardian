package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.StringRepresentable;

public class GenerationStep {
    public static enum Carving implements StringRepresentable {
        AIR("air"),
        LIQUID("liquid");

        public static final Codec<Carving> CODEC = StringRepresentable.fromEnum(Carving::values, Carving::byName);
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

        @Nullable
        public static Carving byName(String string) {
            return (Carving)BY_NAME.get(string);
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    public static enum Decoration {
        RAW_GENERATION,
        LAKES,
        LOCAL_MODIFICATIONS,
        UNDERGROUND_STRUCTURES,
        SURFACE_STRUCTURES,
        STRONGHOLDS,
        UNDERGROUND_ORES,
        UNDERGROUND_DECORATION,
        FLUID_SPRINGS,
        VEGETAL_DECORATION,
        TOP_LAYER_MODIFICATION;
    }
}

