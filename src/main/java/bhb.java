import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class bhb extends bgh {
    private static final bwp C = new bwp("textures/gui/container/enchanting_table.png");
    private static final bwp D = new bwp("textures/entity/enchanting_table_book.png");
    private static final bku E = new bku();
    private final zf F;
    private Random G = new Random();
    private aar H;
    public int u;
    public float v;
    public float w;
    public float x;
    public float y;
    public float z;
    public float A;
    ado B;
    private final ra I;

    public bhb(zf var1, ahn var2, ra var3) {
        super(new aar(var1, var2));
        this.F = var1;
        this.H = (aar)this.h;
        this.I = var3;
    }

    @Override
    protected void b(int var1, int var2) {
        this.q.b(this.I.c_().c(), 12, 5, 4210752);
        this.q.b(this.F.c_().c(), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    public void c() {
        super.c();
        this.g();
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = var1 - (var4 + 60);
            int var8 = var2 - (var5 + 14 + 19 * var6);
            if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.H.a(this.k.h, var6)) {
                this.k.c.a(this.H.d, var6);
            }
        }
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(C);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        bdi var6 = new bdi(this.k, this.k.d, this.k.e);
        GL11.glViewport((var6.a() - 320) / 2 * var6.e(), (var6.b() - 240) / 2 * var6.e(), 320 * var6.e(), 240 * var6.e());
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var7 = 1.0F;
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        bbw.b();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(var7, var7, var7);
        float var8 = 5.0F;
        GL11.glScalef(var8, var8, var8);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.k.P().a(D);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var9 = this.A + (this.z - this.A) * var1;
        GL11.glTranslatef((1.0F - var9) * 0.2F, (1.0F - var9) * 0.1F, (1.0F - var9) * 0.25F);
        GL11.glRotatef(-(1.0F - var9) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        float var10 = this.w + (this.v - this.w) * var1 + 0.25F;
        float var11 = this.w + (this.v - this.w) * var1 + 0.75F;
        var10 = (var10 - py.b((double)var10)) * 1.6F - 0.3F;
        var11 = (var11 - py.b((double)var11)) * 1.6F - 0.3F;
        if (var10 < 0.0F) {
            var10 = 0.0F;
        }

        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var10 > 1.0F) {
            var10 = 1.0F;
        }

        if (var11 > 1.0F) {
            var11 = 1.0F;
        }

        GL11.glEnable(32826);
        E.a(null, 0.0F, var10, var11, var9, 0.0F, 0.0625F);
        GL11.glDisable(32826);
        bbw.a();
        GL11.glMatrixMode(5889);
        GL11.glViewport(0, 0, this.k.d, this.k.e);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        bbw.a();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bha.a.a(this.H.f);
        int var12 = this.H.e();

        for (int var13 = 0; var13 < 3; var13++) {
            int var14 = var4 + 60;
            int var15 = var14 + 20;
            byte var16 = 86;
            String var17 = bha.a.a();
            this.e = 0.0F;
            this.k.P().a(C);
            int var18 = this.H.g[var13];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var18 == 0) {
                this.b(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
            } else {
                String var19 = "" + var18;
                bdc var20 = this.k.m;
                int var21 = 6839882;
                if ((var12 < var13 + 1 || this.k.h.bF < var18) && !this.k.h.bE.d) {
                    this.b(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
                    this.b(var14 + 1, var5 + 15 + 19 * var13, 16 * var13, 239, 16, 16);
                    var20.a(var17, var15, var5 + 16 + 19 * var13, var16, (var21 & 16711422) >> 1);
                    var21 = 4226832;
                } else {
                    int var22 = var2 - (var4 + 60);
                    int var23 = var3 - (var5 + 14 + 19 * var13);
                    if (var22 >= 0 && var23 >= 0 && var22 < 108 && var23 < 19) {
                        this.b(var14, var5 + 14 + 19 * var13, 0, 204, 108, 19);
                        var21 = 16777088;
                    } else {
                        this.b(var14, var5 + 14 + 19 * var13, 0, 166, 108, 19);
                    }

                    this.b(var14 + 1, var5 + 15 + 19 * var13, 16 * var13, 223, 16, 16);
                    var20.a(var17, var15, var5 + 16 + 19 * var13, var16, var21);
                    var21 = 8453920;
                }

                var20 = this.k.l;
                var20.a(var19, var15 + 86 - var20.a(var19), var5 + 16 + 19 * var13 + 7, var21);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        boolean var4 = this.k.h.bE.d;
        int var5 = this.H.e();

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = this.H.g[var6];
            int var8 = this.H.h[var6];
            int var9 = var6 + 1;
            if (this.c(60, 14 + 19 * var6, 108, 17, var1, var2) && var7 > 0 && var8 >= 0) {
                ArrayList var10 = Lists.newArrayList();
                if (var8 >= 0 && agd.c(var8 & 0xFF) != null) {
                    String var11 = agd.c(var8 & 0xFF).d((var8 & 0xFF00) >> 8);
                    var10.add(a.p.toString() + a.u.toString() + bxe.a("container.enchant.clue", var11));
                }

                if (!var4) {
                    if (var8 >= 0) {
                        var10.add("");
                    }

                    if (this.k.h.bF < var7) {
                        var10.add(a.m.toString() + "Level Requirement: " + this.H.g[var6]);
                    } else {
                        String var12 = "";
                        if (var9 == 1) {
                            var12 = bxe.a("container.enchant.lapis.one");
                        } else {
                            var12 = bxe.a("container.enchant.lapis.many", var9);
                        }

                        if (var5 >= var9) {
                            var10.add(a.h.toString() + "" + var12);
                        } else {
                            var10.add(a.m.toString() + "" + var12);
                        }

                        if (var9 == 1) {
                            var12 = bxe.a("container.enchant.level.one");
                        } else {
                            var12 = bxe.a("container.enchant.level.many", var9);
                        }

                        var10.add(a.h.toString() + "" + var12);
                    }
                }

                this.a(var10, var1, var2);
                break;
            }
        }
    }

    @Override
    public void g() {
        ado var1 = this.h.a(0).d();
        if (!ado.b(var1, this.B)) {
            this.B = var1;

            do {
                this.x = this.x + (this.G.nextInt(4) - this.G.nextInt(4));
            } while (this.v <= this.x + 1.0F && this.v >= this.x - 1.0F);
        }

        this.u++;
        this.w = this.v;
        this.A = this.z;
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.H.g[var3] != 0) {
                var2 = true;
            }
        }

        if (var2) {
            this.z += 0.2F;
        } else {
            this.z -= 0.2F;
        }

        if (this.z < 0.0F) {
            this.z = 0.0F;
        }

        if (this.z > 1.0F) {
            this.z = 1.0F;
        }

        float var5 = (this.x - this.v) * 0.4F;
        float var4 = 0.2F;
        if (var5 < -var4) {
            var5 = -var4;
        }

        if (var5 > var4) {
            var5 = var4;
        }

        this.y = this.y + (var5 - this.y) * 0.9F;
        this.v = this.v + this.y;
    }
}

