import java.io.DataInput;
import java.io.DataOutput;

public class dz extends eq {
    private byte b;

    dz() {
    }

    public dz(byte var1) {
        this.b = var1;
    }

    @Override
    void a(DataOutput var1) {
        var1.writeByte(this.b);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        var3.a(8);
        this.b = var1.readByte();
    }

    @Override
    public byte a() {
        return 1;
    }

    @Override
    public String toString() {
        return "" + this.b + "b";
    }

    @Override
    public ep b() {
        return new dz(this.b);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            dz var2 = (dz)var1;
            return this.b == var2.b;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.b;
    }

    @Override
    public long c() {
        return this.b;
    }

    @Override
    public int d() {
        return this.b;
    }

    @Override
    public short e() {
        return this.b;
    }

    @Override
    public byte f() {
        return this.b;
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

