import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bhf extends bgz {
    private float u;
    private float v;

    public bhf(zh var1) {
        super(var1.bn);
        this.p = true;
    }

    @Override
    public void c() {
        if (this.k.c.h()) {
            this.k.a(new bgv(this.k.h));
        }
    }

    @Override
    public void t_() {
        this.n.clear();
        if (this.k.c.h()) {
            this.k.a(new bgv(this.k.h));
        } else {
            super.t_();
        }
    }

    @Override
    protected void b(int var1, int var2) {
        this.q.b(bxe.a("container.crafting"), 86, 16, 4210752);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        this.u = var1;
        this.v = var2;
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(a);
        int var4 = this.i;
        int var5 = this.r;
        this.b(var4, var5, 0, 0, this.f, this.g);
        a(var4 + 51, var5 + 75, 30, var4 + 51 - this.u, var5 + 75 - 50 - this.v, this.k.h);
    }

    public static void a(int var0, int var1, int var2, float var3, float var4, sr var5) {
        GL11.glEnable(2903);
        GL11.glPushMatrix();
        GL11.glTranslatef(var0, var1, 50.0F);
        GL11.glScalef(-var2, var2, var2);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var5.aM;
        float var7 = var5.y;
        float var8 = var5.z;
        float var9 = var5.aP;
        float var10 = var5.aO;
        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        bbw.b();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float)Math.atan(var4 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var5.aM = (float)Math.atan(var3 / 40.0F) * 20.0F;
        var5.y = (float)Math.atan(var3 / 40.0F) * 40.0F;
        var5.z = -((float)Math.atan(var4 / 40.0F)) * 20.0F;
        var5.aO = var5.y;
        var5.aP = var5.y;
        GL11.glTranslatef(0.0F, var5.L, 0.0F);
        bte.a.j = 180.0F;
        bte.a.a(var5, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var5.aM = var6;
        var5.y = var7;
        var5.z = var8;
        var5.aP = var9;
        var5.aO = var10;
        GL11.glPopMatrix();
        bbw.a();
        GL11.glDisable(32826);
        cbj.j(cbj.c);
        GL11.glDisable(3553);
        cbj.j(cbj.b);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.k.a(new bfs(this, this.k.h.r()));
        }

        if (var1.k == 1) {
            this.k.a(new bft(this, this.k.h.r()));
        }
    }
}

