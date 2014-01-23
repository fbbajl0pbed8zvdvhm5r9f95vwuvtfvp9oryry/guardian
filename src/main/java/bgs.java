import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgs extends bgh {
    private static final bwp u = new bwp("textures/gui/container/generic_54.png");
    private qq v;
    private qq w;
    private int x;

    public bgs(qq var1, qq var2) {
        super(new aan(var1, var2));
        this.v = var1;
        this.w = var2;
        this.p = false;
        short var3 = 222;
        int var4 = var3 - 108;
        this.x = var2.k_() / 9;
        this.g = var4 + this.x * 18;
    }

    @Override
    protected void b(int var1, int var2) {
        this.q.b(this.w.c_().c(), 8, 6, 4210752);
        this.q.b(this.v.c_().c(), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(u);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.x * 18 + 17);
        this.b(var4, var5 + this.x * 18 + 17, 0, 126, this.f, 96);
    }
}

