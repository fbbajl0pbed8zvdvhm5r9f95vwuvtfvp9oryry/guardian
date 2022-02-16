package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.blending.Blender;

public interface DensityFunction {
    double compute(FunctionContext var1);

    void fillArray(double[] var1, ContextProvider var2);

    DensityFunction mapAll(Visitor var1);

    double minValue();

    double maxValue();

    default DensityFunction clamp(double d, double e) {
        return new DensityFunctions.Clamp(this, d, e);
    }

    default DensityFunction abs() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.ABS);
    }

    default DensityFunction square() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUARE);
    }

    default DensityFunction cube() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.CUBE);
    }

    default DensityFunction halfNegative() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.HALF_NEGATIVE);
    }

    default DensityFunction quarterNegative() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.QUARTER_NEGATIVE);
    }

    default DensityFunction squeeze() {
        return DensityFunctions.map(this, DensityFunctions.Mapped.Type.SQUEEZE);
    }

    public static record SinglePointContext(int blockX, int blockY, int blockZ) implements FunctionContext {
        public SinglePointContext(int i, int j, int k) {
            this.blockX = i;
            this.blockY = j;
            this.blockZ = k;
        }

        public int blockX() {
            return this.blockX;
        }

        public int blockY() {
            return this.blockY;
        }

        public int blockZ() {
            return this.blockZ;
        }
    }

    public interface FunctionContext {
        int blockX();

        int blockY();

        int blockZ();

        default Blender getBlender() {
            return Blender.empty();
        }
    }

    public interface SimpleFunction extends DensityFunction {
        default void fillArray(double[] ds, ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(ds, this);
        }

        default DensityFunction mapAll(Visitor visitor) {
            return (DensityFunction)visitor.apply(this);
        }
    }

    public interface Visitor extends Function<DensityFunction, DensityFunction> {
    }

    public interface ContextProvider {
        FunctionContext forIndex(int var1);

        void fillAllDirectly(double[] var1, DensityFunction var2);
    }
}

