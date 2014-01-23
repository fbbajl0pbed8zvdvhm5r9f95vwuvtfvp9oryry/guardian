import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bjm extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bfc f;
    private final car g;
    private final int h = 0;
    private int i;
    private String r;
    private final String s = "https://account.mojang.com";
    private final String t = "/buy/realms";
    private boolean u;

    public bjm(bfc var1, car var2) {
        this.f = var1;
        this.g = var2;
    }

    @Override
    public void c() {
    }

    @Override
    public void t_() {
        this.a(this.g.a);
        Keyboard.enableRepeatEvents(true);
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.back")));
    }

    private void a(long var1) {
        bda var3 = this.k.M();
        cai var4 = new cai(var3.a(), var3.c(), "14w04a", bby.B().O());

        try {
            cay var5 = var4.g(var1);
            this.i = var5.b;
            this.r = this.b(var5.a);
        } catch (cbd var6) {
            a.error("Couldn't get subscription");
            this.k.a(new bjb(var6, this));
        } catch (IOException var7) {
            a.error("Couldn't parse response subscribing");
        }
    }

    private String b(long var1) {
        GregorianCalendar var3 = new GregorianCalendar(TimeZone.getDefault());
        var3.setTimeInMillis(var1);
        return SimpleDateFormat.getDateTimeInstance().format(var3.getTime());
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 0) {
                this.k.a(this.f);
            }
        }
    }

    private String g() {
        String var1 = this.k.M().a();
        String[] var2 = var1.split(":");
        return var2.length == 3 ? var2[2] : "";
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
    protected void a(char var1, int var2) {
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        if (this.u) {
            String var4 = "https://account.mojang.com/buy/realms?wid=" + this.g.a + "&pid=" + this.g();
            Clipboard var5 = Toolkit.getDefaultToolkit().getSystemClipboard();
            var5.setContents(new StringSelection(var4), null);
            this.a(var4);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("mco.configure.world.subscription.title"), this.l / 2, 17, 16777215);
        this.b(this.q, bxe.a("mco.configure.world.subscription.start"), this.l / 2 - 100, 53, 10526880);
        this.b(this.q, this.r, this.l / 2 - 100, 66, 16777215);
        this.b(this.q, bxe.a("mco.configure.world.subscription.daysleft"), this.l / 2 - 100, 85, 10526880);
        this.b(this.q, this.h(), this.l / 2 - 100, 98, 16777215);
        this.b(this.q, bxe.a("mco.configure.world.subscription.extendHere"), this.l / 2 - 100, 117, 10526880);
        String var4 = "https://account.mojang.com/buy/realms";
        int var5 = 3368635;
        int var6 = 7107012;
        short var7 = 130;
        int var8 = this.q.a(var4);
        int var9 = this.l / 2 - var8 / 2 - 1;
        int var10 = var7 - 1;
        int var11 = var9 + var8 + 1;
        int var12 = var7 + 1 + this.q.a;
        if (var9 <= var1 && var1 <= var11 && var10 <= var2 && var2 <= var12) {
            this.u = true;
            this.b(this.q, "§n" + var4, this.l / 2 - var8 / 2, var7, var6);
        } else {
            this.u = false;
            this.b(this.q, var4, this.l / 2 - var8 / 2, var7, var5);
        }

        super.a(var1, var2, var3);
    }

    private String h() {
        return this.i >= 0 ? String.valueOf(this.i) : "Expired";
    }
}

