package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

public class BlockPos extends Vec3i {
    public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);
    private static final int OFFSET_X = 1 + MathHelper.log2(MathHelper.smallestEncompassingPowerOfTwo(30000000));
    private static final int OFFSET_Z = OFFSET_X;
    private static final int OFFSET_Y = 64 - OFFSET_X - OFFSET_Z;
    private static final int SIZE_Y = 0 + OFFSET_Z;
    private static final int SIZE_X = SIZE_Y + OFFSET_Y;
    private static final long MASK_X = (1L << OFFSET_X) - 1L;
    private static final long MASK_Y = (1L << OFFSET_Y) - 1L;
    private static final long MASK_Z = (1L << OFFSET_Z) - 1L;

    public BlockPos(int var1, int var2, int var3) {
        super(var1, var2, var3);
    }

    public BlockPos(double var1, double var3, double var5) {
        super(var1, var3, var5);
    }

    public BlockPos(Entity var1) {
        this(var1.x, var1.y, var1.z);
    }

    public BlockPos(Vec3d var1) {
        this(var1.x, var1.y, var1.z);
    }

    public BlockPos(Vec3i var1) {
        this(var1.getX(), var1.getY(), var1.getZ());
    }

    public BlockPos add(double var1, double var3, double var5) {
        return new BlockPos(this.getX() + var1, this.getY() + var3, this.getZ() + var5);
    }

    public BlockPos add(int var1, int var2, int var3) {
        return new BlockPos(this.getX() + var1, this.getY() + var2, this.getZ() + var3);
    }

    public BlockPos add(Vec3i var1) {
        return new BlockPos(this.getX() + var1.getX(), this.getY() + var1.getY(), this.getZ() + var1.getZ());
    }

    @Environment(EnvType.CLIENT)
    public BlockPos subtract(Vec3i var1) {
        return new BlockPos(this.getX() - var1.getX(), this.getY() - var1.getY(), this.getZ() - var1.getZ());
    }

    public BlockPos scale(int var1) {
        return new BlockPos(this.getX() * var1, this.getY() * var1, this.getZ() * var1);
    }

    public BlockPos up() {
        return this.up(1);
    }

    public BlockPos up(int var1) {
        return this.offset(Direction.UP, var1);
    }

    public BlockPos down() {
        return this.down(1);
    }

    public BlockPos down(int var1) {
        return this.offset(Direction.DOWN, var1);
    }

    public BlockPos north() {
        return this.north(1);
    }

    public BlockPos north(int var1) {
        return this.offset(Direction.NORTH, var1);
    }

    public BlockPos south() {
        return this.south(1);
    }

    public BlockPos south(int var1) {
        return this.offset(Direction.SOUTH, var1);
    }

    public BlockPos west() {
        return this.west(1);
    }

    public BlockPos west(int var1) {
        return this.offset(Direction.WEST, var1);
    }

    public BlockPos east() {
        return this.east(1);
    }

    public BlockPos east(int var1) {
        return this.offset(Direction.EAST, var1);
    }

    public BlockPos offset(Direction var1) {
        return this.offset(var1, 1);
    }

    public BlockPos offset(Direction var1, int var2) {
        return new BlockPos(this.getX() + var1.getOffsetX() * var2, this.getY() + var1.getOffsetY() * var2, this.getZ() + var1.getOffsetZ() * var2);
    }

    public BlockPos cross(Vec3i var1) {
        return new BlockPos(
            this.getY() * var1.getZ() - this.getZ() * var1.getY(),
            this.getZ() * var1.getX() - this.getX() * var1.getZ(),
            this.getX() * var1.getY() - this.getY() * var1.getX()
        );
    }

    public long toLong() {
        return (this.getX() & MASK_X) << SIZE_X | (this.getY() & MASK_Y) << SIZE_Y | (this.getZ() & MASK_Z) << 0;
    }

    public static BlockPos fromLong(long var0) {
        int var2 = (int)(var0 << 64 - SIZE_X - OFFSET_X >> 64 - OFFSET_X);
        int var3 = (int)(var0 << 64 - SIZE_Y - OFFSET_Y >> 64 - OFFSET_Y);
        int var4 = (int)(var0 << 64 - OFFSET_Z >> 64 - OFFSET_Z);
        return new BlockPos(var2, var3, var4);
    }

    public static Iterable iterateRegion(BlockPos var0, BlockPos var1) {
        BlockPos var2 = new BlockPos(Math.min(var0.getX(), var1.getX()), Math.min(var0.getY(), var1.getY()), Math.min(var0.getZ(), var1.getZ()));
        BlockPos var3 = new BlockPos(Math.max(var0.getX(), var1.getX()), Math.max(var0.getY(), var1.getY()), Math.max(var0.getZ(), var1.getZ()));
        return new BlockPos__41112112(var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public static Iterable iterateRegionMutable(BlockPos var0, BlockPos var1) {
        BlockPos var2 = new BlockPos(Math.min(var0.getX(), var1.getX()), Math.min(var0.getY(), var1.getY()), Math.min(var0.getZ(), var1.getZ()));
        BlockPos var3 = new BlockPos(Math.max(var0.getX(), var1.getX()), Math.max(var0.getY(), var1.getY()), Math.max(var0.getZ(), var1.getZ()));
        return new BlockPos__15871338(var2, var3);
    }
}

