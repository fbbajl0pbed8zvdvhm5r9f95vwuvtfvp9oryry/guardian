import java.io.DataInput;
import java.io.DataOutput;

public class eo extends ep {
    private String b;

    public eo() {
        this.b = "";
    }

    public eo(String var1) {
        this.b = var1;
        if (var1 == null) {
            throw new IllegalArgumentException("Empty string not allowed");
        }
    }

    @Override
    void a(DataOutput var1) {
        var1.writeUTF(this.b);
    }

    @Override
    void a(DataInput var1, int var2, ek var3) {
        this.b = var1.readUTF();
        var3.a(16 * this.b.length());
    }

    @Override
    public byte a() {
        return 8;
    }

    @Override
    public String toString() {
        return "\"" + this.b + "\"";
    }

    @Override
    public ep b() {
        return new eo(this.b);
    }

    @Override
    public boolean equals(Object var1) {
        if (!super.equals(var1)) {
            return false;
        }

        eo var2 = (eo)var1;
        return this.b == null && var2.b == null || this.b != null && this.b.equals(var2.b);
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.b.hashCode();
    }

    @Override
    public String a_() {
        return this.b;
    }
}

