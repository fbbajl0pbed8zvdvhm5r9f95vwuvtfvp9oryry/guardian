import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aru extends arr {
    @Override
    public void b() {
        this.c = new aip(aif.x, 0.0F);
        this.g = 1;
        this.e = true;
    }

    @Override
    public aqw c() {
        return new asd(this.b, this.b.I());
    }

    @Override
    public float a(long var1, float var3) {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float[] a(float var1, float var2) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public bbg b(float var1, float var2) {
        int var3 = 10518688;
        float var4 = py.b(var1 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        float var5 = (var3 >> 16 & 0xFF) / 255.0F;
        float var6 = (var3 >> 8 & 0xFF) / 255.0F;
        float var7 = (var3 & 0xFF) / 255.0F;
        var5 *= var4 * 0.0F + 0.15F;
        var6 *= var4 * 0.0F + 0.15F;
        var7 *= var4 * 0.0F + 0.15F;
        return new bbg(var5, var6, var7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean g() {
        return false;
    }

    @Override
    public boolean e() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float f() {
        return 8.0F;
    }

    @Override
    public boolean a(int var1, int var2) {
        return this.b.b(new cw(var1, 0, var2)).o().c();
    }

    @Override
    public cw h() {
        return new cw(100, 50, 0);
    }

    @Override
    public int i() {
        return 50;
    }

    @Override
    public String l() {
        return "The End";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b(int var1, int var2) {
        return true;
    }

    @Override
    public String m() {
        return "_end";
    }
}

