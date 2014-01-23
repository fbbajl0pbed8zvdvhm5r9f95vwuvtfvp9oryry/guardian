import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ij extends gf {
    private int a;

    public ij() {
    }

    public ij(int var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.a;
    }
}

