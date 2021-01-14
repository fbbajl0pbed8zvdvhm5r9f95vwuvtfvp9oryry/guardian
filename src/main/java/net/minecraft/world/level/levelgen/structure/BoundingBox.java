package net.minecraft.world.level.levelgen.structure;

import com.google.common.base.MoreObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.IntArrayTag;

/**
 * A simple three dimensional mutable integer bounding box.
 * Note that this box is both mutable, and has an implementation of {@code hashCode()} and {@code equals()}.
 * This can be used as {@code HashMap} keys for example, if the user can ensure the instances themselves are not modified.
 */
public class BoundingBox {
    public int x0;
    public int y0;
    public int z0;
    public int x1;
    public int y1;
    public int z1;

    public BoundingBox() {
    }

    public BoundingBox(int[] is) {
        if (is.length == 6) {
            this.x0 = is[0];
            this.y0 = is[1];
            this.z0 = is[2];
            this.x1 = is[3];
            this.y1 = is[4];
            this.z1 = is[5];
        }
    }

    public static BoundingBox getUnknownBox() {
        return new BoundingBox(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    public static BoundingBox infinite() {
        return new BoundingBox(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Create a bounding box with the specified dimensions and rotate it. Used to project a possible new component Bounding Box - to check if it would cut anything already spawned.
     */
    public static BoundingBox orientBox(
        int structureMinX, int structureMinY, int structureMinZ, int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, Direction facing
    ) {
        switch (facing) {
            case NORTH:
                return new BoundingBox(
                    structureMinX + xMin,
                    structureMinY + yMin,
                    structureMinZ - zMax + 1 + zMin,
                    structureMinX + xMax - 1 + xMin,
                    structureMinY + yMax - 1 + yMin,
                    structureMinZ + zMin
                );
            case SOUTH:
                return new BoundingBox(
                    structureMinX + xMin,
                    structureMinY + yMin,
                    structureMinZ + zMin,
                    structureMinX + xMax - 1 + xMin,
                    structureMinY + yMax - 1 + yMin,
                    structureMinZ + zMax - 1 + zMin
                );
            case WEST:
                return new BoundingBox(
                    structureMinX - zMax + 1 + zMin,
                    structureMinY + yMin,
                    structureMinZ + xMin,
                    structureMinX + zMin,
                    structureMinY + yMax - 1 + yMin,
                    structureMinZ + xMax - 1 + xMin
                );
            case EAST:
                return new BoundingBox(
                    structureMinX + zMin,
                    structureMinY + yMin,
                    structureMinZ + xMin,
                    structureMinX + zMax - 1 + zMin,
                    structureMinY + yMax - 1 + yMin,
                    structureMinZ + xMax - 1 + xMin
                );
            default:
                return new BoundingBox(
                    structureMinX + xMin,
                    structureMinY + yMin,
                    structureMinZ + zMin,
                    structureMinX + xMax - 1 + xMin,
                    structureMinY + yMax - 1 + yMin,
                    structureMinZ + zMax - 1 + zMin
                );
        }
    }

    public static BoundingBox createProper(int i, int j, int k, int l, int m, int n) {
        return new BoundingBox(Math.min(i, l), Math.min(j, m), Math.min(k, n), Math.max(i, l), Math.max(j, m), Math.max(k, n));
    }

    public BoundingBox(BoundingBox boundingBox) {
        this.x0 = boundingBox.x0;
        this.y0 = boundingBox.y0;
        this.z0 = boundingBox.z0;
        this.x1 = boundingBox.x1;
        this.y1 = boundingBox.y1;
        this.z1 = boundingBox.z1;
    }

    public BoundingBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.x0 = minX;
        this.y0 = minY;
        this.z0 = minZ;
        this.x1 = maxX;
        this.y1 = maxY;
        this.z1 = maxZ;
    }

    public BoundingBox(Vec3i vec3i, Vec3i vec3i2) {
        this.x0 = Math.min(vec3i.getX(), vec3i2.getX());
        this.y0 = Math.min(vec3i.getY(), vec3i2.getY());
        this.z0 = Math.min(vec3i.getZ(), vec3i2.getZ());
        this.x1 = Math.max(vec3i.getX(), vec3i2.getX());
        this.y1 = Math.max(vec3i.getY(), vec3i2.getY());
        this.z1 = Math.max(vec3i.getZ(), vec3i2.getZ());
    }

    public BoundingBox(int i, int j, int k, int l) {
        this.x0 = i;
        this.z0 = j;
        this.x1 = k;
        this.z1 = l;
        this.y0 = 1;
        this.y1 = 512;
    }

    /**
     * @return {@code true} if {@code box} intersects this box.
     */
    public boolean intersects(BoundingBox box) {
        return this.x1 >= box.x0 && this.x0 <= box.x1 && this.z1 >= box.z0 && this.z0 <= box.z1 && this.y1 >= box.y0 && this.y0 <= box.y1;
    }

    /**
     * @return {@code true} if this bounding box intersects the horizontal x/z region described by the min and max parameters.
     */
    public boolean intersects(int minX, int minZ, int maxX, int maxZ) {
        return this.x1 >= minX && this.x0 <= maxX && this.z1 >= minZ && this.z0 <= maxZ;
    }

    public void expand(BoundingBox boundingBox) {
        this.x0 = Math.min(this.x0, boundingBox.x0);
        this.y0 = Math.min(this.y0, boundingBox.y0);
        this.z0 = Math.min(this.z0, boundingBox.z0);
        this.x1 = Math.max(this.x1, boundingBox.x1);
        this.y1 = Math.max(this.y1, boundingBox.y1);
        this.z1 = Math.max(this.z1, boundingBox.z1);
    }

    public void move(int i, int j, int k) {
        this.x0 += i;
        this.y0 += j;
        this.z0 += k;
        this.x1 += i;
        this.y1 += j;
        this.z1 += k;
    }

    /**
     * @return A new bounding box equal to this box, translated by the given coordinates.
     */
    public BoundingBox moved(int x, int y, int z) {
        return new BoundingBox(this.x0 + x, this.y0 + y, this.z0 + z, this.x1 + x, this.y1 + y, this.z1 + z);
    }

    public void move(Vec3i vec3i) {
        this.move(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    /**
     * @return {@code true} if the bounding box contains the {@code vector}.
     */
    public boolean isInside(Vec3i vector) {
        return vector.getX() >= this.x0
            && vector.getX() <= this.x1
            && vector.getZ() >= this.z0
            && vector.getZ() <= this.z1
            && vector.getY() >= this.y0
            && vector.getY() <= this.y1;
    }

    /**
     * Returns a vector describing the dimensions of this bounding box.
     * Note that unlike {@code getXSpan()}, {@code getYSpan()}, and {@code getZSpan()}, the length is interpreted here as the difference in coordinates. So a box over a 1x1x1 area, which still contains a single point, will report length zero.
     */
    public Vec3i getLength() {
        return new Vec3i(this.x1 - this.x0, this.y1 - this.y0, this.z1 - this.z0);
    }

    /**
     * @return The length of this bounding box along the x axis.
     */
    public int getXSpan() {
        return this.x1 - this.x0 + 1;
    }

    /**
     * @return The length of this bounding box along the y axis.
     */
    public int getYSpan() {
        return this.y1 - this.y0 + 1;
    }

    /**
     * @return The length of this bounding box along the z axis.
     */
    public int getZSpan() {
        return this.z1 - this.z0 + 1;
    }

    public Vec3i getCenter() {
        return new BlockPos(this.x0 + (this.x1 - this.x0 + 1) / 2, this.y0 + (this.y1 - this.y0 + 1) / 2, this.z0 + (this.z1 - this.z0 + 1) / 2);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
            .add("x0", this.x0)
            .add("y0", this.y0)
            .add("z0", this.z0)
            .add("x1", this.x1)
            .add("y1", this.y1)
            .add("z1", this.z1)
            .toString();
    }

    public IntArrayTag createTag() {
        return new IntArrayTag(new int[]{this.x0, this.y0, this.z0, this.x1, this.y1, this.z1});
    }
}

