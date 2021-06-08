package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityDimensions {
    public final float width;
    public final float height;
    public final boolean fixed;

    public EntityDimensions(float f, float g, boolean bl) {
        this.width = f;
        this.height = g;
        this.fixed = bl;
    }

    public AABB makeBoundingBox(Vec3 vec3) {
        return this.makeBoundingBox(vec3.x, vec3.y, vec3.z);
    }

    public AABB makeBoundingBox(double d, double e, double f) {
        float g = this.width / 2.0F;
        float h = this.height;
        return new AABB(d - g, e, f - g, d + g, e + h, f + g);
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

