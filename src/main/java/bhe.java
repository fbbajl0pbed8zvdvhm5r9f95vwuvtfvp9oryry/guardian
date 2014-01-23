import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bhe extends bgh {
    private static final bwp u = new bwp("textures/gui/container/horse.png");
    private qq v;
    private qq w;
    private wh x;
    private float y;
    private float z;

    public bhe(qq var1, qq var2, wh var3) {
        super(new aay(var1, var2, var3));
        this.v = var1;
        this.w = var2;
        this.x = var3;
        this.p = false;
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
        this.b(var4, var5, 0, 0, this.f, this.g);
        if (this.x.cl()) {
            this.b(var4 + 79, var5 + 17, 0, this.g, 90, 54);
        }

        if (this.x.cC()) {
            this.b(var4 + 7, var5 + 35, 0, this.g + 54, 18, 18);
        }

        bhf.a(var4 + 51, var5 + 60, 17, var4 + 51 - this.y, var5 + 75 - 50 - this.z, this.x);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.y = var1;
        this.z = var2;
        super.a(var1, var2, var3);
    }
}

