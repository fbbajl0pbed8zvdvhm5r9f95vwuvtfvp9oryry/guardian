import java.io.DataInput;
import java.io.DataOutput;

public class ef extends eq {
    private float b;

    ef() {
    }

    public ef(float var1) {
        this.b = var1;
    }

    @Override
    void a(DataOutput var1) {
        var1.writeFloat(this.b);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        var3.a(32);
        this.b = var1.readFloat();
    }

    @Override
    public byte a() {
        return 5;
    }

    @Override
    public String toString() {
        return "" + this.b + "f";
    }

    @Override
    public ep b() {
        return new ef(this.b);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            ef var2 = (ef)var1;
            return this.b == var2.b;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ Float.floatToIntBits(this.b);
    }

    @Override
    public long c() {
        return (long)this.b;
    }

    @Override
    public int d() {
        return py.d(this.b);
    }

    @Override
    public short e() {
        return (short)(py.d(this.b) & 65535);
    }

    @Override
    public byte f() {
        return (byte)(py.d(this.b) & 0xFF);
    }

    @Override
    public double g() {
        return this.b;
    }

    @Override
    public float h() {
        return this.b;
    }
}

