package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public interface DensityFunction {
    Codec<DensityFunction> DIRECT_CODEC = DensityFunctions.DIRECT_CODEC;
    Codec<Holder<DensityFunction>> CODEC = RegistryFileCodec.create(Registries.DENSITY_FUNCTION, DIRECT_CODEC);
    Codec<DensityFunction> HOLDER_HELPER_CODEC = CODEC.xmap(DensityFunctions.HolderHolder::new, (densityFunction) -> {
        if (densityFunction instanceof DensityFunctions.HolderHolder holderHolder) {
            return holderHolder.function();
        } else {
            return new Holder.Direct(densityFunction);
        }
    });

    double compute(FunctionContext var1);

    void fillArray(double[] var1, ContextProvider var2);

    DensityFunction mapAll(Visitor var1);

    double minValue();

    double maxValue();

    KeyDispatchDataCodec<? extends DensityFunction> codec();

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
            return visitor.apply(this);
        }
    }

    public interface Visitor {
        DensityFunction apply(DensityFunction var1);

        default NoiseHolder visitNoise(NoiseHolder noiseHolder) {
            return noiseHolder;
        }
    }

    public static record NoiseHolder(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise noise) {
        public static final Codec<NoiseHolder> CODEC;

        public NoiseHolder(Holder<NormalNoise.NoiseParameters> holder) {
            this(holder, (NormalNoise)null);
        }

        public NoiseHolder(Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise) {
            this.noiseData = holder;
            this.noise = normalNoise;
        }

        public double getValue(double d, double e, double f) {
            return this.noise == null ? 0.0 : this.noise.getValue(d, e, f);
        }

        public double maxValue() {
            return this.noise == null ? 2.0 : this.noise.maxValue();
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise noise() {
            return this.noise;
        }

        static {
            CODEC = NormalNoise.NoiseParameters.CODEC.xmap((holder) -> {
                return new NoiseHolder(holder, (NormalNoise)null);
            }, NoiseHolder::noiseData);
        }
    }

    public interface ContextProvider {
        FunctionContext forIndex(int var1);

        void fillAllDirectly(double[] var1, DensityFunction var2);
    }
}

