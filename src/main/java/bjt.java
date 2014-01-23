import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

@Environment(EnvType.CLIENT)
public class bjt extends bfc {
    private static final Logger a = LogManager.getLogger();
    private bfc f;
    private List g;
    private List h;
    private bjx i;
    private bjz r;

    public bjt(bfc var1) {
        this.f = var1;
    }

    @Override
    public void t_() {
        this.n.add(new bdt(2, this.l / 2 - 154, this.m - 48, bxe.a("resourcePack.openFolder")));
        this.n.add(new bdt(1, this.l / 2 + 4, this.m - 48, bxe.a("gui.done")));
        this.g = Lists.newArrayList();
        this.h = Lists.newArrayList();
        bwu var1 = this.k.R();
        var1.a();
        ArrayList var2 = Lists.newArrayList(var1.b());
        var2.removeAll(var1.c());

        for (bwx var4 : var2) {
            this.g.add(new bjw(this, var4));
        }

        for (bwx var6 : Lists.reverse(var1.c())) {
            this.h.add(new bjw(this, var6));
        }

        this.h.add(new bjv(this));
        this.i = new bjx(this.k, 200, this.m, this.g);
        this.i.g(this.l / 2 - 4 - 200);
        this.i.d(7, 8);
        this.r = new bjz(this.k, 200, this.m, this.h);
        this.r.g(this.l / 2 + 4);
        this.r.d(7, 8);
    }

    public boolean a(bju var1) {
        return this.h.contains(var1);
    }

    public List b(bju var1) {
        return this.a(var1) ? this.h : this.g;
    }

    public List g() {
        return this.g;
    }

    public List h() {
        return this.h;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 2) {
                File var2 = this.k.R().d();
                String var3 = var2.getAbsolutePath();
                if (s.a() == t.d) {
                    try {
                        a.info(var3);
                        Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var3});
                        return;
                    } catch (IOException var9) {
                        a.error("Couldn't open file", var9);
                    }
                } else if (s.a() == t.c) {
                    String var4 = String.format("cmd.exe /C start \"Open file\" \"%s\"", var3);

                    try {
                        Runtime.getRuntime().exec(var4);
                        return;
                    } catch (IOException var8) {
                        a.error("Couldn't open file", var8);
                    }
                }

                boolean var13 = false;

                try {
                    Class var5 = Class.forName("java.awt.Desktop");
                    Object var6 = var5.getMethod("getDesktop").invoke(null);
                    var5.getMethod("browse", URI.class).invoke(var6, var2.toURI());
                } catch (Throwable var7) {
                    a.error("Couldn't open link", var7);
                    var13 = true;
                }

                if (var13) {
                    a.info("Opening via system class!");
                    Sys.openURL("file://" + var3);
                }
            } else if (var1.k == 1) {
                ArrayList var10 = Lists.newArrayList();

                for (bju var14 : this.h) {
                    if (var14 instanceof bjw) {
                        var10.add(((bjw)var14).i());
                    }
                }

                Collections.reverse(var10);
                this.k.R().a(var10);
                this.k.u.l.clear();

                for (bwx var15 : var10) {
                    this.k.u.l.add(var15.d());
                }

                this.k.u.b();
                this.k.c();
                this.k.a(this.f);
            }
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.i.a(var1, var2, var3);
        this.r.a(var1, var2, var3);
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        super.b(var1, var2, var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.c(0);
        this.i.a(var1, var2, (float)var3);
        this.r.a(var1, var2, (float)var3);
        this.a(this.q, bxe.a("resourcePack.title"), this.l / 2, 16, 16777215);
        this.a(this.q, bxe.a("resourcePack.folderInfo"), this.l / 2 - 77, this.m - 26, 8421504);
        super.a(var1, var2, var3);
    }
}

