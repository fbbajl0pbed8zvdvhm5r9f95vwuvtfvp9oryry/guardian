import com.google.common.collect.Lists;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import tv.twitch.ErrorCode;

@Environment(EnvType.CLIENT)
public class bkd extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final fv f = new gd("stream.unavailable.title");
    private final bfc g;
    private final bkf h;
    private final List i;
    private final List r = Lists.newArrayList();

    public bkd(bfc var1, bkf var2) {
        this(var1, var2, null);
    }

    public bkd(bfc var1, bkf var2, List var3) {
        this.g = var1;
        this.h = var2;
        this.i = var3;
    }

    @Override
    public void t_() {
        if (this.r.isEmpty()) {
            this.r.addAll(this.q.c(this.h.a().d(), (int)(this.l * 0.75F)));
            if (this.i != null) {
                this.r.add("");

                for (gd var2 : this.i) {
                    this.r.add(var2.e());
                }
            }
        }

        if (this.h.b() != null) {
            this.n.add(new bdj(0, this.l / 2 - 155, this.m - 50, 150, 20, bxe.a("gui.cancel")));
            this.n.add(new bdj(1, this.l / 2 - 155 + 160, this.m - 50, 150, 20, bxe.a(this.h.b().d())));
        } else {
            this.n.add(new bdj(0, this.l / 2 - 75, this.m - 50, 150, 20, bxe.a("gui.cancel")));
        }
    }

    @Override
    public void b() {
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        int var4 = Math.max((int)(this.m * 0.85 / 2.0 - this.r.size() * this.q.a / 2.0F), 50);
        this.a(this.q, this.f.d(), this.l / 2, var4 - this.q.a * 2, 16777215);

        for (String var6 : this.r) {
            this.a(this.q, var6, this.l / 2, var4, 10526880);
            var4 += this.q.a;
        }

        super.a(var1, var2, var3);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                switch (this.h) {
                    case h:
                    case i:
                        this.a("https://account.mojang.com/me/settings");
                        break;
                    case g:
                        this.a("https://account.mojang.com/migrate");
                        break;
                    case e:
                        this.a("http://www.apple.com/osx/");
                        break;
                    case l:
                    case c:
                    case k:
                        this.a("http://mojang.atlassian.net/browse/MC");
                }
            }

            this.k.a(this.g);
        }
    }

    private void a(String var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, new URI(var1));
        } catch (Throwable var4) {
            a.error("Couldn't open link", var4);
        }
    }

    public static void a(bfc var0) {
        bby var1 = bby.B();
        cac var2 = var1.Z();
        if (!cbj.n) {
            ArrayList var3 = Lists.newArrayList();
            var3.add(new gd("stream.unavailable.no_fbo.version", GL11.glGetString(7938)));
            var3.add(new gd("stream.unavailable.no_fbo.blend", GLContext.getCapabilities().GL_EXT_blend_func_separate));
            var3.add(new gd("stream.unavailable.no_fbo.arb", GLContext.getCapabilities().GL_ARB_framebuffer_object));
            var3.add(new gd("stream.unavailable.no_fbo.ext", GLContext.getCapabilities().GL_EXT_framebuffer_object));
            var1.a(new bkd(var0, bkf.a, var3));
        } else if (var2 instanceof cah) {
            if (((cah)var2).a().getMessage().contains("Can't load AMD 64-bit .dll on a IA 32-bit platform")) {
                var1.a(new bkd(var0, bkf.b));
            } else {
                var1.a(new bkd(var0, bkf.c));
            }
        } else if (!var2.D() && var2.E() == ErrorCode.TTV_EC_OS_TOO_OLD) {
            switch (s.a()) {
                case c:
                    var1.a(new bkd(var0, bkf.d));
                    break;
                case d:
                    var1.a(new bkd(var0, bkf.e));
                    break;
                default:
                    var1.a(new bkd(var0, bkf.f));
            }
        } else if (!var1.N().containsKey("twitch_access_token")) {
            if (var1.M().f() == bdb.a) {
                var1.a(new bkd(var0, bkf.g));
            } else {
                var1.a(new bkd(var0, bkf.h));
            }
        } else if (!var2.F()) {
            switch (var2.H()) {
                case b:
                    var1.a(new bkd(var0, bkf.i));
                    break;
                case a:
                default:
                    var1.a(new bkd(var0, bkf.j));
            }
        } else if (var2.E() != null) {
            List var4 = Arrays.asList(new gd("stream.unavailable.initialization_failure.extra", ErrorCode.getString(var2.E())));
            var1.a(new bkd(var0, bkf.k, var4));
        } else {
            var1.a(new bkd(var0, bkf.l));
        }
    }
}

