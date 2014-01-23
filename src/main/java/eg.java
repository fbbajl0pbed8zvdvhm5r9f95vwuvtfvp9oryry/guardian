import java.io.DataInput;
import java.io.DataOutput;
import java.util.Arrays;

public class eg extends ep {
    private int[] b;

    eg() {
    }

    public eg(int[] var1) {
        this.b = var1;
    }

    @Override
    void a(DataOutput var1) {
        var1.writeInt(this.b.length);

        for (int var2 = 0; var2 < this.b.length; var2++) {
            var1.writeInt(this.b[var2]);
        }
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        int var4 = var1.readInt();
        var3.a(32 * var4);
        this.b = new int[var4];

        for (int var5 = 0; var5 < var4; var5++) {
            this.b[var5] = var1.readInt();
        }
    }

    @Override
    public byte a() {
        return 11;
    }

    @Override
    public String toString() {
        String var1 = "[";

        for (int var5 : this.b) {
            var1 = var1 + var5 + ",";
        }

        return var1 + "]";
    }

    @Override
    public ep b() {
        int[] var1 = new int[this.b.length];
        System.arraycopy(this.b, 0, var1, 0, this.b.length);
        return new eg(var1);
    }

    @Override
    public boolean equals(Object var1) {
        return super.equals(var1) ? Arrays.equals(this.b, ((eg)var1).b) : false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Arrays.hashCode(this.b);
    }

    public int[] c() {
        return this.b;
    }
}

