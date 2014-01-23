import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public class bab {
    private long a;
    private ahx b;
    private String c;
    private int d;
    private int e;
    private int f;
    private long g;
    private long h;
    private long i;
    private long j;
    private ea k;
    private int l;
    private String m;
    private int n;
    private boolean o;
    private int p;
    private boolean q;
    private int r;
    private ahv s;
    private boolean t;
    private boolean u;
    private boolean v;
    private boolean w;
    private qs x;
    private boolean y;
    private ahk z;

    protected bab() {
        this.b = ahx.b;
        this.c = "";
        this.z = new ahk();
    }

    public bab(ea var1) {
        this.b = ahx.b;
        this.c = "";
        this.z = new ahk();
        this.a = var1.g("RandomSeed");
        if (var1.b("generatorName", 8)) {
            String var2 = var1.j("generatorName");
            this.b = ahx.a(var2);
            if (this.b == null) {
                this.b = ahx.b;
            } else if (this.b.f()) {
                int var3 = 0;
                if (var1.b("generatorVersion", 99)) {
                    var3 = var1.f("generatorVersion");
                }

                this.b = this.b.a(var3);
            }

            if (var1.b("generatorOptions", 8)) {
                this.c = var1.j("generatorOptions");
            }
        }

        this.s = ahv.a(var1.f("GameType"));
        if (var1.b("MapFeatures", 99)) {
            this.t = var1.n("MapFeatures");
        } else {
            this.t = true;
        }

        this.d = var1.f("SpawnX");
        this.e = var1.f("SpawnY");
        this.f = var1.f("SpawnZ");
        this.g = var1.g("Time");
        if (var1.b("DayTime", 99)) {
            this.h = var1.g("DayTime");
        } else {
            this.h = this.g;
        }

        this.i = var1.g("LastPlayed");
        this.j = var1.g("SizeOnDisk");
        this.m = var1.j("LevelName");
        this.n = var1.f("version");
        this.p = var1.f("rainTime");
        this.o = var1.n("raining");
        this.r = var1.f("thunderTime");
        this.q = var1.n("thundering");
        this.u = var1.n("hardcore");
        if (var1.b("initialized", 99)) {
            this.w = var1.n("initialized");
        } else {
            this.w = true;
        }

        if (var1.b("allowCommands", 99)) {
            this.v = var1.n("allowCommands");
        } else {
            this.v = this.s == ahv.c;
        }

        if (var1.b("Player", 10)) {
            this.k = var1.m("Player");
            this.l = this.k.f("Dimension");
        }

        if (var1.b("GameRules", 10)) {
            this.z.a(var1.m("GameRules"));
        }

        if (var1.b("Difficulty", 99)) {
            this.x = qs.a(var1.d("Difficulty"));
        }

        if (var1.b("DifficultyLocked", 1)) {
            this.y = var1.n("DifficultyLocked");
        }
    }

    public bab(ahu var1, String var2) {
        this.b = ahx.b;
        this.c = "";
        this.z = new ahk();
        this.a(var1);
        this.m = var2;
        this.w = false;
    }

    public void a(ahu var1) {
        this.a = var1.d();
        this.s = var1.e();
        this.t = var1.g();
        this.u = var1.f();
        this.b = var1.h();
        this.c = var1.j();
        this.v = var1.i();
    }

    public bab(bab var1) {
        this.b = ahx.b;
        this.c = "";
        this.z = new ahk();
        this.a = var1.a;
        this.b = var1.b;
        this.c = var1.c;
        this.s = var1.s;
        this.t = var1.t;
        this.d = var1.d;
        this.e = var1.e;
        this.f = var1.f;
        this.g = var1.g;
        this.h = var1.h;
        this.i = var1.i;
        this.j = var1.j;
        this.k = var1.k;
        this.l = var1.l;
        this.m = var1.m;
        this.n = var1.n;
        this.p = var1.p;
        this.o = var1.o;
        this.r = var1.r;
        this.q = var1.q;
        this.u = var1.u;
        this.v = var1.v;
        this.w = var1.w;
        this.z = var1.z;
        this.x = var1.x;
        this.y = var1.y;
    }

    public ea a() {
        ea var1 = new ea();
        this.a(var1, this.k);
        return var1;
    }

    public ea a(ea var1) {
        ea var2 = new ea();
        this.a(var2, var1);
        return var2;
    }

    private void a(ea var1, ea var2) {
        var1.a("RandomSeed", this.a);
        var1.a("generatorName", this.b.a());
        var1.a("generatorVersion", this.b.d());
        var1.a("generatorOptions", this.c);
        var1.a("GameType", this.s.a());
        var1.a("MapFeatures", this.t);
        var1.a("SpawnX", this.d);
        var1.a("SpawnY", this.e);
        var1.a("SpawnZ", this.f);
        var1.a("Time", this.g);
        var1.a("DayTime", this.h);
        var1.a("SizeOnDisk", this.j);
        var1.a("LastPlayed", MinecraftServer.aq());
        var1.a("LevelName", this.m);
        var1.a("version", this.n);
        var1.a("rainTime", this.p);
        var1.a("raining", this.o);
        var1.a("thunderTime", this.r);
        var1.a("thundering", this.q);
        var1.a("hardcore", this.u);
        var1.a("allowCommands", this.v);
        var1.a("initialized", this.w);
        if (this.x != null) {
            var1.a("Difficulty", (byte)this.x.a());
        }

        var1.a("DifficultyLocked", this.y);
        var1.a("GameRules", this.z.a());
        if (var2 != null) {
            var1.a("Player", var2);
        }
    }

    public long b() {
        return this.a;
    }

    public int c() {
        return this.d;
    }

    public int d() {
        return this.e;
    }

    public int e() {
        return this.f;
    }

    public long f() {
        return this.g;
    }

    public long g() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public long h() {
        return this.j;
    }

    public ea i() {
        return this.k;
    }

    public void b(long var1) {
        this.g = var1;
    }

    @Environment(EnvType.CLIENT)
    public void a(int var1) {
        this.d = var1;
    }

    @Environment(EnvType.CLIENT)
    public void b(int var1) {
        this.e = var1;
    }

    @Environment(EnvType.CLIENT)
    public void c(int var1) {
        this.f = var1;
    }

    public void c(long var1) {
        this.h = var1;
    }

    public void a(cw var1) {
        this.d = var1.n();
        this.e = var1.o();
        this.f = var1.p();
    }

    public String k() {
        return this.m;
    }

    public void a(String var1) {
        this.m = var1;
    }

    public int l() {
        return this.n;
    }

    public void e(int var1) {
        this.n = var1;
    }

    @Environment(EnvType.CLIENT)
    public long m() {
        return this.i;
    }

    public boolean n() {
        return this.q;
    }

    public void a(boolean var1) {
        this.q = var1;
    }

    public int o() {
        return this.r;
    }

    public void f(int var1) {
        this.r = var1;
    }

    public boolean p() {
        return this.o;
    }

    public void b(boolean var1) {
        this.o = var1;
    }

    public int q() {
        return this.p;
    }

    public void g(int var1) {
        this.p = var1;
    }

    public ahv r() {
        return this.s;
    }

    public boolean s() {
        return this.t;
    }

    public void a(ahv var1) {
        this.s = var1;
    }

    public boolean t() {
        return this.u;
    }

    public ahx u() {
        return this.b;
    }

    public void a(ahx var1) {
        this.b = var1;
    }

    public String A() {
        return this.c;
    }

    public boolean v() {
        return this.v;
    }

    public boolean w() {
        return this.w;
    }

    public void d(boolean var1) {
        this.w = var1;
    }

    public ahk x() {
        return this.z;
    }

    public qs y() {
        return this.x;
    }

    public void a(qs var1) {
        this.x = var1;
    }

    public boolean z() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public void e(boolean var1) {
        this.y = var1;
    }

    public void a(j var1) {
        var1.a("Level seed", new bac(this));
        var1.a("Level generator", new bad(this));
        var1.a("Level generator options", new bae(this));
        var1.a("Level spawn location", new baf(this));
        var1.a("Level time", new bag(this));
        var1.a("Level dimension", new bah(this));
        var1.a("Level storage version", new bai(this));
        var1.a("Level weather", new baj(this));
        var1.a("Level game mode", new bak(this));
    }
}

