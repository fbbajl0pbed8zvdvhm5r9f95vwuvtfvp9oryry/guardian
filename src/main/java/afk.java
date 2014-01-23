import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;

public class afk {
    private static final afk a = new afk();
    private Map b = Maps.newHashMap();
    private Map c = Maps.newHashMap();

    public static afk a() {
        return a;
    }

    private afk() {
        this.a(ajz.p, new ado(adp.j), 0.7F);
        this.a(ajz.o, new ado(adp.k), 1.0F);
        this.a(ajz.ag, new ado(adp.i), 1.0F);
        this.a(ajz.m, new ado(ajz.w), 0.1F);
        this.a(adp.al, new ado(adp.am), 0.35F);
        this.a(adp.bd, new ado(adp.be), 0.35F);
        this.a(adp.bf, new ado(adp.bg), 0.35F);
        this.a(ajz.e, new ado(ajz.b), 0.1F);
        this.a(adp.aD, new ado(adp.aC), 0.3F);
        this.a(ajz.aG, new ado(ajz.ch), 0.35F);
        this.a(ajz.aF, new ado(adp.aR, 1, 2), 0.2F);
        this.a(ajz.r, new ado(adp.h, 1, 1), 0.15F);
        this.a(ajz.s, new ado(adp.h, 1, 1), 0.15F);
        this.a(ajz.bA, new ado(adp.bC), 1.0F);
        this.a(adp.bG, new ado(adp.bH), 0.35F);
        this.a(ajz.aL, new ado(adp.bT), 0.1F);

        for (adf var4 : adf.values()) {
            if (var4.i()) {
                this.a(new ado(adp.aP, 1, var4.a()), new ado(adp.aQ, 1, var4.a()), 0.35F);
            }
        }

        this.a(ajz.q, new ado(adp.h), 0.1F);
        this.a(ajz.ax, new ado(adp.ax), 0.7F);
        this.a(ajz.x, new ado(adp.aR, 1, 4), 0.2F);
        this.a(ajz.bY, new ado(adp.bU), 0.2F);
    }

    public void a(aju var1, ado var2, float var3) {
        this.a(adm.a(var1), var2, var3);
    }

    public void a(adm var1, ado var2, float var3) {
        this.a(new ado(var1, 1, 32767), var2, var3);
    }

    public void a(ado var1, ado var2, float var3) {
        this.b.put(var1, var2);
        this.c.put(var2, var3);
    }

    public ado a(ado var1) {
        for (Entry var3 : this.b.entrySet()) {
            if (this.a(var1, (ado)var3.getKey())) {
                return (ado)var3.getValue();
            }
        }

        return null;
    }

    private boolean a(ado var1, ado var2) {
        return var2.b() == var1.b() && (var2.k() == 32767 || var2.k() == var1.k());
    }

    public Map b() {
        return this.b;
    }

    public float b(ado var1) {
        for (Entry var3 : this.c.entrySet()) {
            if (this.a(var1, (ado)var3.getKey())) {
                return (Float)var3.getValue();
            }
        }

        return 0.0F;
    }
}

