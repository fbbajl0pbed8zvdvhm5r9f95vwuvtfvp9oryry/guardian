import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;

public abstract class awu {
    protected LinkedList a = new LinkedList();
    protected atz b;
    private int c;
    private int d;

    public awu() {
    }

    public awu(int var1, int var2) {
        this.c = var1;
        this.d = var2;
    }

    public atz a() {
        return this.b;
    }

    public LinkedList b() {
        return this.a;
    }

    public void a(ahn var1, Random var2, atz var3) {
        Iterator var4 = this.a.iterator();

        while (var4.hasNext()) {
            awr var5 = (awr)var4.next();
            if (var5.c().a(var3) && !var5.a(var1, var2, var3)) {
                var4.remove();
            }
        }
    }

    protected void c() {
        this.b = atz.a();

        for (awr var2 : this.a) {
            this.b.b(var2.c());
        }
    }

    public ea a(int var1, int var2) {
        ea var3 = new ea();
        var3.a("id", awp.a(this));
        var3.a("ChunkX", var1);
        var3.a("ChunkZ", var2);
        var3.a("BB", this.b.g());
        ei var4 = new ei();

        for (awr var6 : this.a) {
            var4.a(var6.b());
        }

        var3.a("Children", var4);
        this.a(var3);
        return var3;
    }

    public void a(ea var1) {
    }

    public void a(ahn var1, ea var2) {
        this.c = var2.f("ChunkX");
        this.d = var2.f("ChunkZ");
        if (var2.c("BB")) {
            this.b = new atz(var2.l("BB"));
        }

        ei var3 = var2.c("Children", 10);

        for (int var4 = 0; var4 < var3.c(); var4++) {
            this.a.add(awp.b(var3.b(var4), var1));
        }

        this.b(var2);
    }

    public void b(ea var1) {
    }

    protected void a(ahn var1, Random var2, int var3) {
        int var4 = 63 - var3;
        int var5 = this.b.d() + 1;
        if (var5 < var4) {
            var5 += var2.nextInt(var4 - var5);
        }

        int var6 = var5 - this.b.e;
        this.b.a(0, var6, 0);

        for (awr var8 : this.a) {
            var8.c().a(0, var6, 0);
        }
    }

    protected void a(ahn var1, Random var2, int var3, int var4) {
        int var5 = var4 - var3 + 1 - this.b.d();
        int var6 = 1;
        if (var5 > 1) {
            var6 = var3 + var2.nextInt(var5);
        } else {
            var6 = var3;
        }

        int var7 = var6 - this.b.b;
        this.b.a(0, var7, 0);

        for (awr var9 : this.a) {
            var9.c().a(0, var7, 0);
        }
    }

    public boolean d() {
        return true;
    }

    public int e() {
        return this.c;
    }

    public int f() {
        return this.d;
    }
}

