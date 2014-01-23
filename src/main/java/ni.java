import net.minecraft.server.MinecraftServer;

public class ni implements aht {
    private MinecraftServer a;
    private nm b;

    public ni(MinecraftServer var1, nm var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
    }

    @Override
    public void a(ru var1) {
        this.b.s().a(var1);
    }

    @Override
    public void b(ru var1) {
        this.b.s().b(var1);
    }

    @Override
    public void a(String var1, double var2, double var4, double var6, float var8, float var9) {
        this.a.ag().a(var2, var4, var6, var8 > 1.0F ? 16.0F * var8 : 16.0, this.b.s.r(), new hq(var1, var2, var4, var6, var8, var9));
    }

    @Override
    public void a(zh var1, String var2, double var3, double var5, double var7, float var9, float var10) {
        this.a.ag().a(var1, var3, var5, var7, var9 > 1.0F ? 16.0F * var9 : 16.0, this.b.s.r(), new hq(var2, var3, var5, var7, var9, var10));
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void a(cw var1) {
        this.b.t().a(var1);
    }

    @Override
    public void b(cw var1) {
    }

    @Override
    public void a(String var1, cw var2) {
    }

    @Override
    public void a(zh var1, int var2, cw var3, int var4) {
        this.a.ag().a(var1, var3.n(), var3.o(), var3.p(), 64.0, this.b.s.r(), new ho(var2, var3, var4, false));
    }

    @Override
    public void a(int var1, cw var2, int var3) {
        this.a.ag().a(new ho(var1, var2, var3, true));
    }

    @Override
    public void b(int var1, cw var2, int var3) {
        for (np var5 : this.a.ag().a) {
            if (var5 != null && var5.o == this.b && var5.A() != var1) {
                double var6 = var2.n() - var5.s;
                double var8 = var2.o() - var5.t;
                double var10 = var2.p() - var5.u;
                if (var6 * var6 + var8 * var8 + var10 * var10 < 1024.0) {
                    var5.a.a(new gr(var1, var2, var3));
                }
            }
        }
    }

    @Override
    public void b() {
    }
}

