import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xu extends xk {
    private final ahc a = new xv(this);

    public xu(ahn var1) {
        super(var1);
    }

    public xu(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public xm r() {
        return xm.e;
    }

    @Override
    public aju t() {
        return ajz.ac;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        this.a.a(var1);
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        this.a.b(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        this.a.b(var1);
    }

    @Override
    public void m_() {
        super.m_();
        this.a.c();
    }

    @Environment(EnvType.CLIENT)
    public ahc e() {
        return this.a;
    }
}

