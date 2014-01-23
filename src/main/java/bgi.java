import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.Charsets;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgi extends bgh implements aam {
    private static final bwp u = new bwp("textures/gui/container/anvil.png");
    private aae v;
    private bdl w;
    private zf x;

    public bgi(zf var1, ahn var2) {
        super(new aae(var1, var2, bby.B().h));
        this.x = var1;
        this.v = (aae)this.h;
    }

    @Override
    public void t_() {
        super.t_();
        Keyboard.enableRepeatEvents(true);
        int var1 = (this.l - this.f) / 2;
        int var2 = (this.m - this.g) / 2;
        this.w = new bdl(this.q, var1 + 62, var2 + 24, 103, 12);
        this.w.g(-1);
        this.w.h(-1);
        this.w.a(false);
        this.w.f(40);
        this.h.b(this);
        this.h.a(this);
    }

    @Override
    public void b() {
        super.b();
        Keyboard.enableRepeatEvents(false);
        this.h.b(this);
    }

    @Override
    protected void b(int var1, int var2) {
        GL11.glDisable(2896);
        GL11.glDisable(3042);
        this.q.b(bxe.a("container.repair"), 60, 6, 4210752);
        if (this.v.a > 0) {
            int var3 = 8453920;
            boolean var4 = true;
            String var5 = bxe.a("container.repair.cost", this.v.a);
            if (this.v.a >= 40 && !this.k.h.bE.d) {
                var5 = bxe.a("container.repair.expensive");
                var3 = 16736352;
            } else if (!this.v.a(2).e()) {
                var4 = false;
            } else if (!this.v.a(2).a(this.x.d)) {
                var3 = 16736352;
            }

            if (var4) {
                int var6 = 0xFF000000 | (var3 & 16579836) >> 2 | var3 & 0xFF000000;
                int var7 = this.f - 8 - this.q.a(var5);
                byte var8 = 67;
                if (this.q.a()) {
                    a(var7 - 3, var8 - 2, this.f - 7, var8 + 10, -16777216);
                    a(var7 - 2, var8 - 1, this.f - 8, var8 + 9, -12895429);
                } else {
                    this.q.b(var5, var7, var8 + 1, var6);
                    this.q.b(var5, var7 + 1, var8, var6);
                    this.q.b(var5, var7 + 1, var8 + 1, var6);
                }

                this.q.b(var5, var7, var8, var3);
            }
        }

        GL11.glEnable(2896);
    }

    @Override
    protected void a(char var1, int var2) {
        if (this.w.a(var1, var2)) {
            this.g();
        } else {
            super.a(var1, var2);
        }
    }

    private void g() {
        String var1 = this.w.b();
        abk var2 = this.v.a(0);
        if (var2 != null && var2.e() && !var2.d().u() && var1.equals(var2.d().s())) {
            var1 = "";
        }

        this.v.a(var1);
        this.k.h.b.a(new jm("MC|ItemName", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.w.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        super.a(var1, var2, var3);
        GL11.glDisable(2896);
        GL11.glDisable(3042);
        this.w.f();
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(u);
        int var4 = (this.l - this.f) / 2;
        int var5 = (this.m - this.g) / 2;
        this.b(var4, var5, 0, 0, this.f, this.g);
        this.b(var4 + 59, var5 + 20, 0, this.g + (this.v.a(0).e() ? 0 : 16), 110, 16);
        if ((this.v.a(0).e() || this.v.a(1).e()) && !this.v.a(2).e()) {
            this.b(var4 + 99, var5 + 45, this.f, 0, 28, 21);
        }
    }

    @Override
    public void a(aac var1, List var2) {
        this.a(var1, 0, var1.a(0).d());
    }

    @Override
    public void a(aac var1, int var2, ado var3) {
        if (var2 == 0) {
            this.w.a(var3 == null ? "" : var3.s());
            this.w.c(var3 != null);
            if (var3 != null) {
                this.g();
            }
        }
    }

    @Override
    public void a(aac var1, int var2, int var3) {
    }

    @Override
    public void a(aac var1, qq var2) {
    }
}

