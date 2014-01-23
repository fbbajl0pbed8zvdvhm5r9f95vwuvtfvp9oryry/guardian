import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.Serializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgo extends bfc {
    private static final Logger a = LogManager.getLogger();
    private static final bwp f = new bwp("textures/gui/book.png");
    private final zh g;
    private final ado h;
    private final boolean i;
    private boolean r;
    private boolean s;
    private int t;
    private int u = 192;
    private int v = 192;
    private int w = 1;
    private int x;
    private ei y;
    private String z = "";
    private bgp A;
    private bgp B;
    private bdj C;
    private bdj D;
    private bdj E;
    private bdj F;

    public bgo(zh var1, ado var2, boolean var3) {
        this.g = var1;
        this.h = var2;
        this.i = var3;
        if (var2.p()) {
            ea var4 = var2.q();
            this.y = var4.c("pages", 8);
            if (this.y != null) {
                this.y = (ei)this.y.b();
                this.w = this.y.c();
                if (this.w < 1) {
                    this.w = 1;
                }
            }
        }

        if (this.y == null && var3) {
            this.y = new ei();
            this.y.a(new eo(""));
            this.w = 1;
        }
    }

    @Override
    public void c() {
        super.c();
        this.t++;
    }

    @Override
    public void t_() {
        this.n.clear();
        Keyboard.enableRepeatEvents(true);
        if (this.i) {
            this.n.add(this.D = new bdj(3, this.l / 2 - 100, 4 + this.v, 98, 20, bxe.a("book.signButton")));
            this.n.add(this.C = new bdj(0, this.l / 2 + 2, 4 + this.v, 98, 20, bxe.a("gui.done")));
            this.n.add(this.E = new bdj(5, this.l / 2 - 100, 4 + this.v, 98, 20, bxe.a("book.finalizeButton")));
            this.n.add(this.F = new bdj(4, this.l / 2 + 2, 4 + this.v, 98, 20, bxe.a("gui.cancel")));
        } else {
            this.n.add(this.C = new bdj(0, this.l / 2 - 100, 4 + this.v, 200, 20, bxe.a("gui.done")));
        }

        int var1 = (this.l - this.u) / 2;
        byte var2 = 2;
        this.n.add(this.A = new bgp(1, var1 + 120, var2 + 154, true));
        this.n.add(this.B = new bgp(2, var1 + 38, var2 + 154, false));
        this.h();
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    private void h() {
        this.A.m = !this.s && (this.x < this.w - 1 || this.i);
        this.B.m = !this.s && this.x > 0;
        this.C.m = !this.i || !this.s;
        if (this.i) {
            this.D.m = !this.s;
            this.F.m = this.s;
            this.E.m = this.s;
            this.E.l = this.z.trim().length() > 0;
        }
    }

    private void a(boolean var1) {
        if (this.i && this.r) {
            if (this.y != null) {
                while (this.y.c() > 1) {
                    String var2 = this.y.f(this.y.c() - 1);
                    if (var2.length() != 0) {
                        break;
                    }

                    this.y.a(this.y.c() - 1);
                }

                if (this.h.p()) {
                    ea var10 = this.h.q();
                    var10.a("pages", this.y);
                } else {
                    this.h.a("pages", this.y);
                }

                String var11 = "MC|BEdit";
                if (var1) {
                    var11 = "MC|BSign";
                    this.h.a("author", new eo(this.g.b_()));
                    this.h.a("title", new eo(this.z.trim()));
                    this.h.a(adp.bB);
                }

                ByteBuf var3 = Unpooled.buffer();

                try {
                    new fk(var3).a(this.h);
                    this.k.v().a(new jm(var11, var3));
                } catch (Exception var8) {
                    a.error("Couldn't send book info", var8);
                } finally {
                    var3.release();
                }
            }
        }
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 0) {
                this.k.a((bfc)null);
                this.a(false);
            } else if (var1.k == 3 && this.i) {
                this.s = true;
            } else if (var1.k == 1) {
                if (this.x < this.w - 1) {
                    this.x++;
                } else if (this.i) {
                    this.i();
                    if (this.x < this.w - 1) {
                        this.x++;
                    }
                }
            } else if (var1.k == 2) {
                if (this.x > 0) {
                    this.x--;
                }
            } else if (var1.k == 5 && this.s) {
                this.a(true);
                this.k.a((bfc)null);
            } else if (var1.k == 4 && this.s) {
                this.s = false;
            }

            this.h();
        }
    }

    private void i() {
        if (this.y != null && this.y.c() < 50) {
            this.y.a(new eo(""));
            this.w++;
            this.r = true;
        }
    }

    @Override
    protected void a(char var1, int var2) {
        super.a(var1, var2);
        if (this.i) {
            if (this.s) {
                this.c(var1, var2);
            } else {
                this.b(var1, var2);
            }
        }
    }

    private void b(char var1, int var2) {
        switch (var1) {
            case '\u0016':
                this.b(bfc.j());
                return;
            default:
                switch (var2) {
                    case 14:
                        String var3 = this.p();
                        if (var3.length() > 0) {
                            this.a(var3.substring(0, var3.length() - 1));
                        }

                        return;
                    case 28:
                    case 156:
                        this.b("\n");
                        return;
                    default:
                        if (r.a(var1)) {
                            this.b(Character.toString(var1));
                        }
                }
        }
    }

    private void c(char var1, int var2) {
        switch (var2) {
            case 14:
                if (!this.z.isEmpty()) {
                    this.z = this.z.substring(0, this.z.length() - 1);
                    this.h();
                }

                return;
            case 28:
            case 156:
                if (!this.z.isEmpty()) {
                    this.a(true);
                    this.k.a((bfc)null);
                }

                return;
            default:
                if (this.z.length() < 16 && r.a(var1)) {
                    this.z = this.z + Character.toString(var1);
                    this.h();
                    this.r = true;
                }
        }
    }

    private String p() {
        return this.y != null && this.x >= 0 && this.x < this.y.c() ? this.y.f(this.x) : "";
    }

    private void a(String var1) {
        if (this.y != null && this.x >= 0 && this.x < this.y.c()) {
            this.y.a(this.x, new eo(var1));
            this.r = true;
        }
    }

    private void b(String var1) {
        String var2 = this.p();
        String var3 = var2 + var1;
        int var4 = this.q.b(var3 + "" + a.a + "_", 118);
        if (var4 <= 118 && var3.length() < 256) {
            this.a(var3);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.k.P().a(f);
        int var4 = (this.l - this.u) / 2;
        byte var5 = 2;
        this.b(var4, var5, 0, 0, this.u, this.v);
        if (this.s) {
            String var6 = this.z;
            if (this.i) {
                if (this.t / 6 % 2 == 0) {
                    var6 = var6 + "" + a.a + "_";
                } else {
                    var6 = var6 + "" + a.h + "_";
                }
            }

            String var7 = bxe.a("book.editTitle");
            int var8 = this.q.a(var7);
            this.q.b(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
            int var9 = this.q.a(var6);
            this.q.b(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
            Serializable var10 = bxe.a("book.byAuthor", this.g.b_());
            int var11 = this.q.a(var10);
            this.q.b(a.i + var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
            String var12 = bxe.a("book.finalizeWarning");
            this.q.a(var12, var4 + 36, var5 + 80, 116, 0);
        } else {
            String var13 = bxe.a("book.pageIndicator", this.x + 1, this.w);
            String var14 = "";
            if (this.y != null && this.x >= 0 && this.x < this.y.c()) {
                var14 = this.y.f(this.x);
            }

            if (this.i) {
                if (this.q.b()) {
                    var14 = var14 + "_";
                } else if (this.t / 6 % 2 == 0) {
                    var14 = var14 + "" + a.a + "_";
                } else {
                    var14 = var14 + "" + a.h + "_";
                }
            }

            int var15 = this.q.a(var13);
            this.q.b(var13, var4 - var15 + this.u - 44, var5 + 16, 0);
            this.q.a(var14, var4 + 36, var5 + 16 + 16, 116, 0);
        }

        super.a(var1, var2, var3);
    }
}

