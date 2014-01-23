import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;

public class avo extends awl {
    private List e;
    private boolean f;
    private ahg[] g = new ahg[3];
    private double h = 32.0;
    private int i = 3;

    public avo() {
        this.e = Lists.newArrayList();

        for (aif var4 : aif.n()) {
            if (var4 != null && var4.an > 0.0F) {
                this.e.add(var4);
            }
        }
    }

    public avo(Map var1) {
        this();

        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("distance")) {
                this.h = py.a((String)var3.getValue(), this.h, 1.0);
            } else if (((String)var3.getKey()).equals("count")) {
                this.g = new ahg[py.a((String)var3.getValue(), this.g.length, 1)];
            } else if (((String)var3.getKey()).equals("spread")) {
                this.i = py.a((String)var3.getValue(), this.i, 1);
            }
        }
    }

    @Override
    public String a() {
        return "Stronghold";
    }

    @Override
    protected boolean a(int var1, int var2) {
        if (!this.f) {
            Random var3 = new Random();
            var3.setSeed(this.c.I());
            double var4 = var3.nextDouble() * Math.PI * 2.0;
            int var6 = 1;

            for (int var7 = 0; var7 < this.g.length; var7++) {
                double var8 = (1.25 * var6 + var3.nextDouble()) * (this.h * var6);
                int var10 = (int)Math.round(Math.cos(var4) * var8);
                int var11 = (int)Math.round(Math.sin(var4) * var8);
                cw var12 = this.c.v().a((var10 << 4) + 8, (var11 << 4) + 8, 112, this.e, var3);
                if (var12 != null) {
                    var10 = var12.n() >> 4;
                    var11 = var12.p() >> 4;
                }

                this.g[var7] = new ahg(var10, var11);
                var4 += (Math.PI * 2) * var6 / this.i;
                if (var7 == this.i) {
                    var6 += 2 + var3.nextInt(5);
                    this.i = this.i + 1 + var3.nextInt(2);
                }
            }

            this.f = true;
        }

        for (ahg var15 : this.g) {
            if (var1 == var15.a && var2 == var15.b) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected List q_() {
        ArrayList var1 = Lists.newArrayList();

        for (ahg var5 : this.g) {
            if (var5 != null) {
                var1.add(var5.a(64));
            }
        }

        return var1;
    }

    @Override
    protected awu b(int var1, int var2) {
        avp var3 = new avp(this.c, this.b, var1, var2);

        while (var3.b().isEmpty() || ((awg)var3.b().get(0)).b == null) {
            var3 = new avp(this.c, this.b, var1, var2);
        }

        return var3;
    }
}

