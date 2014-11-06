package net.minecraft;

import net.minecraft.util.math.BlockPos;

public final class class_2553 extends BlockPos {
    private int field_11443;
    private int field_11444;
    private int field_11445;

    public class_2553() {
        this(0, 0, 0);
    }

    public class_2553(int var1, int var2, int var3) {
        super(0, 0, 0);
        this.field_11443 = var1;
        this.field_11444 = var2;
        this.field_11445 = var3;
    }

    @Override
    public int getX() {
        return this.field_11443;
    }

    @Override
    public int getY() {
        return this.field_11444;
    }

    @Override
    public int getZ() {
        return this.field_11445;
    }

    public class_2553 method_10512(int var1, int var2, int var3) {
        this.field_11443 = var1;
        this.field_11444 = var2;
        this.field_11445 = var3;
        return this;
    }
}

