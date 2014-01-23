import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class blz {
    public bbg a;
    public float b;
    public float c;

    public blz(float var1, float var2, float var3, float var4, float var5) {
        this(new bbg(var1, var2, var3), var4, var5);
    }

    public blz a(float var1, float var2) {
        return new blz(this, var1, var2);
    }

    public blz(blz var1, float var2, float var3) {
        this.a = var1.a;
        this.b = var2;
        this.c = var3;
    }

    public blz(bbg var1, float var2, float var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }
}

