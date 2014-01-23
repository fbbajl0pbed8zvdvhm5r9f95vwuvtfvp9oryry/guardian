import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bjq implements bds {
    private static final Logger a = LogManager.getLogger();
    private static final ThreadPoolExecutor b = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private final bjn c;
    private final bby d;
    private final bnd e;
    private long f;
    private String g;
    private bvi h;
    private bwp i;

    protected bjq(bjn var1, bnd var2) {
        this.c = var1;
        this.e = var2;
        this.d = bby.B();
        this.i = new bwp("servers/" + var2.b + "/icon");
        this.h = (bvi)this.d.P().b(this.i);
    }

    @Override
    public void a(int var1, int var2, int var3, int var4, int var5, bpw var6, int var7, int var8, boolean var9) {
        if (!this.e.h) {
            this.e.h = true;
            this.e.e = -2L;
            this.e.d = "";
            this.e.c = "";
            b.submit(new bjr(this));
        }

        boolean var10 = this.e.f > 7;
        boolean var11 = this.e.f < 7;
        boolean var12 = var10 || var11;
        this.d.l.b(this.e.a, var2 + 32 + 3, var3 + 1, 16777215);
        List var13 = this.d.l.c(this.e.d, var4 - 32 - 2);

        for (int var14 = 0; var14 < Math.min(var13.size(), 2); var14++) {
            this.d.l.b((String)var13.get(var14), var2 + 32 + 3, var3 + 12 + this.d.l.a * var14, 8421504);
        }

        String var22 = var12 ? a.e + this.e.g : this.e.c;
        int var15 = this.d.l.a(var22);
        this.d.l.b(var22, var2 + var4 - var15 - 15 - 2, var3 + 1, 8421504);
        byte var16 = 0;
        String var18 = null;
        int var17;
        String var19;
        if (var12) {
            var17 = 5;
            var19 = var10 ? "Client out of date!" : "Server out of date!";
            var18 = this.e.i;
        } else if (this.e.h && this.e.e != -2L) {
            if (this.e.e < 0L) {
                var17 = 5;
            } else if (this.e.e < 150L) {
                var17 = 0;
            } else if (this.e.e < 300L) {
                var17 = 1;
            } else if (this.e.e < 600L) {
                var17 = 2;
            } else if (this.e.e < 1000L) {
                var17 = 3;
            } else {
                var17 = 4;
            }

            if (this.e.e < 0L) {
                var19 = "(no connection)";
            } else {
                var19 = this.e.e + "ms";
                var18 = this.e.i;
            }
        } else {
            var16 = 1;
            var17 = (int)(bby.K() / 100L + var1 * 2 & 7L);
            if (var17 > 4) {
                var17 = 8 - var17;
            }

            var19 = "Pinging...";
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.d.P().a(bde.d);
        bde.a(var2 + var4 - 15, var3, var16 * 10, 176 + var17 * 8, 10, 8, 256.0F, 256.0F);
        if (this.e.e() != null && !this.e.e().equals(this.g)) {
            this.g = this.e.e();
            this.b();
            this.c.p().b();
        }

        if (this.h != null) {
            this.d.P().a(this.i);
            GL11.glEnable(3042);
            bde.a(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
            GL11.glDisable(3042);
        }

        int var20 = var7 - var2;
        int var21 = var8 - var3;
        if (var20 >= var4 - 15 && var20 <= var4 - 5 && var21 >= 0 && var21 <= 8) {
            this.c.a(var19);
        } else if (var20 >= var4 - var15 - 15 - 2 && var20 <= var4 - 15 - 2 && var21 >= 0 && var21 <= 8) {
            this.c.a(var18);
        }
    }

    private void b() {
        if (this.e.e() == null) {
            this.d.P().c(this.i);
            this.h = null;
        } else {
            ByteBuf var2 = Unpooled.copiedBuffer(this.e.e(), Charsets.UTF_8);
            ByteBuf var3 = Base64.decode(var2);

            BufferedImage var1;
            label62: {
                try {
                    var1 = ImageIO.read(new ByteBufInputStream(var3));
                    Validate.validState(var1.getWidth() == 64, "Must be 64 pixels wide");
                    Validate.validState(var1.getHeight() == 64, "Must be 64 pixels high");
                    break label62;
                } catch (Exception var8) {
                    a.error("Invalid icon for server " + this.e.a + " (" + this.e.b + ")", var8);
                    this.e.a((String)null);
                } finally {
                    var2.release();
                    var3.release();
                }

                return;
            }

            if (this.h == null) {
                this.h = new bvi(var1.getWidth(), var1.getHeight());
                this.d.P().a(this.i, this.h);
            }

            var1.getRGB(0, 0, var1.getWidth(), var1.getHeight(), this.h.d(), 0, var1.getWidth());
            this.h.a();
        }
    }

    @Override
    public boolean a(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.c.a(var1);
        if (bby.K() - this.f < 250L) {
            this.c.h();
        }

        this.f = bby.K();
        return false;
    }

    @Override
    public void b(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public bnd a() {
        return this.e;
    }
}

