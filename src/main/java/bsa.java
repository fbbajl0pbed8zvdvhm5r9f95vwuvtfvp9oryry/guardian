import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsa {
    private Map m = Maps.newHashMap();
    public static bsa a = new bsa();
    private bdc n;
    public static double b;
    public static double c;
    public static double d;
    public bvx e;
    public ahn f;
    public sr g;
    public float h;
    public float i;
    public double j;
    public double k;
    public double l;

    private bsa() {
        this.m.put(aqm.class, new bsh());
        this.m.put(aqj.class, new bsf());
        this.m.put(aqu.class, new bsg());
        this.m.put(apu.class, new bsc());
        this.m.put(aqd.class, new bse());
        this.m.put(aqc.class, new bsd());
        this.m.put(aqo.class, new bsk());
        this.m.put(apo.class, new brz());
        this.m.put(aqn.class, new bsi());

        for (bsb var2 : this.m.values()) {
            var2.a(this);
        }
    }

    public bsb a(Class var1) {
        bsb var2 = (bsb)this.m.get(var1);
        if (var2 == null && var1 != app.class) {
            var2 = this.a(var1.getSuperclass());
            this.m.put(var1, var2);
        }

        return var2;
    }

    public boolean a(app var1) {
        return this.b(var1) != null;
    }

    public bsb b(app var1) {
        return var1 == null ? null : this.a(var1.getClass());
    }

    public void a(ahn var1, bvx var2, bdc var3, sr var4, float var5) {
        if (this.f != var1) {
            this.a(var1);
        }

        this.e = var2;
        this.g = var4;
        this.n = var3;
        this.h = var4.A + (var4.y - var4.A) * var5;
        this.i = var4.B + (var4.z - var4.B) * var5;
        this.j = var4.S + (var4.s - var4.S) * var5;
        this.k = var4.T + (var4.t - var4.T) * var5;
        this.l = var4.U + (var4.u - var4.U) * var5;
    }

    public void a(app var1, float var2) {
        if (var1.a(this.j, this.k, this.l) < var1.t()) {
            int var3 = this.f.b(var1.w(), 0);
            int var4 = var3 % 65536;
            int var5 = var3 / 65536;
            cbj.a(cbj.c, var4 / 1.0F, var5 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            cw var6 = var1.w();
            this.a(var1, var6.n() - b, var6.o() - c, var6.p() - d, var2);
        }
    }

    public void a(app var1, double var2, double var4, double var6, float var8) {
        bsb var9 = this.b(var1);
        if (var9 != null) {
            try {
                var9.a(var1, var2, var4, var6, var8);
            } catch (Throwable var13) {
                b var11 = b.a(var13, "Rendering Block Entity");
                j var12 = var11.a("Block Entity Details");
                var1.a(var12);
                throw new q(var11);
            }
        }
    }

    public void a(ahn var1) {
        this.f = var1;

        for (bsb var3 : this.m.values()) {
            if (var3 != null) {
                var3.a(var1);
            }
        }
    }

    public bdc a() {
        return this.n;
    }
}

