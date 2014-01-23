import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgj extends bgh {
    private static final Logger u = LogManager.getLogger();
    private static final bwp v = new bwp("textures/gui/container/beacon.png");
    private qq w;
    private bgl x;
    private boolean y;

    public bgj(zf var1, qq var2) {
        super(new aah(var1, var2));
        this.w = var2;
        this.f = 230;
        this.g = 219;
    }

    @Override
    public void t_() {
        super.t_();
        this.n.add(this.x = new bgl(this, -1, this.i + 164, this.r + 107));
        this.n.add(new bgk(this, -2, this.i + 190, this.r + 107));
        this.y = true;
        this.x.l = false;
    }

    @Override
    public void c() {
        super.c();
        int var1 = this.w.a_(0);
        int var2 = this.w.a_(1);
        int var3 = this.w.a_(2);
        if (this.y && var1 >= 0) {
            this.y = false;

            for (int var4 = 0; var4 <= 2; var4++) {
                int var5 = apo.a[var4].length;
                int var6 = var5 * 22 + (var5 - 1) * 2;

                for (int var7 = 0; var7 < var5; var7++) {
                    int var8 = apo.a[var4][var7].H;
                    bgm var9 = new bgm(this, var4 << 8 | var8, this.i + 76 + var7 * 24 - var6 / 2, this.r + 22 + var4 * 25, var8, var4);
                    this.n.add(var9);
                    if (var4 >= var1) {
                        var9.l = false;
                    } else if (var8 == var2) {
                        var9.b(true);
                    }
                }
            }

            byte var10 = 3;
            int var11 = apo.a[var10].length + 1;
            int var12 = var11 * 22 + (var11 - 1) * 2;

            for (int var13 = 0; var13 < var11 - 1; var13++) {
                int var15 = apo.a[var10][var13].H;
                bgm var16 = new bgm(this, var10 << 8 | var15, this.i + 167 + var13 * 24 - var12 / 2, this.r + 47, var15, var10);
                this.n.add(var16);
                if (var10 >= var1) {
                    var16.l = false;
                } else if (var15 == var3) {
                    var16.b(true);
                }
            }

            if (var2 > 0) {
                bgm var14 = new bgm(this, var10 << 8 | var2, this.i + 167 + (var11 - 1) * 24 - var12 / 2, this.r + 47, var2, var10);
                this.n.add(var14);
                if (var10 >= var1) {
                    var14.l = false;
                } else if (var2 == var3) {
                    var14.b(true);
                }
            }
        }

        this.x.l = this.w.a(0) != null && var2 > 0;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == -2) {
            this.k.a((bfc)null);
        } else if (var1.k == -1) {
            String var2 = "MC|Beacon";
            ByteBuf var3 = Unpooled.buffer();

            try {
                var3.writeInt(this.w.a_(1));
                var3.writeInt(this.w.a_(2));
                this.k.v().a(new jm(var2, var3));
            } catch (Exception var8) {
                u.error("Couldn't send beacon info", var8);
            } finally {
                var3.release();
            }

            this.k.a((bfc)null);
        } else if (var1 instanceof bgm) {
            if (((bgm)var1).c()) {
                return;
            }

            int var10 = var1.k;
            int var11 = var10 & 0xFF;
            int var4 = var10 >> 8;
            if (var4 < 3) {
                this.w.b(1, var11);
            } else {
                this.w.b(2, var11);
            }

            this.n.clear();
            this.t_();
            this.c();
        }
    }

    @Override
    protected void b(int var1, int var2) {
        bbw.a();
        this.a(this.q, bxe.a("tile.beacon.primary"), 62, 10, 14737632);
        this.a(this.q, bxe.a("tile.beacon.secondary"), 169, 10, 14737632);

        for (bdj var4 : this.n) {
            if (var4.a()) {
                var4.b(var1 - this.i, var2 - this.r);
                break;
            }
        }

        bbw.c();
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(v);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
        j.e = 100.0F;
        j.b(this.q, this.k.P(), new ado(adp.bC), var4 + 42, var5 + 109);
        j.b(this.q, this.k.P(), new ado(adp.i), var4 + 42 + 22, var5 + 109);
        j.b(this.q, this.k.P(), new ado(adp.k), var4 + 42 + 44, var5 + 109);
        j.b(this.q, this.k.P(), new ado(adp.j), var4 + 42 + 66, var5 + 109);
        j.e = 0.0F;
    }
}

