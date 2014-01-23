import com.google.common.collect.Lists;
import java.util.List;

class nk {
    private final List b;
    private final ahg c;
    private short[] d;
    private int e;
    private int f;
    private long g;

    public nk(nj var1, int var2, int var3) {
        this.a = var1;
        this.b = Lists.newArrayList();
        this.d = new short[64];
        this.c = new ahg(var2, var3);
        var1.a().b.c(var2, var3);
    }

    public void a(np var1) {
        if (this.b.contains(var1)) {
            nj.c().debug("Failed to add player. {} already is in chunk {}, {}", var1, this.c.a, this.c.b);
        } else {
            if (this.b.isEmpty()) {
                this.g = nj.a(this.a).J();
            }

            this.b.add(var1);
            var1.f.add(this.c);
        }
    }

    public void b(np var1) {
        if (this.b.contains(var1)) {
            aqz var2 = nj.a(this.a).b(this.c.a, this.c.b);
            if (var2.i()) {
                var1.a.a(new hl(var2, true, 0));
            }

            this.b.remove(var1);
            var1.f.remove(this.c);
            if (this.b.isEmpty()) {
                long var3 = this.c.a + 2147483647L | this.c.b + 2147483647L << 32;
                this.a(var2);
                nj.b(this.a).d(var3);
                nj.c(this.a).remove(this);
                if (this.e > 0) {
                    nj.d(this.a).remove(this);
                }

                this.a.a().b.b(this.c.a, this.c.b);
            }
        }
    }

    public void a() {
        this.a(nj.a(this.a).b(this.c.a, this.c.b));
    }

    private void a(aqz var1) {
        var1.c(var1.w() + nj.a(this.a).J() - this.g);
        this.g = nj.a(this.a).J();
    }

    public void a(int var1, int var2, int var3) {
        if (this.e == 0) {
            nj.d(this.a).add(this);
        }

        this.f |= 1 << (var2 >> 4);
        if (this.e < 64) {
            short var4 = (short)(var1 << 12 | var3 << 8 | var2);

            for (int var5 = 0; var5 < this.e; var5++) {
                if (this.d[var5] == var4) {
                    return;
                }
            }

            this.d[this.e++] = var4;
        }
    }

    public void a(gf var1) {
        for (int var2 = 0; var2 < this.b.size(); var2++) {
            np var3 = (np)this.b.get(var2);
            if (!var3.f.contains(this.c)) {
                var3.a.a(var1);
            }
        }
    }

    public void b() {
        if (this.e != 0) {
            if (this.e == 1) {
                int var1 = (this.d[0] >> 12 & 15) + this.c.a * 16;
                int var2 = this.d[0] & 255;
                int var3 = (this.d[0] >> 8 & 15) + this.c.b * 16;
                cw var4 = new cw(var1, var2, var3);
                this.a(new gu(nj.a(this.a), var4));
                if (nj.a(this.a).c(var4).v()) {
                    this.a(nj.a(this.a).r(var4));
                }
            } else if (this.e == 64) {
                int var7 = this.c.a * 16;
                int var9 = this.c.b * 16;
                this.a(new hl(nj.a(this.a).b(this.c.a, this.c.b), false, this.f));

                for (int var11 = 0; var11 < 16; var11++) {
                    if ((this.f & 1 << var11) != 0) {
                        int var13 = var11 << 4;
                        List var5 = nj.a(this.a).a(var7, var13, var9, var7 + 16, var13 + 16, var9 + 16);

                        for (int var6 = 0; var6 < var5.size(); var6++) {
                            this.a((app)var5.get(var6));
                        }
                    }
                }
            } else {
                this.a(new gy(this.e, this.d, nj.a(this.a).b(this.c.a, this.c.b)));

                for (int var8 = 0; var8 < this.e; var8++) {
                    int var10 = (this.d[var8] >> 12 & 15) + this.c.a * 16;
                    int var12 = this.d[var8] & 255;
                    int var14 = (this.d[var8] >> 8 & 15) + this.c.b * 16;
                    cw var15 = new cw(var10, var12, var14);
                    if (nj.a(this.a).c(var15).v()) {
                        this.a(nj.a(this.a).r(var15));
                    }
                }
            }

            this.e = 0;
            this.f = 0;
        }
    }

    private void a(app var1) {
        if (var1 != null) {
            gf var2 = var1.s();
            if (var2 != null) {
                this.a(var2);
            }
        }
    }
}

