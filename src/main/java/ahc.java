import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ahc {
    private int a = 20;
    private String b = "Pig";
    private final List c = Lists.newArrayList();
    private ahd d;
    private double e;
    private double f;
    private int g = 200;
    private int h = 800;
    private int i = 4;
    private ru j;
    private int k = 6;
    private int l = 16;
    private int m = 4;

    private String f() {
        if (this.i() == null) {
            if (this.b.equals("Minecart")) {
                this.b = "MinecartRideable";
            }

            return this.b;
        } else {
            return ahd.a(this.i());
        }
    }

    public void a(String var1) {
        this.b = var1;
    }

    private boolean g() {
        cw var1 = this.b();
        return this.a().a(var1.n() + 0.5, var1.o() + 0.5, var1.p() + 0.5, this.l) != null;
    }

    public void c() {
        if (this.g()) {
            cw var1 = this.b();
            if (this.a().C) {
                double var2 = var1.n() + this.a().r.nextFloat();
                double var4 = var1.o() + this.a().r.nextFloat();
                double var6 = var1.p() + this.a().r.nextFloat();
                this.a().a("smoke", var2, var4, var6, 0.0, 0.0, 0.0);
                this.a().a("flame", var2, var4, var6, 0.0, 0.0, 0.0);
                if (this.a > 0) {
                    this.a--;
                }

                this.f = this.e;
                this.e = (this.e + 1000.0F / (this.a + 200.0F)) % 360.0;
            } else {
                if (this.a == -1) {
                    this.h();
                }

                if (this.a > 0) {
                    this.a--;
                    return;
                }

                boolean var13 = false;

                for (int var3 = 0; var3 < this.i; var3++) {
                    ru var14 = sc.a(this.f(), this.a());
                    if (var14 == null) {
                        return;
                    }

                    int var5 = this.a()
                        .a(var14.getClass(), new bbd(var1.n(), var1.o(), var1.p(), var1.n() + 1, var1.o() + 1, var1.p() + 1).b(this.m * 2, 4.0, this.m * 2))
                        .size();
                    if (var5 >= this.k) {
                        this.h();
                        return;
                    }

                    double var15 = var1.n() + (this.a().r.nextDouble() - this.a().r.nextDouble()) * this.m;
                    double var8 = var1.o() + this.a().r.nextInt(3) - 1;
                    double var10 = var1.p() + (this.a().r.nextDouble() - this.a().r.nextDouble()) * this.m;
                    ss var12 = var14 instanceof ss ? (ss)var14 : null;
                    var14.b(var15, var8, var10, this.a().r.nextFloat() * 360.0F, 0.0F);
                    if (var12 == null || var12.bz()) {
                        this.a(var14);
                        this.a().b(2004, var1, 0);
                        if (var12 != null) {
                            var12.u();
                        }

                        var13 = true;
                    }
                }

                if (var13) {
                    this.h();
                }
            }
        }
    }

    private ru a(ru var1) {
        if (this.i() != null) {
            ea var2 = new ea();
            var1.d(var2);

            for (String var4 : ahd.b(this.i()).c()) {
                ep var5 = ahd.b(this.i()).a(var4);
                var2.a(var4, var5.b());
            }

            var1.f(var2);
            if (var1.o != null) {
                var1.o.d(var1);
            }

            ru var10 = var1;

            while (var2.b("Riding", 10)) {
                ea var11 = var2.m("Riding");
                ru var12 = sc.a(var11.j("id"), var1.o);
                if (var12 != null) {
                    ea var6 = new ea();
                    var12.d(var6);

                    for (String var8 : var11.c()) {
                        ep var9 = var11.a(var8);
                        var6.a(var8, var9.b());
                    }

                    var12.f(var6);
                    var12.b(var10.s, var10.t, var10.u, var10.y, var10.z);
                    if (var1.o != null) {
                        var1.o.d(var12);
                    }

                    var10.a(var12);
                }

                var10 = var12;
                var2 = var11;
            }
        } else if (var1 instanceof sr && var1.o != null) {
            ((ss)var1).a((su)null);
            this.a().d(var1);
        }

        return var1;
    }

    private void h() {
        if (this.h <= this.g) {
            this.a = this.g;
        } else {
            this.a = this.g + this.a().r.nextInt(this.h - this.g);
        }

        if (this.c.size() > 0) {
            this.a((ahd)qm.a(this.a().r, this.c));
        }

        this.a(1);
    }

    public void a(ea var1) {
        this.b = var1.j("EntityId");
        this.a = var1.e("Delay");
        this.c.clear();
        if (var1.b("SpawnPotentials", 9)) {
            ei var2 = var1.c("SpawnPotentials", 10);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                this.c.add(new ahd(this, var2.b(var3)));
            }
        }

        if (var1.b("SpawnData", 10)) {
            this.a(new ahd(this, var1.m("SpawnData"), this.b));
        } else {
            this.a((ahd)null);
        }

        if (var1.b("MinSpawnDelay", 99)) {
            this.g = var1.e("MinSpawnDelay");
            this.h = var1.e("MaxSpawnDelay");
            this.i = var1.e("SpawnCount");
        }

        if (var1.b("MaxNearbyEntities", 99)) {
            this.k = var1.e("MaxNearbyEntities");
            this.l = var1.e("RequiredPlayerRange");
        }

        if (var1.b("SpawnRange", 99)) {
            this.m = var1.e("SpawnRange");
        }

        if (this.a() != null) {
            this.j = null;
        }
    }

    public void b(ea var1) {
        var1.a("EntityId", this.f());
        var1.a("Delay", (short)this.a);
        var1.a("MinSpawnDelay", (short)this.g);
        var1.a("MaxSpawnDelay", (short)this.h);
        var1.a("SpawnCount", (short)this.i);
        var1.a("MaxNearbyEntities", (short)this.k);
        var1.a("RequiredPlayerRange", (short)this.l);
        var1.a("SpawnRange", (short)this.m);
        if (this.i() != null) {
            var1.a("SpawnData", ahd.b(this.i()).b());
        }

        if (this.i() != null || this.c.size() > 0) {
            ei var2 = new ei();
            if (this.c.size() > 0) {
                for (ahd var4 : this.c) {
                    var2.a(var4.a());
                }
            } else {
                var2.a(this.i().a());
            }

            var1.a("SpawnPotentials", var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public ru a(ahn var1) {
        if (this.j == null) {
            ru var2 = sc.a(this.f(), var1);
            if (var2 != null) {
                var2 = this.a(var2);
                this.j = var2;
            }
        }

        return this.j;
    }

    public boolean b(int var1) {
        if (var1 == 1 && this.a().C) {
            this.a = this.g;
            return true;
        } else {
            return false;
        }
    }

    private ahd i() {
        return this.d;
    }

    public void a(ahd var1) {
        this.d = var1;
    }

    public abstract void a(int i);

    public abstract ahn a();

    public abstract cw b();

    @Environment(EnvType.CLIENT)
    public double d() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public double e() {
        return this.f;
    }
}

