package com.mojang.math;

import org.joml.Quaternionf;
import org.joml.Vector3f;

@FunctionalInterface
public interface Axis {
    Axis XN = (f) -> {
        return (new Quaternionf()).rotationX(-f);
    };
    Axis XP = (f) -> {
        return (new Quaternionf()).rotationX(f);
    };
    Axis YN = (f) -> {
        return (new Quaternionf()).rotationY(-f);
    };
    Axis YP = (f) -> {
        return (new Quaternionf()).rotationY(f);
    };
    Axis ZN = (f) -> {
        return (new Quaternionf()).rotationZ(-f);
    };
    Axis ZP = (f) -> {
        return (new Quaternionf()).rotationZ(f);
    };

    static Axis of(Vector3f vector3f) {
        return (f) -> {
            return (new Quaternionf()).rotationAxis(f, vector3f);
        };
    }

    Quaternionf rotation(float var1);

    default Quaternionf rotationDegrees(float f) {
        return this.rotation(f * 0.017453292F);
    }
}

