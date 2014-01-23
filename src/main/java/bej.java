import java.net.URI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bej extends bfc {
    private static final Logger a = LogManager.getLogger();
    private static final bwp f = new bwp("textures/gui/demo_background.png");

    @Override
    public void t_() {
        this.n.clear();
        byte var1 = -16;
        this.n.add(new bdj(1, this.l / 2 - 116, this.m / 2 + 62 + var1, 114, 20, bxe.a("demo.help.buy")));
        this.n.add(new bdj(2, this.l / 2 + 2, this.m / 2 + 62 + var1, 114, 20, bxe.a("demo.help.later")));
    }

    @Override
    protected void a(bdj var1) {
        switch (var1.k) {
            case 1:
                var1.l = false;

                try {
                    Class var2 = Class.forName("java.awt.Desktop");
                    Object var3 = var2.getMethod("getDesktop").invoke(null);
                    var2.getMethod("browse", URI.class).invoke(var3, new URI("http://www.minecraft.net/store?source=demo"));
                } catch (Throwable var4) {
                    a.error("Couldn't open link", var4);
                }
                break;
            case 2:
                this.k.a((bfc)null);
                this.k.l();
        }
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    public void s_() {
        super.s_();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(f);
        int var1 = (this.l - 248) / 2;
        int var2 = (this.m - 166) / 2;
        this.b(var1, var2, 0, 0, 248, 166);
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        int var4 = (this.l - 248) / 2 + 10;
        int var5 = (this.m - 166) / 2 + 8;
        this.q.b(bxe.a("demo.help.title"), var4, var5, 2039583);
        var5 += 12;
        bcr var6 = this.k.u;
        this.q.b(bxe.a("demo.help.movementShort", bcr.c(var6.U.i()), bcr.c(var6.V.i()), bcr.c(var6.W.i()), bcr.c(var6.X.i())), var4, var5, 5197647);
        this.q.b(bxe.a("demo.help.movementMouse"), var4, var5 + 12, 5197647);
        this.q.b(bxe.a("demo.help.jump", bcr.c(var6.Y.i())), var4, var5 + 24, 5197647);
        this.q.b(bxe.a("demo.help.inventory", bcr.c(var6.aa.i())), var4, var5 + 36, 5197647);
        this.q.a(bxe.a("demo.help.fullWrapped"), var4, var5 + 68, 218, 2039583);
        super.a(var1, var2, var3);
    }
}

