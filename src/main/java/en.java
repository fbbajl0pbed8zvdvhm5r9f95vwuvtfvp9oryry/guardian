import java.io.DataInput;
import java.io.DataOutput;

public class en extends eq {
    private short b;

    public en() {
    }

    public en(short var1) {
        this.b = var1;
    }

    @Override
    void a(DataOutput var1) {
        var1.writeShort(this.b);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        var3.a(16);
        this.b = var1.readShort();
    }

    @Override
    public byte a() {
        return 2;
    }

    @Override
    public String toString() {
        return "" + this.b + "s";
    }

    @Override
    public ep b() {
        return new en(this.b);
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            en var2 = (en)var1;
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
        return (byte)(this.b & 0xFF);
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

