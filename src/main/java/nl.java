import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class nl implements aqw {
    private static final Logger b = LogManager.getLogger();
    private Set c = Sets.newHashSet();
    private aqz d;
    private aqw e;
    private arf f;
    public boolean a = true;
    private pu g = new pu();
    private List h = Lists.newArrayList();
    private nm i;

    public nl(nm var1, arf var2, aqw var3) {
        this.d = new aqy(var1, 0, 0);
        this.i = var1;
        this.f = var2;
        this.e = var3;
    }

    @Override
    public boolean a(int var1, int var2) {
        return this.g.b(ahg.a(var1, var2));
    }

    public List a() {
        return this.h;
    }

    public void b(int var1, int var2) {
        if (this.i.s.e()) {
            cw var3 = this.i.L();
            int var4 = var1 * 16 + 8 - var3.n();
            int var5 = var2 * 16 + 8 - var3.p();
            short var6 = 128;
            if (var4 < -var6 || var4 > var6 || var5 < -var6 || var5 > var6) {
                this.c.add(ahg.a(var1, var2));
            }
        } else {
            this.c.add(ahg.a(var1, var2));
        }
    }

    public void b() {
        for (aqz var2 : this.h) {
            this.b(var2.a, var2.b);
        }
    }

    @Override
    public aqz c(int var1, int var2) {
        long var3 = ahg.a(var1, var2);
        this.c.remove(var3);
        aqz var5 = (aqz)this.g.a(var3);
        if (var5 == null) {
            var5 = this.f(var1, var2);
            if (var5 == null) {
                if (this.e == null) {
                    var5 = this.d;
                } else {
                    try {
                        var5 = this.e.d(var1, var2);
                    } catch (Throwable var9) {
                        b var7 = b.a(var9, "Exception generating new chunk");
                        j var8 = var7.a("Chunk to be generated");
                        var8.a("Location", String.format("%d,%d", var1, var2));
                        var8.a("Position hash", var3);
                        var8.a("Generator", this.e.f());
                        throw new q(var7);
                    }
                }
            }

            this.g.a(var3, var5);
            this.h.add(var5);
            var5.c();
            var5.a(this, this, var1, var2);
        }

        return var5;
    }

    @Override
    public aqz d(int var1, int var2) {
        aqz var3 = (aqz)this.g.a(ahg.a(var1, var2));
        if (var3 == null) {
            return !this.i.ad() && !this.a ? this.d : this.c(var1, var2);
        } else {
            return var3;
        }
    }

    private aqz f(int var1, int var2) {
        if (this.f == null) {
            return null;
        }

        try {
            aqz var3 = this.f.a(this.i, var1, var2);
            if (var3 != null) {
                var3.b(this.i.J());
                if (this.e != null) {
                    this.e.e(var1, var2);
                }
            }

            return var3;
        } catch (Exception var4) {
            b.error("Couldn't load chunk", var4);
            return null;
        }
    }

    private void a(aqz var1) {
        if (this.f != null) {
            try {
                this.f.b(this.i, var1);
            } catch (Exception var3) {
                b.error("Couldn't save entities", var3);
            }
        }
    }

    private void b(aqz var1) {
        if (this.f != null) {
            try {
                var1.b(this.i.J());
                this.f.a(this.i, var1);
            } catch (IOException var3) {
                b.error("Couldn't save chunk", var3);
            } catch (ahs var4) {
                b.error("Couldn't save chunk; already in use by another instance of Minecraft?", var4);
            }
        }
    }

    @Override
    public void a(aqw var1, int var2, int var3) {
        aqz var4 = this.d(var2, var3);
        if (!var4.t()) {
            var4.n();
            if (this.e != null) {
                this.e.a(var1, var2, var3);
                var4.e();
            }
        }
    }

    @Override
    public boolean a(boolean var1, qb var2) {
        int var3 = 0;

        for (int var4 = 0; var4 < this.h.size(); var4++) {
            aqz var5 = (aqz)this.h.get(var4);
            if (var1) {
                this.a(var5);
            }

            if (var5.a(var1)) {
                this.b(var5);
                var5.f(false);
                if (++var3 == 24 && !var1) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void c() {
        if (this.f != null) {
            this.f.b();
        }
    }

    @Override
    public boolean d() {
        if (!this.i.c) {
            for (int var1 = 0; var1 < 100; var1++) {
                if (!this.c.isEmpty()) {
                    Long var2 = (Long)this.c.iterator().next();
                    aqz var3 = (aqz)this.g.a(var2);
                    if (var3 != null) {
                        var3.d();
                        this.b(var3);
                        this.a(var3);
                        this.g.d(var2);
                        this.h.remove(var3);
                    }

                    this.c.remove(var2);
                }
            }

            if (this.f != null) {
                this.f.a();
            }
        }

        return this.e.d();
    }

    @Override
    public boolean e() {
        return !this.i.c;
    }

    @Override
    public String f() {
        return "ServerChunkCache: " + this.g.a() + " Drop: " + this.c.size();
    }

    @Override
    public List a(st var1, cw var2) {
        return this.e.a(var1, var2);
    }

    @Override
    public cw a(ahn var1, String var2, cw var3) {
        return this.e.a(var1, var2, var3);
    }

    @Override
    public int g() {
        return this.g.a();
    }

    @Override
    public void e(int var1, int var2) {
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

