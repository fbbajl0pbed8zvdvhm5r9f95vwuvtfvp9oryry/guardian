import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.math.BigInteger;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bmq implements kh {
    private static final Logger a = LogManager.getLogger();
    private final bby b;
    private final bfc c;
    private final fa d;

    public bmq(fa var1, bby var2, bfc var3) {
        this.d = var1;
        this.b = var2;
        this.c = var3;
    }

    @Override
    public void a(kj var1) {
        SecretKey var2 = pk.a();
        String var3 = var1.c();
        PublicKey var4 = var1.d();
        String var5 = new BigInteger(pk.a(var3, var4, var2)).toString(16);

        try {
            this.c().joinServer(this.b.M().e(), this.b.M().d(), var5);
        } catch (AuthenticationUnavailableException var7) {
            this.d.a(new gd("disconnect.loginFailedInfo", new gd("disconnect.loginFailedInfo.serversUnavailable")));
            return;
        } catch (InvalidCredentialsException var8) {
            this.d.a(new gd("disconnect.loginFailedInfo", new gd("disconnect.loginFailedInfo.invalidSession")));
            return;
        } catch (AuthenticationException var9) {
            this.d.a(new gd("disconnect.loginFailedInfo", var9.getMessage()));
            return;
        }

        this.d.a(new kn(var2, var4, var1.e()), new bmr(this, var2));
    }

    private MinecraftSessionService c() {
        return this.b.ab();
    }

    @Override
    public void a(ki var1) {
        this.d.a(ff.b);
    }

    @Override
    public void a(fv var1) {
        this.b.a(new bel(this.c, "connect.failed", var1));
    }

    @Override
    public void a(ff var1, ff var2) {
        a.debug("Switching protocol from " + var1 + " to " + var2);
        if (var2 == ff.b) {
            this.d.a(new bms(this.b, this.c, this.d));
        }
    }

    @Override
    public void a() {
    }

    @Override
    public void a(kk var1) {
        this.d.a(var1.c());
    }
}

