import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bhn extends bfc {
    private static final Logger a = LogManager.getLogger();
    private bfc f;
    private static int g = 111;
    private volatile cax h;
    private boolean i = false;

    public bhn(bfc var1) {
        this.f = var1;
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        short var1 = 212;
        this.n.add(new bdj(g, this.l / 2 - var1 / 2, 180, var1, 20, bxe.a("gui.back")));
        this.h();
    }

    private void h() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());
        bjf.a.submit(new bho(this, var2));
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == g) {
                this.k.a(this.f);
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        if (this.i) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.h.b()), null);
            this.a(this.h.b());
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
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("mco.buy.realms.title"), this.l / 2, 11, 16777215);
        if (this.h != null) {
            String[] var4 = this.h.a().split("\n");
            int var5 = 52;

            for (String var9 : var4) {
                this.a(this.q, var9, this.l / 2, var5, 10526880);
                var5 += 18;
            }

            if (this.h.b() != null) {
                String var15 = this.h.b();
                int var16 = 3368635;
                int var17 = 7107012;
                var5 += 18;
                int var18 = this.q.a(var15);
                int var10 = this.l / 2 - var18 / 2 - 1;
                int var11 = var5 - 1;
                int var12 = var10 + var18 + 1;
                int var13 = var5 + 1 + this.q.a;
                if (var10 <= var1 && var1 <= var12 && var11 <= var2 && var2 <= var13) {
                    this.i = true;
                    this.b(this.q, "§n" + var15, this.l / 2 - var18 / 2, var5, var17);
                } else {
                    this.i = false;
                    this.b(this.q, var15, this.l / 2 - var18 / 2, var5, var16);
                }
            }

            super.a(var1, var2, var3);
        }
    }
}

