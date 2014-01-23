import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bhc extends bgh {
    private static final bwp u = new bwp("textures/gui/container/furnace.png");
    private final zf v;
    private qq w;

    public bhc(zf var1, qq var2) {
        super(new aav(var1, var2));
        this.v = var1;
        this.w = var2;
    }

    @Override
    protected void b(int var1, int var2) {
        String var3 = this.w.c_().c();
        this.q.b(var3, this.f / 2 - this.q.a(var3) / 2, 6, 4210752);
        this.q.b(this.v.c_().c(), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(u);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
        if (aqf.a(this.w)) {
            int var6 = this.e(13);
            this.b(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
        }

        int var7 = this.d(24);
        this.b(var4 + 79, var5 + 34, 176, 14, var7 + 1, 16);
    }

    private int d(int var1) {
        int var2 = this.w.a_(2);
        int var3 = this.w.a_(3);
        return var3 != 0 && var2 != 0 ? var2 * var1 / var3 : 0;
    }

    private int e(int var1) {
        int var2 = this.w.a_(1);
        if (var2 == 0) {
            var2 = 200;
        }

        return this.w.a_(0) * var1 / var2;
    }
}

