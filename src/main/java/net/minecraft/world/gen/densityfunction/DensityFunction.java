package net.minecraft.world.gen.densityfunction;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.class_6910$class_6911;
import net.minecraft.util.dynamic.RegistryElementCodec;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryEntry;
import net.minecraft.world.gen.chunk.Blender;

public interface DensityFunction {
    Codec<DensityFunction> field_37057 = DensityFunctionTypes.field_37061;
    Codec<RegistryEntry<DensityFunction>> REGISTRY_ENTRY_CODEC = RegistryElementCodec.of(Registry.DENSITY_FUNCTION_KEY, field_37057);
    Codec<DensityFunction> field_37059 = REGISTRY_ENTRY_CODEC.xmap(
        DensityFunctionTypes.RegistryEntryHolder::new,
        densityFunction -> densityFunction instanceof DensityFunctionTypes.RegistryEntryHolder registryEntryHolder
            ? registryEntryHolder.function()
            : new RegistryEntry.Direct<>(densityFunction)
    );

    double sample(DensityFunction.NoisePos pos);

    void method_40470(double[] ds, class_6910$class_6911 var2);

    DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor);

    double minValue();

    double maxValue();

    Codec<? extends DensityFunction> getCodec();

    default DensityFunction clamp(double min, double max) {
        return new DensityFunctionTypes.Clamp(this, min, max);
    }

    default DensityFunction abs() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.ABS);
    }

    default DensityFunction square() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.SQUARE);
    }

    default DensityFunction cube() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.CUBE);
    }

    default DensityFunction halfNegative() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.HALF_NEGATIVE);
    }

    default DensityFunction quarterNegative() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.QUARTER_NEGATIVE);
    }

    default DensityFunction squeeze() {
        return DensityFunctionTypes.method_40490(this, DensityFunctionTypes.class_6925.Type.SQUEEZE);
    }

    interface DensityFunctionVisitor extends Function<DensityFunction, DensityFunction> {
    }

    interface NoisePos {
        int blockX();

        int blockY();

        int blockZ();

        default Blender getBlender() {
            return Blender.getNoBlending();
        }
    }

    record UnblendedNoisePos(int blockX, int blockY, int blockZ) implements DensityFunction.NoisePos {
    }
}

