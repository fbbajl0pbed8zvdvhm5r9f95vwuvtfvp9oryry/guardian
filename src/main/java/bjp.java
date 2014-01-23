import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjp implements bds {
    private final bjn c;
    protected final bby a;
    protected final byr b;
    private long d = 0L;

    protected bjp(bjn var1, byr var2) {
        this.c = var1;
        this.b = var2;
        this.a = bby.B();
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        this.a.l.b(bxe.a("lanServer.title"), var2 + 32 + 3, var3 + 1, 16777215);
        this.a.l.b(this.b.a(), var2 + 32 + 3, var3 + 12, 8421504);
        if (this.a.u.v) {
            this.a.l.b(bxe.a("selectServer.hiddenAddress"), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        } else {
            this.a.l.b(this.b.b(), var2 + 32 + 3, var3 + 12 + 11, 3158064);
        }
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.c.a(var1);
        if (bby.K() - this.d < 250L) {
            this.c.h();
        }

        this.d = bby.K();
        return false;
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public byr a() {
        return this.b;
    }
}

