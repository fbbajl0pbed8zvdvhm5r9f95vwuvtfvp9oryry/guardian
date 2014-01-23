public class ayc {
    public static final ayc a = new aya(aye.b);
    public static final ayc b = new ayc(aye.c);
    public static final ayc c = new ayc(aye.l);
    public static final ayc d = new ayc(aye.o).g();
    public static final ayc e = new ayc(aye.m).f();
    public static final ayc f = new ayc(aye.h).f();
    public static final ayc g = new ayc(aye.h).f().o();
    public static final ayc h = new ayb(aye.n).n();
    public static final ayc i = new ayb(aye.f).n();
    public static final ayc j = new ayc(aye.i).g().s().n();
    public static final ayc k = new axz(aye.i).n();
    public static final ayc l = new axz(aye.i).g().n().i();
    public static final ayc m = new ayc(aye.e);
    public static final ayc n = new ayc(aye.e).g();
    public static final ayc o = new aya(aye.b).n();
    public static final ayc p = new ayc(aye.d);
    public static final ayc q = new axz(aye.b).n();
    public static final ayc r = new axz(aye.e).g();
    public static final ayc s = new ayc(aye.b).s().p();
    public static final ayc t = new ayc(aye.b).p();
    public static final ayc u = new ayc(aye.f).g().s();
    public static final ayc v = new ayc(aye.i).n();
    public static final ayc w = new ayc(aye.g).s().p();
    public static final ayc x = new ayc(aye.g).p();
    public static final ayc y = new axz(aye.j).i().s().f().n();
    public static final ayc z = new ayc(aye.j).f();
    public static final ayc A = new ayc(aye.i).s().n();
    public static final ayc B = new ayc(aye.k);
    public static final ayc C = new ayc(aye.i).n();
    public static final ayc D = new ayc(aye.i).n();
    public static final ayc E = new ayf(aye.b).o();
    public static final ayc F = new ayc(aye.b).n();
    public static final ayc G = new ayd(aye.e).f().n();
    public static final ayc H = new ayc(aye.m).o();
    private boolean I;
    private boolean J;
    private boolean K;
    private final aye L;
    private boolean M = true;
    private int N;
    private boolean O;

    public ayc(aye var1) {
        this.L = var1;
    }

    public boolean d() {
        return false;
    }

    public boolean a() {
        return true;
    }

    public boolean b() {
        return true;
    }

    public boolean c() {
        return true;
    }

    private ayc s() {
        this.K = true;
        return this;
    }

    protected ayc f() {
        this.M = false;
        return this;
    }

    protected ayc g() {
        this.I = true;
        return this;
    }

    public boolean h() {
        return this.I;
    }

    public ayc i() {
        this.J = true;
        return this;
    }

    public boolean j() {
        return this.J;
    }

    public boolean k() {
        return this.K ? false : this.c();
    }

    public boolean l() {
        return this.M;
    }

    public int m() {
        return this.N;
    }

    protected ayc n() {
        this.N = 1;
        return this;
    }

    protected ayc o() {
        this.N = 2;
        return this;
    }

    protected ayc p() {
        this.O = true;
        return this;
    }

    public aye r() {
        return this.L;
    }
}

