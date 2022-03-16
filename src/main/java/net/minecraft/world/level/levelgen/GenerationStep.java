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

    public static enum Decoration implements StringRepresentable {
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

        public static final Codec<Decoration> CODEC = StringRepresentable.fromEnum(Decoration::values, Decoration::byName);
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

        @Nullable
        public static Decoration byName(String string) {
            return (Decoration)BY_NAME.get(string);
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

