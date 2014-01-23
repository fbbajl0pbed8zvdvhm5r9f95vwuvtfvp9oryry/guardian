import java.io.DataInput;
import java.io.DataOutput;

public class ed extends eq {
    private double b;

    ed() {
    }

    public ed(double var1) {
        this.b = var1;
    }

    @Override
    void a(DataOutput var1) {
        var1.writeDouble(this.b);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        var3.a(64);
        this.b = var1.readDouble();
    }

    @Override
    public byte a() {
        return 6;
    }

    @Override
    public String toString() {
        return "" + this.b + "d";
    }

    @Override
    public ep b() {
        return new ed(this.b);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            ed var2 = (ed)var1;
            return this.b == var2.b;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        long var1 = Double.doubleToLongBits(this.b);
        return super.hashCode() ^ (int)(var1 ^ var1 >>> 32);
    }

    @Override
    public long c() {
        return (long)Math.floor(this.b);
    }

    @Override
    public int d() {
        return py.c(this.b);
    }

    @Override
    public short e() {
        return (short)(py.c(this.b) & 65535);
    }

    @Override
    public byte f() {
        return (byte)(py.c(this.b) & 0xFF);
    }

    @Override
    public double g() {
        return this.b;
    }

    @Override
    public float h() {
        return (float)this.b;
    }
}

