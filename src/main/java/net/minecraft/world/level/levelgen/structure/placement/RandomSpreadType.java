package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.RandomSource;

public enum RandomSpreadType implements StringRepresentable {
    LINEAR("linear"),
    TRIANGULAR("triangular");

    public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(RandomSpreadType::values);
    private final String id;

    private RandomSpreadType(String string) {
        this.id = string;
    }

    public String getSerializedName() {
        return this.id;
    }

    public int evaluate(RandomSource randomSource, int i) {
        int var10000;
        switch (this) {
            case LINEAR:
                var10000 = randomSource.nextInt(i);
                break;
            case TRIANGULAR:
                var10000 = (randomSource.nextInt(i) + randomSource.nextInt(i)) / 2;
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }
}

