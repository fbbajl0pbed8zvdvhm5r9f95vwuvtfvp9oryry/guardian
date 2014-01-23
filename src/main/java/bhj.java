import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.text.DateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhj extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bhq f;
    private final long g;
    private final boolean h;
    private List i = Collections.emptyList();
    private bhl r;
    private int s = -1;
    private bdj t;
    private bdj u;

    public bhj(bhq var1, long var2, boolean var4) {
        this.f = var1;
        this.g = var2;
        this.h = var4;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.r = new bhl(this);
        bjf.a.submit(new bhk(this));
        this.h();
    }

    private void h() {
        this.n.add(this.t = new bdj(2, this.l / 2 + 6, this.m - 52, 153, 20, bxe.a("mco.backup.button.download")));
        this.n.add(this.u = new bdj(1, this.l / 2 - 154, this.m - 52, 153, 20, bxe.a("mco.backup.button.restore")));
        this.n.add(new bdj(0, this.l / 2 - 74, this.m - 52 + 25, 153, 20, bxe.a("gui.back")));
        this.u.l = !this.h;
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.i();
            } else if (var1.k == 0) {
                this.k.a(this.f);
            } else if (var1.k == 2) {
                this.p();
            } else {
                this.r.a(var1);
            }
        }
    }

    private void i() {
        if (this.s >= 0 && this.s < this.i.size()) {
            Date var1 = ((cap)this.i.get(this.s)).b;
            String var2 = DateFormat.getDateTimeInstance(3, 3).format(var1);
            String var3 = this.a(System.currentTimeMillis() - var1.getTime());
            String var4 = bxe.a("mco.configure.world.restore.question.line1") + " '" + var2 + "' (" + var3 + ")";
            String var5 = bxe.a("mco.configure.world.restore.question.line2");
            this.k.a(new bhz(this, bia.a, var4, var5, 1));
        }
    }

    private void p() {
        String var1 = bxe.a("mco.configure.world.restore.download.question.line1");
        String var2 = bxe.a("mco.configure.world.restore.download.question.line2");
        this.k.a(new bhz(this, bia.b, var1, var2, 2));
    }

    private void q() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            String var3 = var2.h(this.g);
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(var3), null);
            this.a(var3);
            this.k.a(this);
        } catch (cbd var5) {
            a.error("Couldn't download world data");
            this.k.a(new bjb(var5, this));
        }
    }

    private void a(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            a.error("Couldn't open link");
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var2 == 1) {
            if (var1) {
                this.r();
            } else {
                this.k.a(this);
            }
        } else if (var1 && var2 == 2) {
            this.q();
        }
    }

    private void r() {
        cap var1 = (cap)this.i.get(this.s);
        bhm var2 = new bhm(this, var1, null);
        bib var3 = new bib(this.k, this.f, var2);
        var3.g();
        this.k.a(var3);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.r.a(var1, var2, var3);
        this.a(this.q, bxe.a("mco.backup.title"), this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }

    private String a(Long var1) {
        if (var1 < 0L) {
            return "right now";
        } else {
            long var2 = var1 / 1000L;
            if (var2 < 60L) {
                return (var2 == 1L ? "1 second" : var2 + " seconds") + " ago";
            } else if (var2 < 3600L) {
                long var7 = var2 / 60L;
                return (var7 == 1L ? "1 minute" : var7 + " minutes") + " ago";
            } else if (var2 < 86400L) {
                long var6 = var2 / 3600L;
                return (var6 == 1L ? "1 hour" : var6 + " hours") + " ago";
            } else {
                long var4 = var2 / 86400L;
                return (var4 == 1L ? "1 day" : var4 + " days") + " ago";
            }
        }
    }
}

