package net.minecraft.world.gen.noise;

import com.mojang.serialization.Codec;
import net.minecraft.class_6910$class_6911;
import net.minecraft.class_6910$class_6915;
import net.minecraft.class_6916;
import net.minecraft.util.dynamic.RegistryElementCodec;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryEntry;
import net.minecraft.world.gen.chunk.Blender;

public interface NoiseType {
    Codec<NoiseType> field_37057 = class_6916.field_37061;
    Codec<RegistryEntry<NoiseType>> field_37058 = RegistryElementCodec.of(Registry.DENSITY_FUNCTION_WORLDGEN, field_37057);
    Codec<NoiseType> field_37059 = field_37058.xmap(
        class_6916.class_7051::new, noiseType -> noiseType instanceof class_6916.class_7051 record ? record.function() : new RegistryEntry.Direct<>(noiseType)
    );

    double sample(NoiseType.NoisePos pos);

    void method_40470(double[] ds, class_6910$class_6911 var2);

    NoiseType method_40469(class_6910$class_6915 function);

    double minValue();

    double maxValue();

    Codec<? extends NoiseType> method_41062();

    default NoiseType method_40468(double d, double e) {
        return new class_6916.class_6922(this, d, e);
    }

    default NoiseType method_40471() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.ABS);
    }

    default NoiseType method_40472() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.SQUARE);
    }

    default NoiseType method_40473() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.CUBE);
    }

    default NoiseType method_40474() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.HALF_NEGATIVE);
    }

    default NoiseType method_40475() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.QUARTER_NEGATIVE);
    }

    default NoiseType method_40476() {
        return class_6916.method_40490(this, class_6916.class_6925.class_6926.SQUEEZE);
    }

    interface NoisePos {
        int blockX();

        int blockY();

        int blockZ();

        default Blender getBlender() {
            return Blender.getNoBlending();
        }
    }

    record UnblendedNoisePos(int blockX, int blockY, int blockZ) implements NoiseType.NoisePos {
    }
}

