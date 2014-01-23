import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bsi extends bsb {
    private static final bwp c = new bwp("textures/entity/skeleton/skeleton.png");
    private static final bwp d = new bwp("textures/entity/skeleton/wither_skeleton.png");
    private static final bwp e = new bwp("textures/entity/zombie/zombie.png");
    private static final bwp f = new bwp("textures/entity/creeper/creeper.png");
    public static bsi b;
    private final bls g = new bls(0, 0, 64, 32);
    private final bls h = new blc();

    public void a(aqn var1, double var2, double var4, double var6, float var8) {
        this.a((float)var2, (float)var4, (float)var6, de.a(var1.v() & 7), var1.b() * 360 / 16.0F, var1.a(), var1.c());
    }

    @Override
    public void a(bsa var1) {
        super.a(var1);
        b = this;
    }

    public void a(float var1, float var2, float var3, de var4, float var5, int var6, String var7) {
        bls var8 = this.g;
        switch (var6) {
            case 0:
            default:
                this.a(c);
                break;
            case 1:
                this.a(d);
                break;
            case 2:
                this.a(e);
                var8 = this.h;
                break;
            case 3:
                var8 = this.h;
                bwp var9 = bov.a;
                if (var7 != null && var7.length() > 0) {
                    var9 = bov.d(var7);
                    bov.a(var9, var7);
                }

                this.a(var9);
                break;
            case 4:
                this.a(f);
        }

        GL11.glPushMatrix();
        GL11.glDisable(2884);
        if (var4 != de.b) {
            switch (var4) {
                case c:
                    GL11.glTranslatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.74F);
                    break;
                case d:
                    GL11.glTranslatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.26F);
                    var5 = 180.0F;
                    break;
                case e:
                    GL11.glTranslatef(var1 + 0.74F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 270.0F;
                    break;
                case f:
                default:
                    GL11.glTranslatef(var1 + 0.26F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 90.0F;
            }
        } else {
            GL11.glTranslatef(var1 + 0.5F, var2, var3 + 0.5F);
        }

        float var10 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        var8.a(null, 0.0F, 0.0F, 0.0F, var5, 0.0F, var10);
        GL11.glPopMatrix();
    }
}

