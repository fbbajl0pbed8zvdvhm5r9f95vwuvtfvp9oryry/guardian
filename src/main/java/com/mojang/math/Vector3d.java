package com.mojang.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Vector3d {
    /**
     * The X coordinate
     */
    public double x;
    /**
     * The Y coordinate
     */
    public double y;
    /**
     * The Z coordinate
     */
    public double z;

    public Vector3d(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}

