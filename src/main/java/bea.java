import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public class bea extends bfc {
    private static final Set f = Sets.newHashSet("http", "https");
    private static final Logger g = LogManager.getLogger();
    private String h = "";
    private int i = -1;
    private boolean r;
    private boolean s;
    private int t;
    private List u = Lists.newArrayList();
    private URI v;
    protected bdl a;
    private String w = "";

    public bea() {
    }

    public bea(String var1) {
        this.w = var1;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.i = this.k.r.b().c().size();
        this.a = new bdl(this.q, 4, this.m - 12, this.l - 4, 12);
        this.a.f(100);
        this.a.a(false);
        this.a.b(true);
        this.a.a(this.w);
        this.a.d(false);
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
        this.k.r.b().d();
    }

    @Override
    public void c() {
        this.a.a();
    }

    @Override
    protected void a(char var1, int var2) {
        this.s = false;
        if (var2 == 15) {
            this.r_();
        } else {
            this.r = false;
        }

        if (var2 == 1) {
            this.k.a((bfc)null);
        } else if (var2 == 28 || var2 == 156) {
            String var3 = this.a.b().trim();
            if (var3.length() > 0) {
                this.a(var3);
            }

            this.k.a((bfc)null);
        } else if (var2 == 200) {
            this.a(-1);
        } else if (var2 == 208) {
            this.a(1);
        } else if (var2 == 201) {
            this.k.r.b().b(this.k.r.b().i() - 1);
        } else if (var2 == 209) {
            this.k.r.b().b(-this.k.r.b().i() + 1);
        } else {
            this.a.a(var1, var2);
        }
    }

    public void a(String var1) {
        this.k.r.b().a(var1);
        this.k.h.e(var1);
    }

    @Override
    public void d() {
        super.d();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0) {
            if (var1 > 1) {
                var1 = 1;
            }

            if (var1 < -1) {
                var1 = -1;
            }

            if (!n()) {
                var1 *= 7;
            }

            this.k.r.b().b(var1);
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        if (var3 == 0 && this.k.u.o) {
            fv var4 = this.k.r.b().a(Mouse.getX(), Mouse.getY());
            if (var4 != null) {
                ft var5 = var4.b().h();
                if (n()) {
                    if (var4.b().j() != null) {
                        this.a.b(var4.b().j());
                    }
                } else if (var5 != null) {
                    if (var5.a() == fu.a) {
                        try {
                            URI var6 = new URI(var5.b());
                            if (!f.contains(var6.getScheme().toLowerCase())) {
                                throw new URISyntaxException(var5.b(), "Unsupported protocol: " + var6.getScheme().toLowerCase());
                            }

                            if (this.k.u.p) {
                                this.v = var6;
                                this.k.a(new beb(this, var5.b(), 0, false));
                            } else {
                                this.a(var6);
                            }
                        } catch (URISyntaxException var7) {
                            g.error("Can't open url for " + var5, var7);
                        }
                    } else if (var5.a() == fu.b) {
                        URI var8 = new File(var5.b()).toURI();
                        this.a(var8);
                    } else if (var5.a() == fu.e) {
                        this.a.a(var5.b());
                    } else if (var5.a() == fu.c) {
                        this.a(var5.b());
                    } else if (var5.a() == fu.d) {
                        ChatUserInfo var9 = this.k.Z().a(var5.b());
                        if (var9 != null) {
                            this.k.a(new bkg(this.k.Z(), var9));
                        } else {
                            g.error("Tried to handle twitch user but couldn't find them!");
                        }
                    } else {
                        g.error("Don't know how to handle " + var5);
                    }

                    return;
                }
            }
        }

        this.a.a(var1, var2, var3);
        super.a(var1, var2, var3);
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var2 == 0) {
            if (var1) {
                this.a(this.v);
            }

            this.v = null;
            this.k.a(this);
        }
    }

    private void a(URI var1) {
        try {
            Class var2 = Class.forName("java.awt.Desktop");
            Object var3 = var2.getMethod("getDesktop").invoke(null);
            var2.getMethod("browse", URI.class).invoke(var3, var1);
        } catch (Throwable var4) {
            g.error("Couldn't open link", var4);
        }
    }

    public void r_() {
        if (this.r) {
            this.a.b(this.a.a(-1, this.a.h(), false) - this.a.h());
            if (this.t >= this.u.size()) {
                this.t = 0;
            }
        } else {
            int var1 = this.a.a(-1, this.a.h(), false);
            this.u.clear();
            this.t = 0;
            String var2 = this.a.b().substring(var1).toLowerCase();
            String var3 = this.a.b().substring(0, this.a.h());
            this.a(var3, var2);
            if (this.u.isEmpty()) {
                return;
            }

            this.r = true;
            this.a.b(var1 - this.a.h());
        }

        if (this.u.size() > 1) {
            StringBuilder var4 = new StringBuilder();

            for (String var6 : this.u) {
                if (var4.length() > 0) {
                    var4.append(", ");
                }

                var4.append(var6);
            }

            this.k.r.b().a(new gc(var4.toString()), 1);
        }

        this.a.b((String)this.u.get(this.t++));
    }

    private void a(String var1, String var2) {
        if (var1.length() >= 1) {
            this.k.h.b.a(new jd(var1));
            this.s = true;
        }
    }

    public void a(int var1) {
        int var2 = this.i + var1;
        int var3 = this.k.r.b().c().size();
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 > var3) {
            var2 = var3;
        }

        if (var2 != this.i) {
            if (var2 == var3) {
                this.i = var3;
                this.a.a(this.h);
            } else {
                if (this.i == var3) {
                    this.h = this.a.b();
                }

                this.a.a((String)this.k.r.b().c().get(var2));
                this.i = var2;
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        a(2, this.m - 14, this.l - 2, this.m - 2, Integer.MIN_VALUE);
        this.a.f();
        fv var4 = this.k.r.b().a(Mouse.getX(), Mouse.getY());
        if (var4 != null && var4.b().i() != null) {
            fx var5 = var4.b().i();
            if (var5.a() == fy.c) {
                ado var14 = null;

                try {
                    ep var16 = es.a(var5.b().c());
                    if (var16 != null && var16 instanceof ea) {
                        var14 = ado.a((ea)var16);
                    }
                } catch (er var11) {
                }

                if (var14 != null) {
                    this.a(var14, var1, var2);
                } else {
                    this.a(a.m + "Invalid Item!", var1, var2);
                }
            } else if (var5.a() == fy.d) {
                if (this.k.u.w) {
                    try {
                        ep var13 = es.a(var5.b().c());
                        if (var13 != null && var13 instanceof ea) {
                            ArrayList var15 = Lists.newArrayList();
                            ea var17 = (ea)var13;
                            var15.add(var17.j("name"));
                            if (var17.b("type", 8)) {
                                String var18 = var17.j("type");
                                var15.add("Type: " + var18 + " (" + sc.a(var18) + ")");
                            }

                            var15.add(var17.j("id"));
                            this.a(var15, var1, var2);
                        } else {
                            this.a(a.m + "Invalid Entity!", var1, var2);
                        }
                    } catch (er var12) {
                        this.a(a.m + "Invalid Entity!", var1, var2);
                    }
                }
            } else if (var5.a() == fy.a) {
                this.a(Splitter.on("\n").splitToList(var5.b().d()), var1, var2);
            } else if (var5.a() == fy.b) {
                oy var6 = pg.a(var5.b().c());
                if (var6 != null) {
                    fv var7 = var6.e();
                    gd var8 = new gd("stats.tooltip.type." + (var6.d() ? "achievement" : "statistic"));
                    var8.b().b(true);
                    String var9 = var6 instanceof os ? ((os)var6).f() : null;
                    ArrayList var10 = Lists.newArrayList(var7.d(), var8.d());
                    if (var9 != null) {
                        var10.addAll(this.q.c(var9, 150));
                    }

                    this.a(var10, var1, var2);
                } else {
                    this.a(a.m + "Invalid statistic/achievement!", var1, var2);
                }
            }

            GL11.glDisable(2896);
        }

        super.a(var1, var2, var3);
    }

    public void a(String[] var1) {
        if (this.s) {
            this.r = false;
            this.u.clear();

            for (String var5 : var1) {
                if (var5.length() > 0) {
                    this.u.add(var5);
                }
            }

            String var6 = this.a.b().substring(this.a.a(-1, this.a.h(), false));
            String var7 = StringUtils.getCommonPrefix(var1);
            if (var7.length() > 0 && !var6.equalsIgnoreCase(var7)) {
                this.a.b(this.a.a(-1, this.a.h(), false) - this.a.h());
                this.a.b(var7);
            } else if (this.u.size() > 0) {
                this.r = true;
                this.r_();
            }
        }
    }

    @Override
    public boolean f() {
        return false;
    }
}

