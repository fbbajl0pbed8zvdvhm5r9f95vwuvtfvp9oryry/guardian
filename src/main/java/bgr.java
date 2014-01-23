import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bgr extends bfc {
    private static final Logger a = LogManager.getLogger();
    private bdl f;
    private bdl g;
    private final agz h;
    private bdj i;
    private bdj r;

    public bgr(agz var1) {
        this.h = var1;
    }

    @Override
    public void c() {
        this.f.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(this.i = new bdj(0, this.l / 2 - 4 - 150, this.m / 4 + 120 + 12, 150, 20, bxe.a("gui.done")));
        this.n.add(this.r = new bdj(1, this.l / 2 + 4, this.m / 4 + 120 + 12, 150, 20, bxe.a("gui.cancel")));
        this.f = new bdl(this.q, this.l / 2 - 150, 50, 300, 20);
        this.f.f(32767);
        this.f.b(true);
        this.f.a(this.h.j());
        this.g = new bdl(this.q, this.l / 2 - 150, 135, 300, 20);
        this.g.f(32767);
        this.g.c(false);
        this.g.a(this.h.j());
        if (this.h.i() != null) {
            this.g.a(this.h.i().c());
        }

        this.i.l = this.f.b().trim().length() > 0;
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a((bfc)null);
            } else if (var1.k == 0) {
                fk var2 = new fk(Unpooled.buffer());

                try {
                    var2.writeByte(this.h.g());
                    this.h.a(var2);
                    var2.a(this.f.b());
                    this.k.v().a(new jm("MC|AdvCdm", var2));
                } catch (Exception var7) {
                    a.error("Couldn't send command block info", var7);
                } finally {
                    var2.release();
                }

                this.k.a((bfc)null);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
        this.f.a(var1, var2);
        this.g.a(var1, var2);
        this.i.l = this.f.b().trim().length() > 0;
        if (var2 == 28 || var2 == 156) {
            this.a(this.i);
        } else if (var2 == 1) {
            this.a(this.r);
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.f.a(var1, var2, var3);
        this.g.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("advMode.setCommand"), this.l / 2, 20, 16777215);
        this.b(this.q, bxe.a("advMode.command"), this.l / 2 - 150, 37, 10526880);
        this.f.f();
        int var4 = 75;
        int var5 = 0;
        this.b(this.q, bxe.a("advMode.nearestPlayer"), this.l / 2 - 150, var4 + var5++ * this.q.a, 10526880);
        this.b(this.q, bxe.a("advMode.randomPlayer"), this.l / 2 - 150, var4 + var5++ * this.q.a, 10526880);
        this.b(this.q, bxe.a("advMode.allPlayers"), this.l / 2 - 150, var4 + var5++ * this.q.a, 10526880);
        if (this.g.b().length() > 0) {
            var4 += var5 * this.q.a + 20;
            this.b(this.q, bxe.a("advMode.previousOutput"), this.l / 2 - 150, var4, 10526880);
            this.g.f();
        }

        super.a(var1, var2, var3);
    }
}

