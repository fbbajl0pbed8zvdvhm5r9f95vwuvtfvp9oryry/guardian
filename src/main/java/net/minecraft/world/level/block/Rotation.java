package net.minecraft.world.level.block;

import com.google.common.collect.Lists;
import com.mojang.math.OctahedralGroup;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.Util;
import net.minecraft.core.Direction;

public enum Rotation {
    NONE(OctahedralGroup.IDENTITY),
    CLOCKWISE_90(OctahedralGroup.ROT_90_Y_NEG),
    CLOCKWISE_180(OctahedralGroup.ROT_180_FACE_XZ),
    COUNTERCLOCKWISE_90(OctahedralGroup.ROT_90_Y_POS);

    private final OctahedralGroup rotation;

    Rotation(OctahedralGroup octahedralGroup) {
        this.rotation = octahedralGroup;
    }

    public Rotation getRotated(Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180:
                switch (this) {
                    case NONE:
                        return CLOCKWISE_180;
                    case CLOCKWISE_90:
                        return COUNTERCLOCKWISE_90;
                    case CLOCKWISE_180:
                        return NONE;
                    case COUNTERCLOCKWISE_90:
                        return CLOCKWISE_90;
                }
            case COUNTERCLOCKWISE_90:
                switch (this) {
                    case NONE:
                        return COUNTERCLOCKWISE_90;
                    case CLOCKWISE_90:
                        return NONE;
                    case CLOCKWISE_180:
                        return CLOCKWISE_90;
                    case COUNTERCLOCKWISE_90:
                        return CLOCKWISE_180;
                }
            case CLOCKWISE_90:
                switch (this) {
                    case NONE:
                        return CLOCKWISE_90;
                    case CLOCKWISE_90:
                        return CLOCKWISE_180;
                    case CLOCKWISE_180:
                        return COUNTERCLOCKWISE_90;
                    case COUNTERCLOCKWISE_90:
                        return NONE;
                }
            default:
                return this;
        }
    }

    public OctahedralGroup rotation() {
        return this.rotation;
    }

    public Direction rotate(Direction facing) {
        if (facing.getAxis() == Direction.Axis.Y) {
            return facing;
        }

        switch (this) {
            case CLOCKWISE_90:
                return facing.getClockWise();
            case CLOCKWISE_180:
                return facing.getOpposite();
            case COUNTERCLOCKWISE_90:
                return facing.getCounterClockWise();
            default:
                return facing;
        }
    }

    public int rotate(int rotation, int positionCount) {
        switch (this) {
            case CLOCKWISE_90:
                return (rotation + positionCount / 4) % positionCount;
            case CLOCKWISE_180:
                return (rotation + positionCount / 2) % positionCount;
            case COUNTERCLOCKWISE_90:
                return (rotation + positionCount * 3 / 4) % positionCount;
            default:
                return rotation;
        }
    }

    /**
     * Chooses a random rotation from {@link Rotation}.
     */
    public static Rotation getRandom(Random random) {
        return Util.getRandom(values(), random);
    }

    /**
     * Generates a shuffled list with all rotations.
     */
    public static List<Rotation> getShuffled(Random random) {
        List<Rotation> list = Lists.newArrayList(values());
        Collections.shuffle(list, random);
        return list;
    }
}

