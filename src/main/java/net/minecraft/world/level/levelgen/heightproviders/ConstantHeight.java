package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

public class ConstantHeight extends HeightProvider {
    public static final ConstantHeight ZERO = new ConstantHeight(VerticalAnchor.absolute(0));
    public static final Codec<ConstantHeight> CODEC;
    private final VerticalAnchor value;

    public static ConstantHeight of(VerticalAnchor verticalAnchor) {
        return new ConstantHeight(verticalAnchor);
    }

    private ConstantHeight(VerticalAnchor verticalAnchor) {
        this.value = verticalAnchor;
    }

    public VerticalAnchor getValue() {
        return this.value;
    }

    public int sample(RandomSource randomSource, WorldGenerationContext worldGenerationContext) {
        return this.value.resolveY(worldGenerationContext);
    }

    public HeightProviderType<?> getType() {
        return HeightProviderType.CONSTANT;
    }

    public String toString() {
        return this.value.toString();
    }

    static {
        CODEC = Codec.either(VerticalAnchor.CODEC, RecordCodecBuilder.create((instance) -> {
            return instance.group(VerticalAnchor.CODEC.fieldOf("value").forGetter((constantHeight) -> {
                return constantHeight.value;
            })).apply(instance, (Function)(ConstantHeight::new));
        })).xmap((either) -> {
            return (ConstantHeight)either.map(ConstantHeight::of, (constantHeight) -> {
                return constantHeight;
            });
        }, (constantHeight) -> {
            return Either.left(constantHeight.value);
        });
    }
}

