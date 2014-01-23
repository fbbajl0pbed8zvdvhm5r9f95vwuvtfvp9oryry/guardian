import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class arc {
    private int a;
    private int b;
    private int c;
    private byte[] d;
    private aqx e;
    private aqx f;
    private aqx g;
    private aqx h;

    public arc(int var1, boolean var2) {
        this.a = var1;
        this.d = new byte[4096];
        this.f = new aqx(this.d.length, 4);
        this.g = new aqx(this.d.length, 4);
        if (var2) {
            this.h = new aqx(this.d.length, 4);
        }
    }

    public aju a(int var1, int var2, int var3) {
        int var4 = this.d[var2 << 8 | var3 << 4 | var1] & 255;
        if (this.e != null) {
            var4 |= this.e.a(var1, var2, var3) << 8;
        }

        return aju.e(var4);
    }

    public void a(int var1, int var2, int var3, aju var4) {
        int var5 = this.d[var2 << 8 | var3 << 4 | var1] & 255;
        if (this.e != null) {
            var5 |= this.e.a(var1, var2, var3) << 8;
        }

        aju var6 = aju.e(var5);
        if (var6 != ajz.a) {
            this.b--;
            if (var6.u()) {
                this.c--;
            }
        }

        if (var4 != ajz.a) {
            this.b++;
            if (var4.u()) {
                this.c++;
            }
        }

        int var7 = aju.b(var4);
        this.d[var2 << 8 | var3 << 4 | var1] = (byte)(var7 & 0xFF);
        if (var7 > 255) {
            if (this.e == null) {
                this.e = new aqx(this.d.length, 4);
            }

            this.e.a(var1, var2, var3, (var7 & 3840) >> 8);
        } else if (this.e != null) {
            this.e.a(var1, var2, var3, 0);
        }
    }

    public int b(int var1, int var2, int var3) {
        return this.f.a(var1, var2, var3);
    }

    public void a(int var1, int var2, int var3, int var4) {
        this.f.a(var1, var2, var3, var4);
    }

    public boolean a() {
        return this.b == 0;
    }

    public boolean b() {
        return this.c > 0;
    }

    public int d() {
        return this.a;
    }

    public void b(int var1, int var2, int var3, int var4) {
        this.h.a(var1, var2, var3, var4);
    }

    public int c(int var1, int var2, int var3) {
        return this.h.a(var1, var2, var3);
    }

    public void c(int var1, int var2, int var3, int var4) {
        this.g.a(var1, var2, var3, var4);
    }

    public int d(int var1, int var2, int var3) {
        return this.g.a(var1, var2, var3);
    }

    public void e() {
        this.b = 0;
        this.c = 0;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    aju var4 = this.a(var1, var2, var3);
                    if (var4 != ajz.a) {
                        this.b++;
                        if (var4.u()) {
                            this.c++;
                        }
                    }
                }
            }
        }
    }

    public byte[] g() {
        return this.d;
    }

    @Environment(EnvType.CLIENT)
    public void h() {
        this.e = null;
    }

    public aqx i() {
        return this.e;
    }

    public aqx j() {
        return this.f;
    }

    public aqx k() {
        return this.g;
    }

    public aqx l() {
        return this.h;
    }

    public void a(byte[] var1) {
        this.d = var1;
    }

    public void a(aqx var1) {
        this.e = var1;
    }

    public void b(aqx var1) {
        this.f = var1;
    }

    public void c(aqx var1) {
        this.g = var1;
    }

    public void d(aqx var1) {
        this.h = var1;
    }

    @Environment(EnvType.CLIENT)
    public aqx m() {
        this.e = new aqx(this.d.length, 4);
        return this.e;
    }
}

