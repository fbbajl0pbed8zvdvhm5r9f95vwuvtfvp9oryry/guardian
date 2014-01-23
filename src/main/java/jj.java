import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class jj extends gf {
    private int a;
    private int b;

    public jj() {
    }

    @Environment(EnvType.CLIENT)
    public jj(int var1, int var2) {
        this.a = var1;
        this.b = var2;
    }

    public void a(jc var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
        this.b = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeByte(this.b);
    }

    @Override
    public String b() {
        return String.format("id=%d, button=%d", this.a, this.b);
    }

    public int c() {
        return this.a;
    }

    public int d() {
        return this.b;
    }
}

