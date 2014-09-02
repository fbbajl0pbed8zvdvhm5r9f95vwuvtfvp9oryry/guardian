package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2401;
import net.minecraft.class_2402;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum CubeFace {
    DOWN(
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10686, null),
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10686, null)
    ),
    UP(
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10689, null),
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10689, null)
    ),
    NORTH(
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10689, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10689, null)
    ),
    SOUTH(
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10686, null),
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10686, null)
    ),
    WEST(
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10689, null),
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10691, class_2401.field_10690, class_2401.field_10686, null),
        new class_2402(class_2401.field_10691, class_2401.field_10687, class_2401.field_10686, null)
    ),
    EAST(
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10686, null),
        new class_2402(class_2401.field_10688, class_2401.field_10690, class_2401.field_10689, null),
        new class_2402(class_2401.field_10688, class_2401.field_10687, class_2401.field_10689, null)
    );

    private static final CubeFace[] ALL = new CubeFace[6];
    private final class_2402[] field_10684;

    public static CubeFace getFace(Direction var0) {
        return ALL[var0.getId()];
    }

    CubeFace(class_2402... var3) {
        this.field_10684 = var3;
    }

    public class_2402 method_9773(int var1) {
        return this.field_10684[var1];
    }

    static {
        ALL[class_2401.field_10690] = DOWN;
        ALL[class_2401.field_10687] = UP;
        ALL[class_2401.field_10689] = NORTH;
        ALL[class_2401.field_10686] = SOUTH;
        ALL[class_2401.field_10691] = WEST;
        ALL[class_2401.field_10688] = EAST;
    }
}

