import com.google.common.collect.Lists;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aiy extends aif {
    protected aif aE;

    public aiy(int var1, aif var2) {
        super(var1);
        this.aE = var2;
        this.a(var2.ah, true);
        this.ag = var2.ag + " M";
        this.aj = var2.aj;
        this.al = var2.al;
        this.am = var2.am;
        this.an = var2.an;
        this.ao = var2.ao;
        this.ap = var2.ap;
        this.aq = var2.aq;
        this.ar = var2.ar;
        this.ax = var2.ax;
        this.ay = var2.ay;
        this.au = Lists.newArrayList(var2.au);
        this.at = Lists.newArrayList(var2.at);
        this.aw = Lists.newArrayList(var2.aw);
        this.av = Lists.newArrayList(var2.av);
        this.ap = var2.ap;
        this.aq = var2.aq;
        this.an = var2.an + 0.1F;
        this.ao = var2.ao + 0.2F;
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        this.aE.as.a(var1, var2, this, var3);
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        this.aE.a(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public float g() {
        return this.aE.g();
    }

    @Override
    public asf a(Random var1) {
        return this.aE.a(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int c(cw var1) {
        return this.aE.c(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1) {
        return this.aE.b(var1);
    }

    @Override
    public Class l() {
        return this.aE.l();
    }

    @Override
    public boolean a(aif var1) {
        return this.aE.a(var1);
    }

    @Override
    public aih m() {
        return this.aE.m();
    }
}

