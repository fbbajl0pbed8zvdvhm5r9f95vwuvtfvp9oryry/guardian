import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bfq extends bfc {
    private static final Logger a = LogManager.getLogger();
    private static final bwp f = new bwp("textures/gui/title/minecraft.png");
    private static final bwp g = new bwp("textures/misc/vignette.png");
    private int h;
    private List i;
    private int r;
    private float s = 0.5F;

    @Override
    public void c() {
        this.h++;
        float var1 = (this.r + this.m + this.m + 24) / this.s;
        if (this.h > var1) {
            this.g();
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 1) {
            this.g();
        }
    }

    private void g() {
        this.k.h.b.a(new jf(jg.a));
        this.k.a((bfc)null);
    }

    @Override
    public boolean f() {
        return true;
    }

    @Override
    public void t_() {
        if (this.i == null) {
            this.i = Lists.newArrayList();

            try {
                String var1 = "";
                String var2 = "" + a.p + a.q + a.k + a.l;
                short var3 = 274;
                BufferedReader var4 = new BufferedReader(new InputStreamReader(this.k.Q().a(new bwp("texts/end.txt")).b(), Charsets.UTF_8));
                Random var5 = new Random(8124371L);

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.k.M().c());

                    while (var1.contains(var2)) {
                        int var6 = var1.indexOf(var2);
                        Serializable var7 = var1.substring(0, var6);
                        String var8 = var1.substring(var6 + var2.length());
                        var1 = var7 + a.p + a.q + "XXXXXXXX".substring(0, var5.nextInt(4) + 3) + var8;
                    }

                    this.i.addAll(this.k.l.c(var1, var3));
                    this.i.add("");
                }

                for (int var16 = 0; var16 < 8; var16++) {
                    this.i.add("");
                }

                var4 = new BufferedReader(new InputStreamReader(this.k.Q().a(new bwp("texts/credits.txt")).b(), Charsets.UTF_8));

                while ((var1 = var4.readLine()) != null) {
                    var1 = var1.replaceAll("PLAYERNAME", this.k.M().c());
                    var1 = var1.replaceAll("\t", "    ");
                    this.i.addAll(this.k.l.c(var1, var3));
                    this.i.add("");
                }

                this.r = this.i.size() * 12;
            } catch (Exception var9) {
                a.error("Couldn't load credits", var9);
            }
        }
    }

    private void b(int var1, int var2, float var3) {
        bpw var4 = bpw.a;
        this.k.P().a(bde.b);
        var4.b();
        var4.a(1.0F, 1.0F, 1.0F, 1.0F);
        int var5 = this.l;
        float var6 = 0.0F - (this.h + var3) * 0.5F * this.s;
        float var7 = this.m - (this.h + var3) * 0.5F * this.s;
        float var8 = 0.015625F;
        float var9 = (this.h + var3 - 0.0F) * 0.02F;
        float var10 = (this.r + this.m + this.m + 24) / this.s;
        float var11 = (var10 - 20.0F - (this.h + var3)) * 0.005F;
        if (var11 < var9) {
            var9 = var11;
        }

        if (var9 > 1.0F) {
            var9 = 1.0F;
        }

        var9 *= var9;
        var9 = var9 * 96.0F / 255.0F;
        var4.b(var9, var9, var9);
        var4.a(0.0, this.m, this.e, 0.0, var6 * var8);
        var4.a(var5, this.m, this.e, var5 * var8, var6 * var8);
        var4.a(var5, 0.0, this.e, var5 * var8, var7 * var8);
        var4.a(0.0, 0.0, this.e, 0.0, var7 * var8);
        var4.a();
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.b(var1, var2, var3);
        bpw var4 = bpw.a;
        short var5 = 274;
        int var6 = this.l / 2 - var5 / 2;
        int var7 = this.m + 50;
        float var8 = -(this.h + var3) * this.s;
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var8, 0.0F);
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.b(var6, var7, 0, 0, 155, 44);
        this.b(var6 + 155, var7, 0, 45, 155, 44);
        var4.c(16777215);
        int var9 = var7 + 200;

        for (int var10 = 0; var10 < this.i.size(); var10++) {
            if (var10 == this.i.size() - 1) {
                float var11 = var9 + var8 - (this.m / 2 - 6);
                if (var11 < 0.0F) {
                    GL11.glTranslatef(0.0F, -var11, 0.0F);
                }
            }

            if (var9 + var8 + 12.0F + 8.0F > 0.0F && var9 + var8 < this.m) {
                String var13 = (String)this.i.get(var10);
                if (var13.startsWith("[C]")) {
                    this.q.a(var13.substring(3), var6 + (var5 - this.q.a(var13.substring(3))) / 2, var9, 16777215);
                } else {
                    this.q.b.setSeed(var10 * 4238972211L + this.h / 4);
                    this.q.a(var13, var6, var9, 16777215);
                }
            }

            var9 += 12;
        }

        GL11.glPopMatrix();
        this.k.P().a(g);
        GL11.glEnable(3042);
        GL11.glBlendFunc(0, 769);
        var4.b();
        var4.a(1.0F, 1.0F, 1.0F, 1.0F);
        int var12 = this.l;
        int var14 = this.m;
        var4.a(0.0, var14, this.e, 0.0, 1.0);
        var4.a(var12, var14, this.e, 1.0, 1.0);
        var4.a(var12, 0.0, this.e, 1.0, 0.0);
        var4.a(0.0, 0.0, this.e, 0.0, 0.0);
        var4.a();
        GL11.glDisable(3042);
        super.a(var1, var2, var3);
    }
}

