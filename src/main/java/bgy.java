import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgy extends bgh {
    private static final bwp v = new bwp("textures/gui/container/dispenser.png");
    private final zf w;
    public qq u;

    public bgy(zf var1, qq var2) {
        super(new aaq(var1, var2));
        this.w = var1;
        this.u = var2;
    }

    @Override
    protected void b(int var1, int var2) {
        String var3 = this.u.c_().c();
        this.q.b(var3, this.f / 2 - this.q.a(var3) / 2, 6, 4210752);
        this.q.b(this.w.c_().c(), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(v);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
    }
}

