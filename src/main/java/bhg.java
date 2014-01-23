import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bhg extends bgh {
    private static final Logger u = LogManager.getLogger();
    private static final bwp v = new bwp("textures/gui/container/villager.png");
    private agw w;
    private bhh x;
    private bhh y;
    private int z;
    private fv A;

    public bhg(zf var1, agw var2, ahn var3) {
        super(new abf(var1, var2, var3));
        this.w = var2;
        this.A = var2.c_();
    }

    @Override
    public void t_() {
        super.t_();
        int var1 = (this.l - this.f) / 2;
        int var2 = (this.m - this.g) / 2;
        this.n.add(this.x = new bhh(1, var1 + 120 + 27, var2 + 24 - 1, true));
        this.n.add(this.y = new bhh(2, var1 + 36 - 19, var2 + 24 - 1, false));
        this.x.l = false;
        this.y.l = false;
    }

    @Override
    protected void b(int var1, int var2) {
        String var3 = this.A.c();
        this.q.b(var3, this.f / 2 - this.q.a(var3) / 2, 6, 4210752);
        this.q.b(bxe.a("container.inventory"), 8, this.g - 96 + 2, 4210752);
    }

    @Override
    public void c() {
        super.c();
        agy var1 = this.w.b(this.k.h);
        if (var1 != null) {
            this.x.l = this.z < var1.size() - 1;
            this.y.l = this.z > 0;
        }
    }

    @Override
    protected void a(bdj var1) {
        boolean var2 = false;
        if (var1 == this.x) {
            this.z++;
            agy var3 = this.w.b(this.k.h);
            if (var3 != null && this.z >= var3.size()) {
                this.z = var3.size() - 1;
            }

            var2 = true;
        } else if (var1 == this.y) {
            this.z--;
            if (this.z < 0) {
                this.z = 0;
            }

            var2 = true;
        }

        if (var2) {
            ((abf)this.h).e(this.z);
            ByteBuf var10 = Unpooled.buffer();

            try {
                var10.writeInt(this.z);
                this.k.v().a(new jm("MC|TrSel", var10));
            } catch (Exception var8) {
                u.error("Couldn't send trade info", var8);
            } finally {
                var10.release();
            }
        }
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(v);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
        agy var6 = this.w.b(this.k.h);
        if (var6 != null && !var6.isEmpty()) {
            int var7 = this.z;
            if (var7 < 0 || var7 >= var6.size()) {
                return;
            }

            agx var8 = (agx)var6.get(var7);
            if (var8.h()) {
                this.k.P().a(v);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(2896);
                this.b(this.i + 83, this.r + 21, 212, 0, 28, 21);
                this.b(this.i + 83, this.r + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        agy var4 = this.w.b(this.k.h);
        if (var4 != null && !var4.isEmpty()) {
            int var5 = (this.l - this.f) / 2;
            int var6 = (this.m - this.g) / 2;
            int var7 = this.z;
            agx var8 = (agx)var4.get(var7);
            ado var9 = var8.a();
            ado var10 = var8.b();
            ado var11 = var8.d();
            GL11.glPushMatrix();
            bbw.c();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            j.e = 100.0F;
            j.b(this.q, this.k.P(), var9, var5 + 36, var6 + 24);
            j.c(this.q, this.k.P(), var9, var5 + 36, var6 + 24);
            if (var10 != null) {
                j.b(this.q, this.k.P(), var10, var5 + 62, var6 + 24);
                j.c(this.q, this.k.P(), var10, var5 + 62, var6 + 24);
            }

            j.b(this.q, this.k.P(), var11, var5 + 120, var6 + 24);
            j.c(this.q, this.k.P(), var11, var5 + 120, var6 + 24);
            j.e = 0.0F;
            GL11.glDisable(2896);
            if (this.c(36, 24, 16, 16, var1, var2) && var9 != null) {
                this.a(var9, var1, var2);
            } else if (var10 != null && this.c(62, 24, 16, 16, var1, var2) && var10 != null) {
                this.a(var10, var1, var2);
            } else if (var11 != null && this.c(120, 24, 16, 16, var1, var2) && var11 != null) {
                this.a(var11, var1, var2);
            } else if (var8.h() && (this.c(83, 21, 28, 21, var1, var2) || this.c(83, 51, 28, 21, var1, var2))) {
                this.a(bxe.a("merchant.deprecated"), var1, var2);
            }

            GL11.glPopMatrix();
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            bbw.b();
        }
    }

    public agw g() {
        return this.w;
    }
}

