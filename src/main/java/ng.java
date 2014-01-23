import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ng {
    private static final Logger a = LogManager.getLogger();
    private final nm b;
    private Set c = Sets.newHashSet();
    private pq d = new pq();
    private int e;

    public ng(nm var1) {
        this.b = var1;
        this.e = var1.r().ag().a();
    }

    public void a(ru var1) {
        if (var1 instanceof np) {
            this.a(var1, 512, 2);
            np var2 = (np)var1;

            for (nr var4 : this.c) {
                if (var4.a != var2) {
                    var4.b(var2);
                }
            }
        } else if (var1 instanceof xd) {
            this.a(var1, 64, 5, true);
        } else if (var1 instanceof zm) {
            this.a(var1, 64, 20, false);
        } else if (var1 instanceof zs) {
            this.a(var1, 64, 10, false);
        } else if (var1 instanceof zo) {
            this.a(var1, 64, 10, false);
        } else if (var1 instanceof zt) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof zw) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof zn) {
            this.a(var1, 64, 4, true);
        } else if (var1 instanceof zv) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof zy) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof zx) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof zp) {
            this.a(var1, 64, 10, true);
        } else if (var1 instanceof xj) {
            this.a(var1, 64, 20, true);
        } else if (var1 instanceof xk) {
            this.a(var1, 80, 3, true);
        } else if (var1 instanceof xh) {
            this.a(var1, 80, 3, true);
        } else if (var1 instanceof wr) {
            this.a(var1, 64, 3, true);
        } else if (var1 instanceof xb) {
            this.a(var1, 80, 3, false);
        } else if (var1 instanceof wd) {
            this.a(var1, 80, 3, false);
        } else if (var1 instanceof rs) {
            this.a(var1, 80, 3, true);
        } else if (var1 instanceof wz) {
            this.a(var1, 160, 3, true);
        } else if (var1 instanceof xx) {
            this.a(var1, 160, 10, true);
        } else if (var1 instanceof xi) {
            this.a(var1, 160, 20, true);
        } else if (var1 instanceof so) {
            this.a(var1, 160, Integer.MAX_VALUE, false);
        } else if (var1 instanceof sm) {
            this.a(var1, 160, 20, true);
        } else if (var1 instanceof wy) {
            this.a(var1, 256, Integer.MAX_VALUE, false);
        }
    }

    public void a(ru var1, int var2, int var3) {
        this.a(var1, var2, var3, false);
    }

    public void a(ru var1, int var2, int var3, boolean var4) {
        if (var2 > this.e) {
            var2 = this.e;
        }

        try {
            if (this.d.b(var1.A())) {
                throw new IllegalStateException("Entity is already tracked!");
            }

            nr var5 = new nr(var1, var2, var3, var4);
            this.c.add(var5);
            this.d.a(var1.A(), var5);
            var5.b(this.b.i);
        } catch (Throwable var11) {
            b var6 = b.a(var11, "Adding entity to track");
            j var7 = var6.a("Entity To Track");
            var7.a("Tracking range", var2 + " blocks");
            var7.a("Update interval", new nh(this, var3));
            var1.a(var7);
            j var8 = var6.a("Entity That Is Already Tracked");
            ((nr)this.d.a(var1.A())).a.a(var8);

            try {
                throw new q(var6);
            } catch (q var10) {
                a.error("\"Silently\" catching entity tracking error.", var10);
            }
        }
    }

    public void b(ru var1) {
        if (var1 instanceof np) {
            np var2 = (np)var1;

            for (nr var4 : this.c) {
                var4.a(var2);
            }
        }

        nr var5 = (nr)this.d.d(var1.A());
        if (var5 != null) {
            this.c.remove(var5);
            var5.a();
        }
    }

    public void a() {
        ArrayList var1 = Lists.newArrayList();

        for (nr var3 : this.c) {
            var3.a(this.b.i);
            if (var3.n && var3.a instanceof np) {
                var1.add((np)var3.a);
            }
        }

        for (int var6 = 0; var6 < var1.size(); var6++) {
            np var7 = (np)var1.get(var6);

            for (nr var5 : this.c) {
                if (var5.a != var7) {
                    var5.b(var7);
                }
            }
        }
    }

    public void a(ru var1, gf var2) {
        nr var3 = (nr)this.d.a(var1.A());
        if (var3 != null) {
            var3.a(var2);
        }
    }

    public void b(ru var1, gf var2) {
        nr var3 = (nr)this.d.a(var1.A());
        if (var3 != null) {
            var3.b(var2);
        }
    }

    public void a(np var1) {
        for (nr var3 : this.c) {
            var3.c(var1);
        }
    }

    public void a(np var1, aqz var2) {
        for (nr var4 : this.c) {
            if (var4.a != var1 && var4.a.ah == var2.a && var4.a.aj == var2.b) {
                var4.b(var1);
            }
        }
    }
}

