import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class og implements kl {
    private static final AtomicInteger b = new AtomicInteger(0);
    private static final Logger c = LogManager.getLogger();
    private static final Random d = new Random();
    private final byte[] e = new byte[4];
    private final MinecraftServer f;
    public final fa a;
    private oi g = oi.a;
    private int h;
    private GameProfile i;
    private String j = "";
    private SecretKey k;

    public og(MinecraftServer var1, fa var2) {
        this.f = var1;
        this.a = var2;
        d.nextBytes(this.e);
    }

    @Override
    public void a() {
        if (this.g == oi.d) {
            this.c();
        }

        if (this.h++ == 600) {
            this.a("Took too long to log in");
        }
    }

    public void a(String var1) {
        try {
            c.info("Disconnecting " + this.d() + ": " + var1);
            gc var2 = new gc(var1);
            this.a.a(new kk(var2));
            this.a.a(var2);
        } catch (Exception var3) {
            c.error("Error whilst disconnecting player", var3);
        }
    }

    public void c() {
        if (!this.i.isComplete()) {
            UUID var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.i.getName()).getBytes(Charsets.UTF_8));
            this.i = new GameProfile(var1.toString().replaceAll("-", ""), this.i.getName());
        }

        String var2 = this.f.ag().a(this.a.b(), this.i);
        if (var2 != null) {
            this.a(var2);
        } else {
            this.g = oi.e;
            this.a.a(new ki(this.i));
            this.f.ag().a(this.a, this.f.ag().a(this.i));
        }
    }

    @Override
    public void a(fv var1) {
        c.info(this.d() + " lost connection: " + var1.c());
    }

    public String d() {
        return this.i != null ? this.i.toString() + " (" + this.a.b().toString() + ")" : String.valueOf(this.a.b());
    }

    @Override
    public void a(ff var1, ff var2) {
        Validate.validState(this.g == oi.e || this.g == oi.a, "Unexpected change in protocol");
        Validate.validState(var2 == ff.b || var2 == ff.d, "Unexpected protocol " + var2);
    }

    @Override
    public void a(km var1) {
        Validate.validState(this.g == oi.a, "Unexpected hello packet");
        this.i = var1.c();
        if (this.f.X() && !this.a.c()) {
            this.g = oi.b;
            this.a.a(new kj(this.j, this.f.J().getPublic(), this.e));
        } else {
            this.g = oi.d;
        }
    }

    @Override
    public void a(kn var1) {
        Validate.validState(this.g == oi.b, "Unexpected key packet");
        PrivateKey var2 = this.f.J().getPrivate();
        if (!Arrays.equals(this.e, var1.b(var2))) {
            throw new IllegalStateException("Invalid nonce!");
        }

        this.k = var1.a(var2);
        this.g = oi.c;
        this.a.a(this.k);
        new oh(this, "User Authenticator #" + b.incrementAndGet()).start();
    }
}

