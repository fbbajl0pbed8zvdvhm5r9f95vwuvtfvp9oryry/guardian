package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.dimension.DimensionType;

public abstract class VerticalAnchor {
    public static final Codec<VerticalAnchor> CODEC;
    private static final VerticalAnchor BOTTOM;
    private static final VerticalAnchor TOP;
    private final int value;

    protected VerticalAnchor(int i) {
        this.value = i;
    }

    public static VerticalAnchor absolute(int i) {
        return new Absolute(i);
    }

    public static VerticalAnchor aboveBottom(int i) {
        return new AboveBottom(i);
    }

    public static VerticalAnchor belowTop(int i) {
        return new BelowTop(i);
    }

    public static VerticalAnchor bottom() {
        return BOTTOM;
    }

    public static VerticalAnchor top() {
        return TOP;
    }

    private static VerticalAnchor merge(Either<Absolute, Either<AboveBottom, BelowTop>> either) {
        return (VerticalAnchor)either.map(Function.identity(), (eitherx) -> {
            return (VerticalAnchor)eitherx.map(Function.identity(), Function.identity());
        });
    }

    private static Either<Absolute, Either<AboveBottom, BelowTop>> split(VerticalAnchor verticalAnchor) {
        return verticalAnchor instanceof Absolute ? Either.left((Absolute)verticalAnchor) : Either.right(verticalAnchor instanceof AboveBottom ? Either.left((AboveBottom)verticalAnchor) : Either.right((BelowTop)verticalAnchor));
    }

    protected int value() {
        return this.value;
    }

    public abstract int resolveY(WorldGenerationContext var1);

    static {
        CODEC = ExtraCodecs.xor(VerticalAnchor.Absolute.CODEC, ExtraCodecs.xor(VerticalAnchor.AboveBottom.CODEC, VerticalAnchor.BelowTop.CODEC)).xmap(VerticalAnchor::merge, VerticalAnchor::split);
        BOTTOM = aboveBottom(0);
        TOP = belowTop(0);
    }

    static final class Absolute extends VerticalAnchor {
        public static final Codec<Absolute> CODEC;

        protected Absolute(int i) {
            super(i);
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return this.value();
        }

        public String toString() {
            return this.value() + " absolute";
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("absolute").xmap(Absolute::new, VerticalAnchor::value).codec();
        }
    }

    static final class AboveBottom extends VerticalAnchor {
        public static final Codec<AboveBottom> CODEC;

        protected AboveBottom(int i) {
            super(i);
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return worldGenerationContext.getMinGenY() + this.value();
        }

        public String toString() {
            return this.value() + " above bottom";
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("above_bottom").xmap(AboveBottom::new, VerticalAnchor::value).codec();
        }
    }

    private static final class BelowTop extends VerticalAnchor {
        public static final Codec<BelowTop> CODEC;

        protected BelowTop(int i) {
            super(i);
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return worldGenerationContext.getGenDepth() - 1 + worldGenerationContext.getMinGenY() - this.value();
        }

        public String toString() {
            return this.value() + " below top";
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("below_top").xmap(BelowTop::new, VerticalAnchor::value).codec();
        }
    }
}

