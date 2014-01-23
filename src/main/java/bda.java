import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bda {
    private final String a;
    private final String b;
    private final String c;
    private final bdb d;

    public bda(String var1, String var2, String var3, String var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = bdb.a(var4);
    }

    public String a() {
        return "token:" + this.c + ":" + this.b;
    }

    public String b() {
        return this.b;
    }

    public String c() {
        return this.a;
    }

    public String d() {
        return this.c;
    }

    public GameProfile e() {
        return new GameProfile(this.b(), this.c());
    }

    public bdb f() {
        return this.d;
    }
}

