import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class but extends bub {
    private static final bwp a = new bwp("textures/entity/witch.png");
    private final bmd e = (bmd)this.h;

    public but() {
        super(new bmd(0.0F), 0.5F);
    }

    public void a(yq var1, double var2, double var4, double var6, float var8, float var9) {
        ado var10 = var1.bh();
        this.e.g = var10 != null;
        super.a(var1, var2, var4, var6, var8, var9);
    }

    protected bwp a(yq var1) {
        return a;
    }

    protected void a(yq var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.c(var1, var2);
        ado var3 = var1.bh();
        if (var3 != null) {
            GL11.glPushMatrix();
            if (this.h.q) {
                float var4 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var4, var4, var4);
            }

            this.e.f.c(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            if (var3.b() instanceof abs && bqe.a(aju.a(var3.b()).b())) {
                float var8 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var8 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var8, -var8, var8);
            } else if (var3.b() == adp.f) {
                float var5 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var5, -var5, var5);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var3.b().f()) {
                float var6 = 0.625F;
                if (var3.b().g()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.d();
                GL11.glScalef(var6, -var6, var6);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var7 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var7, var7, var7);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
            this.b.f.a(var1, var3, 0);
            if (var3.b().b()) {
                this.b.f.a(var1, var3, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void d() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }

    protected void b(yq var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }
}

