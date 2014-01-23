import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class beq extends bdw {
    private final List l;
    private final Map m;

    public beq(bep var1) {
        super(var1.k, var1.l, var1.m, 32, var1.m - 65 + 4, 18);
        this.k = var1;
        this.l = Lists.newArrayList();
        this.m = Maps.newHashMap();

        for (bxf var3 : bep.a(var1).d()) {
            this.m.put(var3.a(), var3);
            this.l.add(var3.a());
        }
    }

    @Override
    protected int b() {
        return this.l.size();
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
        bxf var5 = (bxf)this.m.get(this.l.get(var1));
        bep.a(this.k).a(var5);
        bep.b(this.k).aK = var5.a();
        this.k.k.c();
        this.k.q.a(bep.a(this.k).a() || bep.b(this.k).aL);
        this.k.q.b(bep.a(this.k).b());
        bep.c(this.k).j = bxe.a("gui.done");
        bep.d(this.k).j = bep.b(this.k).c(bcu.G);
        bep.b(this.k).b();
    }

    @Override
    protected boolean a(int var1) {
        return ((String)this.l.get(var1)).equals(bep.a(this.k).c().a());
    }

    @Override
    protected int e() {
        return this.b() * 18;
    }

    @Override
    protected void a() {
        this.k.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5, int var6, int var7) {
        this.k.q.b(true);
        this.k.a(this.k.q, ((bxf)this.m.get(this.l.get(var1))).toString(), this.a / 2, var3 + 1, 16777215);
        this.k.q.b(bep.a(this.k).c().b());
    }
}

