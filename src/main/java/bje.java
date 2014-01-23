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
public class bje extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bfc f;
    private final car g;
    private bdj h;
    private boolean i = false;
    private String r = "https://minecraft.net/realms/terms";

    public bje(bfc var1, car var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void c() {
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        int var1 = this.l / 4;
        int var2 = this.l / 4 - 2;
        int var3 = this.l / 2 + 4;
        this.n.add(this.h = new bdj(1, var1, this.m / 5 + 96 + 22, var2, 20, bxe.a("mco.terms.buttons.agree")));
        this.n.add(new bdj(2, var3, this.m / 5 + 96 + 22, var2, 20, bxe.a("mco.terms.buttons.disagree")));
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 2) {
                this.k.a(this.f);
            } else if (var1.k == 1) {
                this.g();
            }
        }
    }

    private void g() {
        bda var1 = this.k.M();
        cai var2 = new cai(var1.a(), var1.c(), "14w04a", bby.B().O());

        try {
            var2.i();
            bib var3 = new bib(this.k, this.f, new bii(this.f, this.g));
            var3.g();
            this.k.a(var3);
        } catch (cbd var4) {
            a.error("Couldn't agree to TOS");
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        if (this.i) {
            Clipboard var4 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var4.setContents(new StringSelection(this.r), null);
            this.a(this.r);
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
        this.a(this.q, bxe.a("mco.terms.title"), this.l / 2, 17, 16777215);
        this.b(this.q, bxe.a("mco.terms.sentence.1"), this.l / 2 - 120, 87, 16777215);
        int var4 = this.q.a(bxe.a("mco.terms.sentence.1"));
        int var5 = 3368635;
        int var6 = 7107012;
        int var7 = this.l / 2 - 121 + var4;
        byte var8 = 86;
        int var9 = var7 + this.q.a("mco.terms.sentence.2") + 1;
        int var10 = 87 + this.q.a;
        if (var7 <= var1 && var1 <= var9 && var8 <= var2 && var2 <= var10) {
            this.i = true;
            this.b(this.q, " " + bxe.a("mco.terms.sentence.2"), this.l / 2 - 120 + var4, 87, var6);
        } else {
            this.i = false;
            this.b(this.q, " " + bxe.a("mco.terms.sentence.2"), this.l / 2 - 120 + var4, 87, var5);
        }

        super.a(var1, var2, var3);
    }
}

