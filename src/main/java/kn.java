import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class kn extends gf {
    private byte[] a = new byte[0];
    private byte[] b = new byte[0];

    public kn() {
    }

    @Environment(EnvType.CLIENT)
    public kn(SecretKey var1, PublicKey var2, byte[] var3) {
        this.a = pk.a(var2, var1.getEncoded());
        this.b = pk.a(var2, var3);
    }

    @Override
    public void a(fk var1) {
        this.a = a(var1);
        this.b = a(var1);
    }

    @Override
    public void b(fk var1) {
        a(var1, this.a);
        a(var1, this.b);
    }

    public void a(kl var1) {
        var1.a(this);
    }

    public SecretKey a(PrivateKey var1) {
        return pk.a(var1, this.a);
    }

    public byte[] b(PrivateKey var1) {
        return var1 == null ? this.b : pk.b(var1, this.b);
    }
}

