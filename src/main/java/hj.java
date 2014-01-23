import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class hj extends gf {
    public static final String[] a = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    private int b;
    private float c;

    public hj() {
    }

    public hj(int var1, float var2) {
        this.b = var1;
        this.c = var2;
    }

    @Override
    public void a(fk var1) {
        this.b = var1.readUnsignedByte();
        this.c = var1.readFloat();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.b);
        var1.writeFloat(this.c);
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public int c() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public float d() {
        return this.c;
    }
}

