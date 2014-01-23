import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class bdh {
    private final azr b;
    private final bvi c;
    private final bwp d;
    private final int[] e;

    private bdh(bdf var1, azr var2) {
        this.a = var1;
        this.b = var2;
        this.c = new bvi(128, 128);
        this.e = this.c.d();
        this.d = bdf.a(var1).a("map/" + var2.h, this.c);

        for (int var3 = 0; var3 < this.e.length; var3++) {
            this.e[var3] = 0;
        }
    }

    private void a() {
        for (int var1 = 0; var1 < 16384; var1++) {
            int var2 = this.b.e[var1] & 255;
            if (var2 / 4 == 0) {
                this.e[var1] = (var1 + var1 / 128 & 1) * 8 + 16 << 24;
            } else {
                this.e[var1] = aye.a[var2 / 4].b(var2 & 3);
            }
        }

        this.c.a();
    }

    private void a(boolean var1) {
        byte var2 = 0;
        byte var3 = 0;
        bpw var4 = bpw.a;
        float var5 = 0.0F;
        bdf.a(this.a).a(this.d);
        GL11.glEnable(3042);
        cbj.c(1, 771, 0, 1);
        GL11.glDisable(3008);
        var4.b();
        var4.a(var2 + 0 + var5, var3 + 128 - var5, -0.01F, 0.0, 1.0);
        var4.a(var2 + 128 - var5, var3 + 128 - var5, -0.01F, 1.0, 1.0);
        var4.a(var2 + 128 - var5, var3 + 0 + var5, -0.01F, 1.0, 0.0);
        var4.a(var2 + 0 + var5, var3 + 0 + var5, -0.01F, 0.0, 0.0);
        var4.a();
        GL11.glEnable(3008);
        GL11.glDisable(3042);
        bdf.a(this.a).a(bdf.b());
        int var6 = 0;

        for (azt var8 : this.b.g.values()) {
            if (!var1 || var8.a == 1) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var2 + var8.b / 2.0F + 64.0F, var3 + var8.c / 2.0F + 64.0F, -0.02F);
                GL11.glRotatef(var8.d * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(4.0F, 4.0F, 3.0F);
                GL11.glTranslatef(-0.125F, 0.125F, 0.0F);
                byte var9 = var8.a;
                float var10 = (var9 % 4 + 0) / 4.0F;
                float var11 = (var9 / 4 + 0) / 4.0F;
                float var12 = (var9 % 4 + 1) / 4.0F;
                float var13 = (var9 / 4 + 1) / 4.0F;
                var4.b();
                var4.a(-1.0, 1.0, var6 * 0.001F, var10, var11);
                var4.a(1.0, 1.0, var6 * 0.001F, var12, var11);
                var4.a(1.0, -1.0, var6 * 0.001F, var12, var13);
                var4.a(-1.0, -1.0, var6 * 0.001F, var10, var13);
                var4.a();
                GL11.glPopMatrix();
                var6++;
            }
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -0.04F);
        GL11.glScalef(1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

