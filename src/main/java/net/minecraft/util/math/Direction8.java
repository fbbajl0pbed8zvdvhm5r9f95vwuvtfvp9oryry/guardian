package net.minecraft.util.math;

import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.Set;

public enum Direction8 {
    NORTH(Direction.NORTH),
    NORTH_EAST(Direction.NORTH, Direction.EAST),
    EAST(Direction.EAST),
    SOUTH_EAST(Direction.SOUTH, Direction.EAST),
    SOUTH(Direction.SOUTH),
    SOUTH_WEST(Direction.SOUTH, Direction.WEST),
    WEST(Direction.WEST),
    NORTH_WEST(Direction.NORTH, Direction.WEST);

    private static final int NORTH_WEST_MASK = 1 << NORTH_WEST.ordinal();
    private static final int WEST_MASK = 1 << WEST.ordinal();
    private static final int SOUTH_WEST_MASK = 1 << SOUTH_WEST.ordinal();
    private static final int SOUTH_MASK = 1 << SOUTH.ordinal();
    private static final int SOUTH_EAST_MASK = 1 << SOUTH_EAST.ordinal();
    private static final int EAST_MASK = 1 << EAST.ordinal();
    private static final int NORTH_EAST_MASK = 1 << NORTH_EAST.ordinal();
    private static final int NORTH_MASK = 1 << NORTH.ordinal();
    private final Set<Direction> directions;

    Direction8(Direction... directions) {
        this.directions = Sets.immutableEnumSet(Arrays.asList(directions));
    }

    public static int m_85978486(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        int i = 0;
        if (bl) {
            if (bl3) {
                i |= NORTH_WEST_MASK;
            } else if (bl4) {
                i |= SOUTH_WEST_MASK;
            } else {
                i |= WEST_MASK;
            }
        } else if (bl2) {
            if (bl3) {
                i |= NORTH_EAST_MASK;
            } else if (bl4) {
                i |= SOUTH_EAST_MASK;
            } else {
                i |= EAST_MASK;
            }
        } else if (bl3) {
            i |= NORTH_MASK;
        } else if (bl4) {
            i |= SOUTH_MASK;
        }

        if (bl3) {
            if (bl2) {
                i |= NORTH_EAST_MASK;
            } else if (bl) {
                i |= NORTH_WEST_MASK;
            } else {
                i |= NORTH_MASK;
            }
        } else if (bl4) {
            if (bl) {
                i |= SOUTH_WEST_MASK;
            } else if (bl2) {
                i |= SOUTH_EAST_MASK;
            } else {
                i |= SOUTH_MASK;
            }
        } else if (bl2) {
            i |= EAST_MASK;
        } else if (bl) {
            i |= WEST_MASK;
        }

        return i;
    }

    public Set<Direction> getDirections() {
        return this.directions;
    }
}

