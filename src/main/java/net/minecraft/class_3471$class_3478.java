package net.minecraft;

class class_3471$class_3478 {
    private final int[][] field_15451;
    private final int field_15454;
    private final int field_15453;
    private final int field_15452;

    public class_3471$class_3478(int i, int j, int k) {
        this.field_15454 = i;
        this.field_15453 = j;
        this.field_15452 = k;
        this.field_15451 = new int[i][j];
    }

    public void method_15065(int i, int j, int k) {
        if (i >= 0 && i < this.field_15454 && j >= 0 && j < this.field_15453) {
            this.field_15451[i][j] = k;
        }
    }

    public void method_15062(int i, int j, int k, int l, int m) {
        for (int n = j; n <= l; n++) {
            for (int o = i; o <= k; o++) {
                this.method_15065(o, n, m);
            }
        }
    }

    public int method_15066(int i, int j) {
        return i >= 0 && i < this.field_15454 && j >= 0 && j < this.field_15453 ? this.field_15451[i][j] : this.field_15452;
    }

    public void method_15061(int i, int j, int k, int l) {
        if (this.method_15066(i, j) == k) {
            this.method_15065(i, j, l);
        }
    }

    public boolean method_15067(int i, int j, int k) {
        return this.method_15066(i - 1, j) == k || this.method_15066(i + 1, j) == k || this.method_15066(i, j + 1) == k || this.method_15066(i, j - 1) == k;
    }
}

