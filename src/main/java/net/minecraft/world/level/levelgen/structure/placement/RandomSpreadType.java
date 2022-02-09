package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.RandomSource;

public enum RandomSpreadType implements StringRepresentable {
    LINEAR("linear"),
    TRIANGULAR("triangular");

    private static final RandomSpreadType[] VALUES = values();
    public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(() -> {
        return VALUES;
    }, RandomSpreadType::byName);
    private final String id;

    private RandomSpreadType(String string) {
        this.id = string;
    }

    public static RandomSpreadType byName(String string) {
        RandomSpreadType[] var1 = VALUES;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            RandomSpreadType randomSpreadType = var1[var3];
            if (randomSpreadType.getSerializedName().equals(string)) {
                return randomSpreadType;
            }
        }

        throw new IllegalArgumentException("Unknown Random Spread type: " + string);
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

