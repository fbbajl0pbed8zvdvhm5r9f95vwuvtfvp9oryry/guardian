package net.minecraft;

enum class_2625 {
    NONE(0.0F, 0.0F, 30, 1),
    HOP(0.8F, 0.2F, 20, 10),
    STEP(1.0F, 0.45F, 14, 14),
    SPRINT(1.75F, 0.4F, 1, 8),
    ATTACK(2.0F, 0.7F, 7, 8);

    private final float field_11991;
    private final float field_11992;
    private final int field_11993;
    private final int field_11994;

    class_2625(float var3, float var4, int var5, int var6) {
        this.field_11991 = var3;
        this.field_11992 = var4;
        this.field_11993 = var5;
        this.field_11994 = var6;
    }

    public float method_11093() {
        return this.field_11991;
    }

    public float method_11094() {
        return this.field_11992;
    }

    public int method_11095() {
        return this.field_11993;
    }

    public int method_11096() {
        return this.field_11994;
    }
}

