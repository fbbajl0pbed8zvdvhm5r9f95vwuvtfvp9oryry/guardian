import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhy extends bfc {
    private static final Logger a = LogManager.getLogger();
    private bdl f;
    private car g;
    private final bfc h;
    private final bhq i;
    private final int r = 0;
    private final int s = 1;
    private String t = "Could not invite the provided name";
    private String u;
    private boolean v;

    public bhy(bfc var1, bhq var2, car var3) {
        this.h = var1;
        this.i = var2;
        this.g = var3;
    }

    @Override
    public void c() {
        this.f.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 96 + 12, bxe.a("mco.configure.world.buttons.invite")));
        this.n.add(new bdj(1, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.cancel")));
        this.f = new bdl(this.q, this.l / 2 - 100, 66, 200, 20);
        this.f.b(true);
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a(this.i);
            } else if (var1.k == 0) {
                bda var2 = this.k.M();
                cai var3 = new cai(var2.a(), var2.c(), "14w04a", bby.B().O());
                if (this.f.b() == null || this.f.b().isEmpty()) {
                    return;
                }

                try {
                    car var4 = var3.b(this.g.a, this.f.b());
                    if (var4 != null) {
                        this.g.f = var4.f;
                        this.k.a(new bhq(this.h, this.g));
                    } else {
                        this.a(this.t);
                    }
                } catch (cbd var5) {
                    a.error("Couldn't invite user");
                    this.a(var5.b);
                } catch (IOException var6) {
                    a.error("Couldn't parse response inviting user", var6);
                    this.a(this.t);
                }
            }
        }
    }

    private void a(String var1) {
        this.v = true;
        this.u = var1;
    }

    @Override
    protected void a(char var1, int var2) {
        this.f.a(var1, var2);
        if (var2 == 15) {
            if (this.f.l()) {
                this.f.b(false);
            } else {
                this.f.b(true);
            }
        }

        if (var2 == 28 || var2 == 156) {
            this.a((bdj)this.n.get(0));
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.f.a(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.b(this.q, bxe.a("mco.configure.world.invite.profile.name"), this.l / 2 - 100, 53, 10526880);
        if (this.v) {
            this.a(this.q, this.u, this.l / 2, 100, 16711680);
        }

        this.f.f();
        super.a(var1, var2, var3);
    }
}

