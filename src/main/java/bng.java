import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
class bng implements ko {
    private boolean d;

    bng(bnf var1, bnd var2, fa var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
        this.d = false;
    }

    @Override
    public void a(kq var1) {
        kr var2 = var1.c();
        if (var2.a() != null) {
            this.a.d = var2.a().d();
        } else {
            this.a.d = "";
        }

        if (var2.c() != null) {
            this.a.g = var2.c().a();
            this.a.f = var2.c().b();
        } else {
            this.a.g = "Old";
            this.a.f = 0;
        }

        if (var2.b() != null) {
            this.a.c = a.h + "" + var2.b().b() + "" + a.i + "/" + a.h + var2.b().a();
            if (ArrayUtils.isNotEmpty(var2.b().c())) {
                StringBuilder var3 = new StringBuilder();

                for (GameProfile var7 : var2.b().c()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append(var7.getName());
                }

                if (var2.b().c().length < var2.b().b()) {
                    if (var3.length() > 0) {
                        var3.append("\n");
                    }

                    var3.append("... and ").append(var2.b().b() - var2.b().c().length).append(" more ...");
                }

                this.a.i = var3.toString();
            }
        } else {
            this.a.c = a.i + "???";
        }

        if (var2.d() != null) {
            String var8 = var2.d();
            if (var8.startsWith("data:image/png;base64,")) {
                this.a.a(var8.substring("data:image/png;base64,".length()));
            } else {
                bnf.c().error("Invalid server icon (unknown format)");
            }
        } else {
            this.a.a((String)null);
        }

        this.b.a(new ky(bby.K()));
        this.d = true;
    }

    @Override
    public void a(kp var1) {
        long var2 = var1.c();
        long var4 = bby.K();
        this.a.e = var4 - var2;
        this.b.a(new gc("Finished"));
    }

    @Override
    public void a(fv var1) {
        if (!this.d) {
            bnf.c().error("Can't ping " + this.a.b + ": " + var1.c());
            this.a.d = a.e + "Can't connect to server.";
            this.a.c = "";
            bnf.a(this.c, this.a);
        }
    }

    @Override
    public void a(ff var1, ff var2) {
        if (var2 != ff.c) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void a() {
    }
}

