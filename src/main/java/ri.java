public class ri {
    public static ri a = new ri("inFire").n();
    public static ri b = new ri("onFire").k().n();
    public static ri c = new ri("lava").n();
    public static ri d = new ri("inWall").k();
    public static ri e = new ri("drown").k();
    public static ri f = new ri("starve").k().m();
    public static ri g = new ri("cactus");
    public static ri h = new ri("fall").k();
    public static ri i = new ri("outOfWorld").k().l();
    public static ri j = new ri("generic").k();
    public static ri k = new ri("magic").k().t();
    public static ri l = new ri("wither").k();
    public static ri m = new ri("anvil");
    public static ri n = new ri("fallingBlock");
    private boolean p;
    private boolean q;
    private boolean r;
    private float s = 0.3F;
    private boolean t;
    private boolean u;
    private boolean v;
    private boolean w;
    private boolean x;
    public String o;

    public static ri a(sr var0) {
        return new rj("mob", var0);
    }

    public static ri a(zh var0) {
        return new rj("player", var0);
    }

    public static ri a(zm var0, ru var1) {
        return new rk("arrow", var0, var1).b();
    }

    public static ri a(zo var0, ru var1) {
        return var1 == null ? new rk("onFire", var0, var0).n().b() : new rk("fireball", var0, var1).n().b();
    }

    public static ri a(ru var0, ru var1) {
        return new rk("thrown", var0, var1).b();
    }

    public static ri b(ru var0, ru var1) {
        return new rk("indirectMagic", var0, var1).k().t();
    }

    public static ri a(ru var0) {
        return new rj("thorns", var0).t();
    }

    public static ri a(ahi var0) {
        return var0 != null && var0.c() != null ? new rj("explosion.player", var0.c()).q().d() : new ri("explosion").q().d();
    }

    public boolean a() {
        return this.u;
    }

    public ri b() {
        this.u = true;
        return this;
    }

    public boolean c() {
        return this.x;
    }

    public ri d() {
        this.x = true;
        return this;
    }

    public boolean e() {
        return this.p;
    }

    public float f() {
        return this.s;
    }

    public boolean g() {
        return this.q;
    }

    public boolean h() {
        return this.r;
    }

    protected ri(String var1) {
        this.o = var1;
    }

    public ru i() {
        return this.j();
    }

    public ru j() {
        return null;
    }

    protected ri k() {
        this.p = true;
        this.s = 0.0F;
        return this;
    }

    protected ri l() {
        this.q = true;
        return this;
    }

    protected ri m() {
        this.r = true;
        this.s = 0.0F;
        return this;
    }

    protected ri n() {
        this.t = true;
        return this;
    }

    public fv b(sr var1) {
        sr var2 = var1.ba();
        String var3 = "death.attack." + this.o;
        String var4 = var3 + ".player";
        return var2 != null && dw.c(var4) ? new gd(var4, var1.c_(), var2.c_()) : new gd(var3, var1.c_());
    }

    public boolean o() {
        return this.t;
    }

    public String p() {
        return this.o;
    }

    public ri q() {
        this.v = true;
        return this;
    }

    public boolean r() {
        return this.v;
    }

    public boolean s() {
        return this.w;
    }

    public ri t() {
        this.w = true;
        return this;
    }
}

