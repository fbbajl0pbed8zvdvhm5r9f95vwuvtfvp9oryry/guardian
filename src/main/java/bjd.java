import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bjd implements ko {
    private boolean d;

    bjd(bjc var1, car var2, fa var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
        this.d = false;
    }

    @Override
    public void a(kq var1) {
        kr var2 = var1.c();
        if (var2.b() != null) {
            this.a.n = a.h + "" + var2.b().b();
        }

        this.b.a(new ky(bby.K()));
        this.d = true;
    }

    @Override
    public void a(kp var1) {
        this.b.a(new gc("Finished"));
    }

    @Override
    public void a(fv var1) {
        if (!this.d) {
            bjc.c().error("Can't ping " + this.a.g + ": " + var1.c());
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

