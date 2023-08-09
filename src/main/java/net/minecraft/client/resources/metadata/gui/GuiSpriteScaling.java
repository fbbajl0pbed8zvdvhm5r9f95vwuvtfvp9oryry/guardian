package net.minecraft.client.resources.metadata.gui;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

@Environment(EnvType.CLIENT)
public interface GuiSpriteScaling {
    Codec<GuiSpriteScaling> CODEC = GuiSpriteScaling.Type.CODEC.dispatch(GuiSpriteScaling::type, Type::codec);
    GuiSpriteScaling DEFAULT = new Stretch();

    Type type();

    @Environment(EnvType.CLIENT)
    public static enum Type implements StringRepresentable {
        STRETCH("stretch", GuiSpriteScaling.Stretch.CODEC),
        TILE("tile", GuiSpriteScaling.Tile.CODEC),
        NINE_SLICE("nine_slice", GuiSpriteScaling.NineSlice.CODEC);

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        private final String key;
        private final Codec<? extends GuiSpriteScaling> codec;

        private Type(String string, Codec codec) {
            this.key = string;
            this.codec = codec;
        }

        public String getSerializedName() {
            return this.key;
        }

        public Codec<? extends GuiSpriteScaling> codec() {
            return this.codec;
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class Stretch extends Record implements GuiSpriteScaling {
        public static final Codec<Stretch> CODEC = Codec.unit(Stretch::new);

        public Type type() {
            return GuiSpriteScaling.Type.STRETCH;
        }

        public final String toString() {
            return this.toString<invokedynamic>(this);
        }

        public final int hashCode() {
            return this.hashCode<invokedynamic>(this);
        }

        public final boolean equals(Object object) {
            return this.equals<invokedynamic>(this, object);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record NineSlice(int width, int height, Border border) implements GuiSpriteScaling {
        public static final Codec<NineSlice> CODEC = ExtraCodecs.validate(RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(NineSlice::width), ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(NineSlice::height), GuiSpriteScaling.NineSlice.Border.CODEC.fieldOf("border").forGetter(NineSlice::border)).apply(instance, (Function3)(NineSlice::new));
        }), NineSlice::validate);

        public NineSlice(int i, int j, Border border) {
            this.width = i;
            this.height = j;
            this.border = border;
        }

        private static DataResult<NineSlice> validate(NineSlice nineSlice) {
            Border border = nineSlice.border();
            if (border.left() + border.right() >= nineSlice.width()) {
                return DataResult.error(() -> {
                    int var10000 = border.left();
                    return "Nine-sliced texture has no horizontal center slice: " + var10000 + " + " + border.right() + " >= " + nineSlice.width();
                });
            } else {
                return border.top() + border.bottom() >= nineSlice.height() ? DataResult.error(() -> {
                    int var10000 = border.top();
                    return "Nine-sliced texture has no vertical center slice: " + var10000 + " + " + border.bottom() + " >= " + nineSlice.height();
                }) : DataResult.success(nineSlice);
            }
        }

        public Type type() {
            return GuiSpriteScaling.Type.NINE_SLICE;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }

        public Border border() {
            return this.border;
        }

        @Environment(EnvType.CLIENT)
        public static record Border(int left, int top, int right, int bottom) {
            private static final Codec<Border> VALUE_CODEC;
            private static final Codec<Border> RECORD_CODEC;
            static final Codec<Border> CODEC;

            public Border(int i, int j, int k, int l) {
                this.left = i;
                this.top = j;
                this.right = k;
                this.bottom = l;
            }

            private OptionalInt unpackValue() {
                return this.left() == this.top() && this.top() == this.right() && this.right() == this.bottom() ? OptionalInt.of(this.left()) : OptionalInt.empty();
            }

            public int left() {
                return this.left;
            }

            public int top() {
                return this.top;
            }

            public int right() {
                return this.right;
            }

            public int bottom() {
                return this.bottom;
            }

            static {
                VALUE_CODEC = ExtraCodecs.POSITIVE_INT.flatComapMap((integer) -> {
                    return new Border(integer, integer, integer, integer);
                }, (border) -> {
                    OptionalInt optionalInt = border.unpackValue();
                    return optionalInt.isPresent() ? DataResult.success(optionalInt.getAsInt()) : DataResult.error(() -> {
                        return "Border has different side sizes";
                    });
                });
                RECORD_CODEC = RecordCodecBuilder.create((instance) -> {
                    return instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("left").forGetter(Border::left), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("top").forGetter(Border::top), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("right").forGetter(Border::right), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("bottom").forGetter(Border::bottom)).apply(instance, (Function4)(Border::new));
                });
                CODEC = Codec.either(VALUE_CODEC, RECORD_CODEC).xmap((either) -> {
                    return (Border)either.map(Function.identity(), Function.identity());
                }, (border) -> {
                    return border.unpackValue().isPresent() ? Either.left(border) : Either.right(border);
                });
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Tile(int width, int height) implements GuiSpriteScaling {
        public static final Codec<Tile> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(Tile::width), ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(Tile::height)).apply(instance, (BiFunction)(Tile::new));
        });

        public Tile(int i, int j) {
            this.width = i;
            this.height = j;
        }

        public Type type() {
            return GuiSpriteScaling.Type.TILE;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }
    }
}

