package net.minecraft;

class class_1972 {
    private final long field_8463;
    private final int field_8464;
    private final double field_8465;

    private class_1972(long var1, int var3, double var4) {
        this.field_8463 = var1;
        this.field_8464 = var3;
        this.field_8465 = var4;
    }

    public class_1972 method_7449(long var1) {
        return new class_1972(var1 + this.field_8463, this.field_8464 + 1, (var1 + this.field_8463) / (this.field_8464 + 1));
    }

    public long method_7448() {
        return this.field_8463;
    }

    public int method_7451() {
        return this.field_8464;
    }

    @Override
    public String toString() {
        return "{totalBytes=" + this.field_8463 + ", count=" + this.field_8464 + ", averageBytes=" + this.field_8465 + '}';
    }
}

