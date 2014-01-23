import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hc extends gf {
    private int a;
    private ado[] b;

    public hc() {
    }

    public hc(int var1, List var2) {
        this.a = var1;
        this.b = new ado[var2.size()];

        for (int var3 = 0; var3 < this.b.length; var3++) {
            ado var4 = (ado)var2.get(var3);
            this.b[var3] = var4 == null ? null : var4.m();
        }
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readUnsignedByte();
        short var2 = var1.readShort();
        this.b = new ado[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.b[var3] = var1.e();
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
        var1.writeShort(this.b.length);

        for (ado var5 : this.b) {
            var1.a(var5);
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public ado[] d() {
        return this.b;
    }
}

