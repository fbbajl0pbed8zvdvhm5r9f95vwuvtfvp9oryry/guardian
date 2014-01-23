import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ars extends arr {
    @Override
    public void b() {
        this.c = new aip(aif.w, 0.0F);
        this.d = true;
        this.e = true;
        this.g = -1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbg b(float var1, float var2) {
        return new bbg(0.2F, 0.03F, 0.03F);
    }

    @Override
    protected void a() {
        float var1 = 0.1F;

        for (int var2 = 0; var2 <= 15; var2++) {
            float var3 = 1.0F - var2 / 15.0F;
            this.f[var2] = (1.0F - var3) / (var3 * 3.0F + 1.0F) * (1.0F - var1) + var1;
        }
    }

    @Override
    public aqw c() {
        return new ary(this.b, this.b.I());
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean a(int var1, int var2) {
        return false;
    }

    @Override
    public float a(long var1, float var3) {
        return 0.5F;
    }

    @Override
    public boolean e() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b(int var1, int var2) {
        return true;
    }

    @Override
    public String l() {
        return "Nether";
    }

    @Override
    public String m() {
        return "_nether";
    }
}

