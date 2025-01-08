package net.minecraft.util.math;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.util.Util;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.slf4j.Logger;

public class AffineTransformations {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<Direction, AffineTransformation> DIRECTION_ROTATIONS = Maps.newEnumMap(
        Map.of(
            Direction.SOUTH,
            AffineTransformation.identity(),
            Direction.EAST,
            new AffineTransformation(null, new Quaternionf().rotateY((float) (Math.PI / 2)), null, null),
            Direction.WEST,
            new AffineTransformation(null, new Quaternionf().rotateY((float) (-Math.PI / 2)), null, null),
            Direction.NORTH,
            new AffineTransformation(null, new Quaternionf().rotateY((float) Math.PI), null, null),
            Direction.UP,
            new AffineTransformation(null, new Quaternionf().rotateX((float) (-Math.PI / 2)), null, null),
            Direction.DOWN,
            new AffineTransformation(null, new Quaternionf().rotateX((float) (Math.PI / 2)), null, null)
        )
    );
    private static final Map<Direction, AffineTransformation> INVERTED_DIRECTION_ROTATIONS = Maps.newEnumMap(
        Util.transformMapValues(DIRECTION_ROTATIONS, AffineTransformation::invert)
    );

    public static AffineTransformation setupUvLock(AffineTransformation transformation) {
        Matrix4f matrix4f = new Matrix4f().translation(0.5F, 0.5F, 0.5F);
        matrix4f.mul(transformation.getMatrix());
        matrix4f.translate(-0.5F, -0.5F, -0.5F);
        return new AffineTransformation(matrix4f);
    }

    public static AffineTransformation method_35829(AffineTransformation transformation) {
        Matrix4f matrix4f = new Matrix4f().translation(-0.5F, -0.5F, -0.5F);
        matrix4f.mul(transformation.getMatrix());
        matrix4f.translate(0.5F, 0.5F, 0.5F);
        return new AffineTransformation(matrix4f);
    }

    public static AffineTransformation uvLock(AffineTransformation transformation, Direction dir) {
        Direction direction = Direction.transform(transformation.getMatrix(), dir);
        AffineTransformation affineTransformation = transformation.invert();
        if (affineTransformation == null) {
            LOGGER.debug("Failed to invert transformation {}", transformation);
            return AffineTransformation.identity();
        } else {
            AffineTransformation affineTransformation2 = INVERTED_DIRECTION_ROTATIONS.get(dir)
                .multiply(affineTransformation)
                .multiply(DIRECTION_ROTATIONS.get(direction));
            return setupUvLock(affineTransformation2);
        }
    }
}

