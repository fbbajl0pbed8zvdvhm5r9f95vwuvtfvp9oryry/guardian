import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.broadcast.IngestServer;

@Environment(EnvType.CLIENT)
class bkb extends bdw {
    public bkb(bka var1) {
        super(bka.a(var1), var1.l, var1.m, 32, var1.m - 35, (int)(bka.b(var1).l.a * 3.5));
        this.k = var1;
        this.a(false);
    }

    @Override
    protected int b() {
        return bka.c(this.k).Z().v().length;
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
        bka.d(this.k).u.Q = bka.e(this.k).Z().v()[var1].serverUrl;
        bka.f(this.k).u.b();
    }

    @Override
    protected boolean a(int var1) {
        return bka.h(this.k).Z().v()[var1].serverUrl.equals(bka.g(this.k).u.Q);
    }

    @Override
    protected void a() {
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        IngestServer var8 = bka.i(this.k).Z().v()[var1];
        Serializable var9 = var8.serverUrl.replaceAll("\\{stream_key\\}", "");
        String var10 = (int)var8.bitrateKbps + " kbps";
        String var11 = null;
        bzy var12 = bka.j(this.k).Z().y();
        if (var12 != null) {
            if (var8 == var12.c()) {
                var9 = a.k + var9;
                var10 = (int)(var12.h() * 100.0F) + "%";
            } else if (var1 < var12.p()) {
                if (var8.bitrateKbps == 0.0F) {
                    var10 = a.m + "Down!";
                }
            } else {
                var10 = a.q + "1234" + a.v + " kbps";
            }
        } else if (var8.bitrateKbps == 0.0F) {
            var10 = a.m + "Down!";
        }

        var2 -= 15;
        if (this.a(var1)) {
            var11 = a.j + "(Preferred)";
        } else if (var8.defaultServer) {
            var11 = a.k + "(Default)";
        }

        this.k.b(bka.k(this.k), var8.serverName, var2 + 2, var3 + 5, 16777215);
        this.k.b(bka.l(this.k), var9, var2 + 2, var3 + bka.m(this.k).a + 5 + 3, 3158064);
        this.k.b(bka.n(this.k), var10, this.d() - 5 - bka.o(this.k).a(var10), var3 + 5, 8421504);
        if (var11 != null) {
            this.k.b(bka.p(this.k), var11, this.d() - 5 - bka.q(this.k).a(var11), var3 + 5 + 3 + bka.r(this.k).a, 8421504);
        }
    }

    @Override
    protected int d() {
        return super.d() + 15;
    }
}

