import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class uf {
    private static final Logger a = LogManager.getLogger();
    private List b = Lists.newArrayList();
    private List c = Lists.newArrayList();
    private final pz d;
    private int e;
    private int f = 3;

    public uf(pz var1) {
        this.d = var1;
    }

    public void a(int var1, ue var2) {
        this.b.add(new ug(this, var1, var2));
    }

    public void a(ue var1) {
        Iterator var2 = this.b.iterator();

        while (var2.hasNext()) {
            ug var3 = (ug)var2.next();
            ue var4 = var3.a;
            if (var4 == var1) {
                if (this.c.contains(var3)) {
                    var4.d();
                    this.c.remove(var3);
                }

                var2.remove();
            }
        }
    }

    public void a() {
        ArrayList var1 = Lists.newArrayList();
        if (this.e++ % this.f == 0) {
            for (ug var3 : this.b) {
                boolean var4 = this.c.contains(var3);
                if (var4) {
                    if (this.b(var3) && this.a(var3)) {
                        continue;
                    }

                    var3.a.d();
                    this.c.remove(var3);
                }

                if (this.b(var3) && var3.a.a()) {
                    var1.add(var3);
                    this.c.add(var3);
                }
            }
        } else {
            Iterator var5 = this.c.iterator();

            while (var5.hasNext()) {
                ug var8 = (ug)var5.next();
                if (!var8.a.b()) {
                    var8.a.d();
                    var5.remove();
                }
            }
        }

        this.d.a("goalStart");

        for (ug var9 : var1) {
            this.d.a(var9.a.getClass().getSimpleName());
            var9.a.c();
            this.d.b();
        }

        this.d.b();
        this.d.a("goalTick");

        for (ug var10 : this.c) {
            var10.a.e();
        }

        this.d.b();
    }

    private boolean a(ug var1) {
        this.d.a("canContinue");
        boolean var2 = var1.a.b();
        this.d.b();
        return var2;
    }

    private boolean b(ug var1) {
        this.d.a("canUse");

        for (ug var3 : this.b) {
            if (var3 != var1) {
                if (var1.b >= var3.b) {
                    if (this.c.contains(var3) && !this.a(var1, var3)) {
                        this.d.b();
                        return false;
                    }
                } else if (this.c.contains(var3) && !var3.a.i()) {
                    this.d.b();
                    return false;
                }
            }
        }

        this.d.b();
        return true;
    }

    private boolean a(ug var1, ug var2) {
        return (var1.a.j() & var2.a.j()) == 0;
    }
}

