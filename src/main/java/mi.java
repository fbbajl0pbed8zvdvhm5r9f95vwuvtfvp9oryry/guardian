import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.server.MinecraftServer;

public class mi extends bbm {
    private final MinecraftServer a;
    private final Set b = Sets.newHashSet();
    private bbn c;

    public mi(MinecraftServer var1) {
        this.a = var1;
    }

    @Override
    public void a(bbj var1) {
        super.a(var1);
        if (this.b.contains(var1.d())) {
            this.a.ag().a(new it(var1, 0));
        }

        this.b();
    }

    @Override
    public void a(String var1) {
        super.a(var1);
        this.a.ag().a(new it(var1));
        this.b();
    }

    @Override
    public void a(int var1, bbh var2) {
        bbh var3 = this.a(var1);
        super.a(var1, var2);
        if (var3 != var2 && var3 != null) {
            if (this.h(var3) > 0) {
                this.a.ag().a(new ik(var1, var2));
            } else {
                this.g(var3);
            }
        }

        if (var2 != null) {
            if (this.b.contains(var2)) {
                this.a.ag().a(new ik(var1, var2));
            } else {
                this.e(var2);
            }
        }

        this.b();
    }

    @Override
    public boolean a(String var1, String var2) {
        if (super.a(var1, var2)) {
            bbi var3 = this.e(var2);
            this.a.ag().a(new is(var3, Arrays.asList(var1), 3));
            this.b();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void a(String var1, bbi var2) {
        super.a(var1, var2);
        this.a.ag().a(new is(var2, Arrays.asList(var1), 4));
        this.b();
    }

    @Override
    public void a(bbh var1) {
        super.a(var1);
        this.b();
    }

    @Override
    public void b(bbh var1) {
        super.b(var1);
        if (this.b.contains(var1)) {
            this.a.ag().a(new ir(var1, 2));
        }

        this.b();
    }

    @Override
    public void c(bbh var1) {
        super.c(var1);
        if (this.b.contains(var1)) {
            this.g(var1);
        }

        this.b();
    }

    @Override
    public void a(bbi var1) {
        super.a(var1);
        this.a.ag().a(new is(var1, 0));
        this.b();
    }

    @Override
    public void b(bbi var1) {
        super.b(var1);
        this.a.ag().a(new is(var1, 2));
        this.b();
    }

    @Override
    public void c(bbi var1) {
        super.c(var1);
        this.a.ag().a(new is(var1, 1));
        this.b();
    }

    public void a(bbn var1) {
        this.c = var1;
    }

    protected void b() {
        if (this.c != null) {
            this.c.c();
        }
    }

    public List d(bbh var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ir(var1, 0));

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.a(var3) == var1) {
                var2.add(new ik(var3, var1));
            }
        }

        for (bbj var4 : this.i(var1)) {
            var2.add(new it(var4, 0));
        }

        return var2;
    }

    public void e(bbh var1) {
        List var2 = this.d(var1);

        for (np var4 : this.a.ag().a) {
            for (gf var6 : var2) {
                var4.a.a(var6);
            }
        }

        this.b.add(var1);
    }

    public List f(bbh var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new ir(var1, 1));

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.a(var3) == var1) {
                var2.add(new ik(var3, var1));
            }
        }

        return var2;
    }

    public void g(bbh var1) {
        List var2 = this.f(var1);

        for (np var4 : this.a.ag().a) {
            for (gf var6 : var2) {
                var4.a.a(var6);
            }
        }

        this.b.remove(var1);
    }

    public int h(bbh var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.a(var3) == var1) {
                var2++;
            }
        }

        return var2;
    }
}

