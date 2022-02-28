package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityDimensions {
    public final float width;
    public final float height;
    public final boolean fixed;

    public EntityDimensions(float width, float height, boolean fixed) {
        this.width = width;
        this.height = height;
        this.fixed = fixed;
    }

    public AABB makeBoundingBox(Vec3 pos) {
        return this.makeBoundingBox(pos.x, pos.y, pos.z);
    }

    public AABB makeBoundingBox(double x, double y, double z) {
        float f = this.width / 2.0F;
        float g = this.height;
        return new AABB(x - f, y, z - f, x + f, y + g, z + f);
    }

    public EntityDimensions scale(float factor) {
        return this.scale(factor, factor);
    }

    public EntityDimensions scale(float widthFactor, float heightFactor) {
        return !this.fixed && (widthFactor != 1.0F || heightFactor != 1.0F) ? scalable(this.width * widthFactor, this.height * heightFactor) : this;
    }

    public static EntityDimensions scalable(float width, float height) {
        return new EntityDimensions(width, height, false);
    }

    public static EntityDimensions fixed(float width, float height) {
        return new EntityDimensions(width, height, true);
    }

    @Override
    public String toString() {
        return "EntityDimensions w=" + this.width + ", h=" + this.height + ", fixed=" + this.fixed;
    }
}

