import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ka extends gf {
    private int a;

    public ka() {
    }

    @Environment(EnvType.CLIENT)
    public ka(int var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readShort();
    }

    @Override
    public void b(fk var1) {
        var1.writeShort(this.a);
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public int c() {
        return this.a;
    }
}

