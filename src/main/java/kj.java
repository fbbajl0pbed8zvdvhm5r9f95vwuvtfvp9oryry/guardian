import java.security.PublicKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kj extends gf {
    private String a;
    private PublicKey b;
    private byte[] c;

    public kj() {
    }

    public kj(String var1, PublicKey var2, byte[] var3) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(fk var1) {
        this.a = var1.c(20);
        this.b = pk.a(a(var1));
        this.c = a(var1);
    }

    @Override
    public void b(fk var1) {
        var1.a(this.a);
        a(var1, this.b.getEncoded());
        a(var1, this.c);
    }

    public void a(kh var1) {
        var1.a(this);
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.a;
    }

    @Environment(EnvType.CLIENT)
    public PublicKey d() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public byte[] e() {
        return this.c;
    }
}

