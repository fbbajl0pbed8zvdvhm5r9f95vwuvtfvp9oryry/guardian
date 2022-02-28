package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.RandomSource;

public enum RandomSpreadType implements StringRepresentable {
    LINEAR("linear"),
    TRIANGULAR("triangular");

    private static final RandomSpreadType[] VALUES = values();
    public static final Codec<RandomSpreadType> CODEC = StringRepresentable.fromEnum(() -> VALUES, RandomSpreadType::byName);
    private final String id;

    RandomSpreadType(String id) {
        this.id = id;
    }

    public static RandomSpreadType byName(String name) {
        for (RandomSpreadType randomSpreadType : VALUES) {
            if (randomSpreadType.getSerializedName().equals(name)) {
                return randomSpreadType;
            }
        }

        throw new IllegalArgumentException("Unknown Random Spread type: " + name);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }

    public int evaluate(RandomSource random, int i) {
        return switch (this) {
            case LINEAR -> random.nextInt(i);
            case TRIANGULAR -> (random.nextInt(i) + random.nextInt(i)) / 2;
        };
    }
}

