package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

public enum CaveSurface implements StringRepresentable {
    CEILING(Direction.UP, 1, "ceiling"),
    FLOOR(Direction.DOWN, -1, "floor");

    public static final Codec<CaveSurface> CODEC = StringRepresentable.fromEnum(CaveSurface::values, CaveSurface::byName);
    private final Direction direction;
    private final int y;
    private final String id;
    private static final CaveSurface[] VALUES = values();

    private CaveSurface(Direction direction, int i, String string) {
        this.direction = direction;
        this.y = i;
        this.id = string;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public int getY() {
        return this.y;
    }

    public static CaveSurface byName(String string) {
        CaveSurface[] var1 = VALUES;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            CaveSurface caveSurface = var1[var3];
            if (caveSurface.getSerializedName().equals(string)) {
                return caveSurface;
            }
        }

        throw new IllegalArgumentException("Unknown Surface type: " + string);
    }

    public String getSerializedName() {
        return this.id;
    }
}

