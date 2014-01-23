import com.google.common.collect.Lists;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bfc extends bde {
    protected static btp j = new btp();
    protected bby k;
    public int l;
    public int m;
    protected List n = Lists.newArrayList();
    protected List o = Lists.newArrayList();
    public boolean p;
    protected bdc q;
    private bdj a;
    private int f;
    private long g;
    private int h;

    public void a(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.n.size(); var4++) {
            ((bdj)this.n.get(var4)).a(this.k, var1, var2);
        }

        for (int var5 = 0; var5 < this.o.size(); var5++) {
            ((bdm)this.o.get(var5)).a(this.k, var1, var2);
        }
    }

    protected void a(char var1, int var2) {
        if (var2 == 1) {
            this.k.a((bfc)null);
            if (this.k.n == null) {
                this.k.l();
            }
        }
    }

    public static String j() {
        try {
            Transferable var0 = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (var0 != null && var0.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)var0.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception var1) {
        }

        return "";
    }

    public static void d(String var0) {
        try {
            StringSelection var1 = new StringSelection(var0);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(var1, null);
        } catch (Exception var2) {
        }
    }

    protected void a(ado var1, int var2, int var3) {
        List var4 = var1.a(this.k.h, this.k.u.w);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            if (var5 == 0) {
                var4.set(var5, var1.w().e + (String)var4.get(var5));
            } else {
                var4.set(var5, a.h + (String)var4.get(var5));
            }
        }

        this.a(var4, var2, var3);
    }

    protected void a(String var1, int var2, int var3) {
        this.a(Arrays.asList(var1), var2, var3);
    }

    protected void a(List var1, int var2, int var3) {
        if (!var1.isEmpty()) {
            GL11.glDisable(32826);
            bbw.a();
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            int var4 = 0;

            for (String var6 : var1) {
                int var7 = this.q.a(var6);
                if (var7 > var4) {
                    var4 = var7;
                }
            }

            int var14 = var2 + 12;
            int var15 = var3 - 12;
            int var16 = var4;
            int var8 = 8;
            if (var1.size() > 1) {
                var8 += 2 + (var1.size() - 1) * 10;
            }

            if (var14 + var4 > this.l) {
                var14 -= 28 + var4;
            }

            if (var15 + var8 + 6 > this.m) {
                var15 = this.m - var8 - 6;
            }

            this.e = 300.0F;
            j.e = 300.0F;
            int var9 = -267386864;
            this.a(var14 - 3, var15 - 4, var14 + var16 + 3, var15 - 3, var9, var9);
            this.a(var14 - 3, var15 + var8 + 3, var14 + var16 + 3, var15 + var8 + 4, var9, var9);
            this.a(var14 - 3, var15 - 3, var14 + var16 + 3, var15 + var8 + 3, var9, var9);
            this.a(var14 - 4, var15 - 3, var14 - 3, var15 + var8 + 3, var9, var9);
            this.a(var14 + var16 + 3, var15 - 3, var14 + var16 + 4, var15 + var8 + 3, var9, var9);
            int var10 = 1347420415;
            int var11 = (var10 & 16711422) >> 1 | var10 & 0xFF000000;
            this.a(var14 - 3, var15 - 3 + 1, var14 - 3 + 1, var15 + var8 + 3 - 1, var10, var11);
            this.a(var14 + var16 + 2, var15 - 3 + 1, var14 + var16 + 3, var15 + var8 + 3 - 1, var10, var11);
            this.a(var14 - 3, var15 - 3, var14 + var16 + 3, var15 - 3 + 1, var10, var10);
            this.a(var14 - 3, var15 + var8 + 2, var14 + var16 + 3, var15 + var8 + 3, var11, var11);

            for (int var12 = 0; var12 < var1.size(); var12++) {
                String var13 = (String)var1.get(var12);
                this.q.a(var13, var14, var15, -1);
                if (var12 == 0) {
                    var15 += 2;
                }

                var15 += 10;
            }

            this.e = 0.0F;
            j.e = 0.0F;
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            bbw.b();
            GL11.glEnable(32826);
        }
    }

    protected void a(int var1, int var2, int var3) {
        if (var3 == 0) {
            for (int var4 = 0; var4 < this.n.size(); var4++) {
                bdj var5 = (bdj)this.n.get(var4);
                if (var5.c(this.k, var1, var2)) {
                    this.a = var5;
                    var5.a(this.k.X());
                    this.a(var5);
                }
            }
        }
    }

    protected void b(int var1, int var2, int var3) {
        if (this.a != null && var3 == 0) {
            this.a.a(var1, var2);
            this.a = null;
        }
    }

    protected void a(int var1, int var2, int var3, long var4) {
    }

    protected void a(bdj var1) {
    }

    public void a(bby var1, int var2, int var3) {
        this.k = var1;
        this.q = var1.l;
        this.l = var2;
        this.m = var3;
        this.n.clear();
        this.t_();
    }

    public void t_() {
    }

    public void k() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.d();
            }
        }

        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.l();
            }
        }
    }

    public void d() {
        int var1 = Mouse.getEventX() * this.l / this.k.d;
        int var2 = this.m - Mouse.getEventY() * this.m / this.k.e - 1;
        int var3 = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.k.u.y && this.h++ > 0) {
                return;
            }

            this.f = var3;
            this.g = bby.K();
            this.a(var1, var2, this.f);
        } else if (var3 != -1) {
            if (this.k.u.y && --this.h > 0) {
                return;
            }

            this.f = -1;
            this.b(var1, var2, var3);
        } else if (this.f != -1 && this.g > 0L) {
            long var4 = bby.K() - this.g;
            this.a(var1, var2, this.f, var4);
        }
    }

    public void l() {
        if (Keyboard.getEventKeyState()) {
            this.a(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }

        this.k.aa();
    }

    public void c() {
    }

    public void b() {
    }

    public void s_() {
        this.b(0);
    }

    public void b(int var1) {
        if (this.k.f != null) {
            this.a(0, 0, this.l, this.m, -1072689136, -804253680);
        } else {
            this.c(var1);
        }
    }

    public void c(int var1) {
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        bpw var2 = bpw.a;
        this.k.P().a(b);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        float var3 = 32.0F;
        var2.b();
        var2.c(4210752);
        var2.a(0.0, this.m, 0.0, 0.0, this.m / var3 + var1);
        var2.a(this.l, this.m, 0.0, this.l / var3, this.m / var3 + var1);
        var2.a(this.l, 0.0, 0.0, this.l / var3, var1);
        var2.a(0.0, 0.0, 0.0, 0.0, var1);
        var2.a();
    }

    public boolean f() {
        return true;
    }

    public void a(boolean var1, int var2) {
    }

    public static boolean m() {
        return bby.a ? Keyboard.isKeyDown(219) || Keyboard.isKeyDown(220) : Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
    }

    public static boolean n() {
        return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
    }
}

