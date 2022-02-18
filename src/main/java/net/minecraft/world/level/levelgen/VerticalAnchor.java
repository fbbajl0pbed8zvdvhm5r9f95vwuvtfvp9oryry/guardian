package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.dimension.DimensionType;

public interface VerticalAnchor {
    Codec<VerticalAnchor> CODEC = ExtraCodecs.xor(VerticalAnchor.Absolute.CODEC, ExtraCodecs.xor(VerticalAnchor.AboveBottom.CODEC, VerticalAnchor.BelowTop.CODEC)).xmap(VerticalAnchor::merge, VerticalAnchor::split);
    VerticalAnchor BOTTOM = aboveBottom(0);
    VerticalAnchor TOP = belowTop(0);

    static VerticalAnchor absolute(int i) {
        return new Absolute(i);
    }

    static VerticalAnchor aboveBottom(int i) {
        return new AboveBottom(i);
    }

    static VerticalAnchor belowTop(int i) {
        return new BelowTop(i);
    }

    static VerticalAnchor bottom() {
        return BOTTOM;
    }

    static VerticalAnchor top() {
        return TOP;
    }

    private static VerticalAnchor merge(Either<Absolute, Either<AboveBottom, BelowTop>> either) {
        return (VerticalAnchor)either.map(Function.identity(), (eitherx) -> {
            return (Record)eitherx.map(Function.identity(), Function.identity());
        });
    }

    private static Either<Absolute, Either<AboveBottom, BelowTop>> split(VerticalAnchor verticalAnchor) {
        return verticalAnchor instanceof Absolute ? Either.left((Absolute)verticalAnchor) : Either.right(verticalAnchor instanceof AboveBottom ? Either.left((AboveBottom)verticalAnchor) : Either.right((BelowTop)verticalAnchor));
    }

    int resolveY(WorldGenerationContext var1);

    public static record Absolute(int y) implements VerticalAnchor {
        public static final Codec<Absolute> CODEC;

        public Absolute(int i) {
            this.y = i;
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return this.y;
        }

        public String toString() {
            return this.y + " absolute";
        }

        public int y() {
            return this.y;
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("absolute").xmap(Absolute::new, Absolute::y).codec();
        }
    }

    public static record AboveBottom(int offset) implements VerticalAnchor {
        public static final Codec<AboveBottom> CODEC;

        public AboveBottom(int i) {
            this.offset = i;
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return worldGenerationContext.getMinGenY() + this.offset;
        }

        public String toString() {
            return this.offset + " above bottom";
        }

        public int offset() {
            return this.offset;
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("above_bottom").xmap(AboveBottom::new, AboveBottom::offset).codec();
        }
    }

    public static record BelowTop(int offset) implements VerticalAnchor {
        public static final Codec<BelowTop> CODEC;

        public BelowTop(int i) {
            this.offset = i;
        }

        public int resolveY(WorldGenerationContext worldGenerationContext) {
            return worldGenerationContext.getGenDepth() - 1 + worldGenerationContext.getMinGenY() - this.offset;
        }

        public String toString() {
            return this.offset + " below top";
        }

        public int offset() {
            return this.offset;
        }

        static {
            CODEC = Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("below_top").xmap(BelowTop::new, BelowTop::offset).codec();
        }
    }
}

