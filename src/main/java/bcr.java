import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class bcr {
    private static final Logger aM = LogManager.getLogger();
    private static final Gson aN = new Gson();
    private static final ParameterizedType aO = new bcs();
    private static final String[] aP = new String[]{"options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"};
    private static final String[] aQ = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] aR = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    private static final String[] aS = new String[]{"options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"};
    private static final String[] aT = new String[]{
        "options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"
    };
    private static final String[] aU = new String[]{
        "options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"
    };
    private static final String[] aV = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
    public float a = 0.5F;
    public boolean b;
    public int c = -1;
    public boolean d = true;
    public boolean e;
    public boolean f;
    public boolean g = true;
    public int h = 120;
    public boolean i = true;
    public int j = 2;
    public boolean k = true;
    public List l = Lists.newArrayList();
    public zk m = zk.a;
    public boolean n = true;
    public boolean o = true;
    public boolean p = true;
    public float q = 1.0F;
    public boolean r = true;
    public boolean s = true;
    public boolean t;
    public boolean u = true;
    public boolean v;
    public boolean w;
    public boolean x = true;
    private final Set aW = Sets.newHashSet(zl.values());
    public boolean y;
    public int z;
    public int A;
    public boolean B = true;
    public float C = 1.0F;
    public float D = 1.0F;
    public float E = 0.44366196F;
    public float F = 1.0F;
    public boolean G = true;
    public int H = 4;
    public int I = 1;
    private Map aX = Maps.newEnumMap(bye.class);
    public float J = 0.5F;
    public float K = 1.0F;
    public float L = 1.0F;
    public float M = 0.5412844F;
    public float N = 0.31690142F;
    public int O = 1;
    public boolean P = true;
    public String Q = "";
    public int R = 0;
    public int S = 0;
    public int T = 0;
    public bbv U = new bbv("key.forward", 17, "key.categories.movement");
    public bbv V = new bbv("key.left", 30, "key.categories.movement");
    public bbv W = new bbv("key.back", 31, "key.categories.movement");
    public bbv X = new bbv("key.right", 32, "key.categories.movement");
    public bbv Y = new bbv("key.jump", 57, "key.categories.movement");
    public bbv Z = new bbv("key.sneak", 42, "key.categories.movement");
    public bbv aa = new bbv("key.inventory", 18, "key.categories.inventory");
    public bbv ab = new bbv("key.use", -99, "key.categories.gameplay");
    public bbv ac = new bbv("key.drop", 16, "key.categories.gameplay");
    public bbv ad = new bbv("key.attack", -100, "key.categories.gameplay");
    public bbv ae = new bbv("key.pickItem", -98, "key.categories.gameplay");
    public bbv af = new bbv("key.sprint", 29, "key.categories.gameplay");
    public bbv ag = new bbv("key.chat", 20, "key.categories.multiplayer");
    public bbv ah = new bbv("key.playerlist", 15, "key.categories.multiplayer");
    public bbv ai = new bbv("key.command", 53, "key.categories.multiplayer");
    public bbv aj = new bbv("key.screenshot", 60, "key.categories.misc");
    public bbv ak = new bbv("key.togglePerspective", 63, "key.categories.misc");
    public bbv al = new bbv("key.smoothCamera", 0, "key.categories.misc");
    public bbv am = new bbv("key.fullscreen", 87, "key.categories.misc");
    public bbv an = new bbv("key.streamStartStop", 64, "key.categories.stream");
    public bbv ao = new bbv("key.streamPauseUnpause", 65, "key.categories.stream");
    public bbv ap = new bbv("key.streamCommercial", 0, "key.categories.stream");
    public bbv aq = new bbv("key.streamToggleMic", 0, "key.categories.stream");
    public bbv[] ar = new bbv[]{
        new bbv("key.hotbar.1", 2, "key.categories.inventory"),
        new bbv("key.hotbar.2", 3, "key.categories.inventory"),
        new bbv("key.hotbar.3", 4, "key.categories.inventory"),
        new bbv("key.hotbar.4", 5, "key.categories.inventory"),
        new bbv("key.hotbar.5", 6, "key.categories.inventory"),
        new bbv("key.hotbar.6", 7, "key.categories.inventory"),
        new bbv("key.hotbar.7", 8, "key.categories.inventory"),
        new bbv("key.hotbar.8", 9, "key.categories.inventory"),
        new bbv("key.hotbar.9", 10, "key.categories.inventory")
    };
    public bbv[] as = ArrayUtils.addAll(
        new bbv[]{
            this.ad,
            this.ab,
            this.U,
            this.V,
            this.W,
            this.X,
            this.Y,
            this.Z,
            this.ac,
            this.aa,
            this.ag,
            this.ah,
            this.ae,
            this.ai,
            this.aj,
            this.ak,
            this.al,
            this.af,
            this.an,
            this.ao,
            this.ap,
            this.aq,
            this.am
        },
        this.ar
    );
    protected bby at;
    private File aY;
    public qs au = qs.c;
    public boolean av;
    public int aw;
    public boolean ax;
    public boolean ay;
    public String az = "";
    public boolean aA;
    public boolean aB;
    public boolean aC;
    public float aD = 1.0F;
    public float aE = 1.0F;
    public float aF;
    public float aG;
    public float aH;
    public int aI;
    public int aJ;
    public String aK = "en_US";
    public boolean aL = false;

    public bcr(bby var1, File var2) {
        this.at = var1;
        this.aY = new File(var2, "options.txt");
        bcu.f.a(16.0F);
        this.c = var1.U() ? 12 : 8;
        this.a();
    }

    public bcr() {
    }

    public static String c(int var0) {
        return var0 < 0 ? bxe.a("key.mouseButton", var0 + 101) : Keyboard.getKeyName(var0);
    }

    public static boolean a(bbv var0) {
        if (var0.i() == 0) {
            return false;
        } else {
            return var0.i() < 0 ? Mouse.isButtonDown(var0.i() + 100) : Keyboard.isKeyDown(var0.i());
        }
    }

    public void a(bbv var1, int var2) {
        var1.b(var2);
        this.b();
    }

    public void a(bcu var1, float var2) {
        if (var1 == bcu.b) {
            this.a = var2;
        }

        if (var1 == bcu.c) {
            this.aF = var2;
        }

        if (var1 == bcu.d) {
            this.aG = var2;
        }

        if (var1 == bcu.j) {
            this.h = (int)var2;
        }

        if (var1 == bcu.t) {
            this.q = var2;
            this.at.r.b().b();
        }

        if (var1 == bcu.C) {
            this.F = var2;
            this.at.r.b().b();
        }

        if (var1 == bcu.D) {
            this.E = var2;
            this.at.r.b().b();
        }

        if (var1 == bcu.B) {
            this.D = var2;
            this.at.r.b().b();
        }

        if (var1 == bcu.A) {
            this.C = var2;
            this.at.r.b().b();
        }

        if (var1 == bcu.F) {
            int var3 = this.I;
            this.I = (int)var2;
            if (var3 != var2) {
                this.at.T().b(this.I);
                this.at.C();
            }
        }

        if (var1 == bcu.E) {
            int var4 = this.H;
            this.H = (int)var2;
            if (var4 != var2) {
                this.at.T().a(this.H);
                this.at.C();
            }
        }

        if (var1 == bcu.f) {
            this.c = (int)var2;
        }

        if (var1 == bcu.H) {
            this.J = var2;
        }

        if (var1 == bcu.I) {
            this.K = var2;
            this.at.Z().s();
        }

        if (var1 == bcu.J) {
            this.L = var2;
            this.at.Z().s();
        }

        if (var1 == bcu.K) {
            this.M = var2;
        }

        if (var1 == bcu.L) {
            this.N = var2;
        }
    }

    public void a(bcu var1, int var2) {
        if (var1 == bcu.a) {
            this.b = !this.b;
        }

        if (var1 == bcu.n) {
            this.aI = this.aI + var2 & 3;
        }

        if (var1 == bcu.p) {
            this.aJ = (this.aJ + var2) % 3;
        }

        if (var1 == bcu.g) {
            this.d = !this.d;
        }

        if (var1 == bcu.o) {
            this.k = !this.k;
        }

        if (var1 == bcu.G) {
            this.aL = !this.aL;
            this.at.l.a(this.at.S().a() || this.aL);
        }

        if (var1 == bcu.i) {
            this.f = !this.f;
            this.at.g.a();
        }

        if (var1 == bcu.k) {
            this.g = !this.g;
        }

        if (var1 == bcu.h) {
            this.e = !this.e;
            this.at.c();
        }

        if (var1 == bcu.l) {
            this.i = !this.i;
            this.at.g.a();
        }

        if (var1 == bcu.m) {
            this.j = (this.j + var2) % 3;
            this.at.g.a();
        }

        if (var1 == bcu.q) {
            this.m = zk.a((this.m.a() + var2) % 3);
        }

        if (var1 == bcu.M) {
            this.O = (this.O + var2) % 3;
        }

        if (var1 == bcu.N) {
            this.P = !this.P;
        }

        if (var1 == bcu.O) {
            this.R = (this.R + var2) % 3;
        }

        if (var1 == bcu.P) {
            this.S = (this.S + var2) % 3;
        }

        if (var1 == bcu.Q) {
            this.T = (this.T + var2) % 2;
        }

        if (var1 == bcu.r) {
            this.n = !this.n;
        }

        if (var1 == bcu.s) {
            this.o = !this.o;
        }

        if (var1 == bcu.u) {
            this.p = !this.p;
        }

        if (var1 == bcu.v) {
            this.r = !this.r;
        }

        if (var1 == bcu.w) {
            this.s = !this.s;
        }

        if (var1 == bcu.z) {
            this.y = !this.y;
        }

        if (var1 == bcu.x) {
            this.t = !this.t;
            if (this.at.L() != this.t) {
                this.at.o();
            }
        }

        if (var1 == bcu.y) {
            this.u = !this.u;
            Display.setVSyncEnabled(this.u);
        }

        this.b();
    }

    public float a(bcu var1) {
        if (var1 == bcu.c) {
            return this.aF;
        } else if (var1 == bcu.d) {
            return this.aG;
        } else if (var1 == bcu.e) {
            return this.aH;
        } else if (var1 == bcu.b) {
            return this.a;
        } else if (var1 == bcu.t) {
            return this.q;
        } else if (var1 == bcu.C) {
            return this.F;
        } else if (var1 == bcu.D) {
            return this.E;
        } else if (var1 == bcu.A) {
            return this.C;
        } else if (var1 == bcu.B) {
            return this.D;
        } else if (var1 == bcu.j) {
            return this.h;
        } else if (var1 == bcu.F) {
            return this.I;
        } else if (var1 == bcu.E) {
            return this.H;
        } else if (var1 == bcu.f) {
            return this.c;
        } else if (var1 == bcu.H) {
            return this.J;
        } else if (var1 == bcu.I) {
            return this.K;
        } else if (var1 == bcu.J) {
            return this.L;
        } else if (var1 == bcu.K) {
            return this.M;
        } else {
            return var1 == bcu.L ? this.N : 0.0F;
        }
    }

    public boolean b(bcu var1) {
        switch (var1) {
            case a:
                return this.b;
            case g:
                return this.d;
            case h:
                return this.e;
            case i:
                return this.f;
            case k:
                return this.g;
            case o:
                return this.k;
            case r:
                return this.n;
            case s:
                return this.o;
            case u:
                return this.p;
            case v:
                return this.r;
            case w:
                return this.s;
            case x:
                return this.t;
            case y:
                return this.u;
            case z:
                return this.y;
            case N:
                return this.P;
            case G:
                return this.aL;
            default:
                return false;
        }
    }

    private static String a(String[] var0, int var1) {
        if (var1 < 0 || var1 >= var0.length) {
            var1 = 0;
        }

        return bxe.a(var0[var1]);
    }

    public String c(bcu var1) {
        String var2 = bxe.a(var1.d()) + ": ";
        if (var1.a()) {
            float var6 = this.a(var1);
            float var4 = var1.c(var6);
            if (var1 == bcu.b) {
                if (var4 == 0.0F) {
                    return var2 + bxe.a("options.sensitivity.min");
                } else {
                    return var4 == 1.0F ? var2 + bxe.a("options.sensitivity.max") : var2 + (int)(var4 * 200.0F) + "%";
                }
            } else if (var1 == bcu.c) {
                if (var4 == 0.0F) {
                    return var2 + bxe.a("options.fov.min");
                } else {
                    return var4 == 1.0F ? var2 + bxe.a("options.fov.max") : var2 + (int)(70.0F + var4 * 40.0F);
                }
            } else {
                if (var1 == bcu.j) {
                    return var6 == bcu.a(var1) ? var2 + bxe.a("options.framerateLimit.max") : var2 + (int)var6 + " fps";
                }

                if (var1 == bcu.d) {
                    if (var4 == 0.0F) {
                        return var2 + bxe.a("options.gamma.min");
                    } else {
                        return var4 == 1.0F ? var2 + bxe.a("options.gamma.max") : var2 + "+" + (int)(var4 * 100.0F) + "%";
                    }
                } else if (var1 == bcu.e) {
                    return var2 + (int)(var4 * 400.0F) + "%";
                } else if (var1 == bcu.t) {
                    return var2 + (int)(var4 * 90.0F + 10.0F) + "%";
                } else if (var1 == bcu.D) {
                    return var2 + bdk.b(var4) + "px";
                } else if (var1 == bcu.C) {
                    return var2 + bdk.b(var4) + "px";
                } else if (var1 == bcu.B) {
                    return var2 + bdk.a(var4) + "px";
                } else if (var1 == bcu.f) {
                    return var2 + (int)var6 + " chunks";
                } else if (var1 == bcu.F) {
                    return var6 == 1.0F ? var2 + bxe.a("options.off") : var2 + (int)var6;
                } else if (var1 == bcu.E) {
                    return var6 == 0.0F ? var2 + bxe.a("options.off") : var2 + (int)var6;
                } else if (var1 == bcu.L) {
                    return var2 + cae.a(var4) + " fps";
                } else if (var1 == bcu.K) {
                    return var2 + cae.b(var4) + " Kbps";
                } else if (var1 == bcu.H) {
                    return var2 + String.format("%.3f bpp", cae.c(var4));
                } else {
                    return var4 == 0.0F ? var2 + bxe.a("options.off") : var2 + (int)(var4 * 100.0F) + "%";
                }
            }
        } else {
            if (var1.b()) {
                boolean var5 = this.b(var1);
                return var5 ? var2 + bxe.a("options.on") : var2 + bxe.a("options.off");
            }

            if (var1 == bcu.n) {
                return var2 + a(aP, this.aI);
            }

            if (var1 == bcu.q) {
                return var2 + bxe.a(this.m.b());
            }

            if (var1 == bcu.p) {
                return var2 + a(aQ, this.aJ);
            }

            if (var1 == bcu.m) {
                return var2 + a(aR, this.j);
            }

            if (var1 == bcu.M) {
                return var2 + a(aS, this.O);
            }

            if (var1 == bcu.O) {
                return var2 + a(aT, this.R);
            }

            if (var1 == bcu.P) {
                return var2 + a(aU, this.S);
            }

            if (var1 == bcu.Q) {
                return var2 + a(aV, this.T);
            }

            if (var1 == bcu.l) {
                if (this.i) {
                    return var2 + bxe.a("options.graphics.fancy");
                }

                String var3 = "options.graphics.fast";
                return var2 + bxe.a("options.graphics.fast");
            } else {
                return var2;
            }
        }
    }

    public void a() {
        try {
            if (!this.aY.exists()) {
                return;
            }

            BufferedReader var1 = new BufferedReader(new FileReader(this.aY));
            String var2 = "";
            this.aX.clear();

            while ((var2 = var1.readLine()) != null) {
                try {
                    String[] var3 = var2.split(":");
                    if (var3[0].equals("mouseSensitivity")) {
                        this.a = this.a(var3[1]);
                    }

                    if (var3[0].equals("fov")) {
                        this.aF = this.a(var3[1]);
                    }

                    if (var3[0].equals("gamma")) {
                        this.aG = this.a(var3[1]);
                    }

                    if (var3[0].equals("saturation")) {
                        this.aH = this.a(var3[1]);
                    }

                    if (var3[0].equals("invertYMouse")) {
                        this.b = var3[1].equals("true");
                    }

                    if (var3[0].equals("renderDistance")) {
                        this.c = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("guiScale")) {
                        this.aI = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("particles")) {
                        this.aJ = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("bobView")) {
                        this.d = var3[1].equals("true");
                    }

                    if (var3[0].equals("anaglyph3d")) {
                        this.e = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedOpengl")) {
                        this.f = var3[1].equals("true");
                    }

                    if (var3[0].equals("maxFps")) {
                        this.h = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("fboEnable")) {
                        this.g = var3[1].equals("true");
                    }

                    if (var3[0].equals("difficulty")) {
                        this.au = qs.a(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("fancyGraphics")) {
                        this.i = var3[1].equals("true");
                    }

                    if (var3[0].equals("ao")) {
                        if (var3[1].equals("true")) {
                            this.j = 2;
                        } else if (var3[1].equals("false")) {
                            this.j = 0;
                        } else {
                            this.j = Integer.parseInt(var3[1]);
                        }
                    }

                    if (var3[0].equals("clouds")) {
                        this.k = var3[1].equals("true");
                    }

                    if (var3[0].equals("resourcePacks")) {
                        this.l = aN.fromJson(var2.substring(var2.indexOf(58) + 1), aO);
                        if (this.l == null) {
                            this.l = Lists.newArrayList();
                        }
                    }

                    if (var3[0].equals("lastServer") && var3.length >= 2) {
                        this.az = var2.substring(var2.indexOf(58) + 1);
                    }

                    if (var3[0].equals("lang") && var3.length >= 2) {
                        this.aK = var3[1];
                    }

                    if (var3[0].equals("chatVisibility")) {
                        this.m = zk.a(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("chatColors")) {
                        this.n = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinks")) {
                        this.o = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinksPrompt")) {
                        this.p = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatOpacity")) {
                        this.q = this.a(var3[1]);
                    }

                    if (var3[0].equals("serverTextures")) {
                        this.r = var3[1].equals("true");
                    }

                    if (var3[0].equals("snooperEnabled")) {
                        this.s = var3[1].equals("true");
                    }

                    if (var3[0].equals("fullscreen")) {
                        this.t = var3[1].equals("true");
                    }

                    if (var3[0].equals("enableVsync")) {
                        this.u = var3[1].equals("true");
                    }

                    if (var3[0].equals("hideServerAddress")) {
                        this.v = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedItemTooltips")) {
                        this.w = var3[1].equals("true");
                    }

                    if (var3[0].equals("pauseOnLostFocus")) {
                        this.x = var3[1].equals("true");
                    }

                    if (var3[0].equals("touchscreen")) {
                        this.y = var3[1].equals("true");
                    }

                    if (var3[0].equals("overrideHeight")) {
                        this.A = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("overrideWidth")) {
                        this.z = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("heldItemTooltips")) {
                        this.B = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatHeightFocused")) {
                        this.F = this.a(var3[1]);
                    }

                    if (var3[0].equals("chatHeightUnfocused")) {
                        this.E = this.a(var3[1]);
                    }

                    if (var3[0].equals("chatScale")) {
                        this.C = this.a(var3[1]);
                    }

                    if (var3[0].equals("chatWidth")) {
                        this.D = this.a(var3[1]);
                    }

                    if (var3[0].equals("showInventoryAchievementHint")) {
                        this.G = var3[1].equals("true");
                    }

                    if (var3[0].equals("mipmapLevels")) {
                        this.H = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("anisotropicFiltering")) {
                        this.I = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamBytesPerPixel")) {
                        this.J = this.a(var3[1]);
                    }

                    if (var3[0].equals("streamMicVolume")) {
                        this.K = this.a(var3[1]);
                    }

                    if (var3[0].equals("streamSystemVolume")) {
                        this.L = this.a(var3[1]);
                    }

                    if (var3[0].equals("streamKbps")) {
                        this.M = this.a(var3[1]);
                    }

                    if (var3[0].equals("streamFps")) {
                        this.N = this.a(var3[1]);
                    }

                    if (var3[0].equals("streamCompression")) {
                        this.O = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamSendMetadata")) {
                        this.P = var3[1].equals("true");
                    }

                    if (var3[0].equals("streamPreferredServer") && var3.length >= 2) {
                        this.Q = var2.substring(var2.indexOf(58) + 1);
                    }

                    if (var3[0].equals("streamChatEnabled")) {
                        this.R = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamChatUserFilter")) {
                        this.S = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamMicToggleBehavior")) {
                        this.T = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("forceUnicodeFont")) {
                        this.aL = var3[1].equals("true");
                    }

                    for (bbv var7 : this.as) {
                        if (var3[0].equals("key_" + var7.g())) {
                            var7.b(Integer.parseInt(var3[1]));
                        }
                    }

                    for (bye var17 : bye.values()) {
                        if (var3[0].equals("soundCategory_" + var17.a())) {
                            this.aX.put(var17, this.a(var3[1]));
                        }
                    }

                    for (zl var18 : zl.values()) {
                        if (var3[0].equals("modelPart_" + var18.c())) {
                            this.a(var18, var3[1].equals("true"));
                        }
                    }
                } catch (Exception var8) {
                    aM.warn("Skipping bad option: " + var2);
                }
            }

            bbv.b();
            var1.close();
        } catch (Exception var9) {
            aM.error("Failed to load options", var9);
        }
    }

    private float a(String var1) {
        if (var1.equals("true")) {
            return 1.0F;
        } else {
            return var1.equals("false") ? 0.0F : Float.parseFloat(var1);
        }
    }

    public void b() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.aY));
            var1.println("invertYMouse:" + this.b);
            var1.println("mouseSensitivity:" + this.a);
            var1.println("fov:" + this.aF);
            var1.println("gamma:" + this.aG);
            var1.println("saturation:" + this.aH);
            var1.println("renderDistance:" + this.c);
            var1.println("guiScale:" + this.aI);
            var1.println("particles:" + this.aJ);
            var1.println("bobView:" + this.d);
            var1.println("anaglyph3d:" + this.e);
            var1.println("advancedOpengl:" + this.f);
            var1.println("maxFps:" + this.h);
            var1.println("fboEnable:" + this.g);
            var1.println("difficulty:" + this.au.a());
            var1.println("fancyGraphics:" + this.i);
            var1.println("ao:" + this.j);
            var1.println("clouds:" + this.k);
            var1.println("resourcePacks:" + aN.toJson(this.l));
            var1.println("lastServer:" + this.az);
            var1.println("lang:" + this.aK);
            var1.println("chatVisibility:" + this.m.a());
            var1.println("chatColors:" + this.n);
            var1.println("chatLinks:" + this.o);
            var1.println("chatLinksPrompt:" + this.p);
            var1.println("chatOpacity:" + this.q);
            var1.println("serverTextures:" + this.r);
            var1.println("snooperEnabled:" + this.s);
            var1.println("fullscreen:" + this.t);
            var1.println("enableVsync:" + this.u);
            var1.println("hideServerAddress:" + this.v);
            var1.println("advancedItemTooltips:" + this.w);
            var1.println("pauseOnLostFocus:" + this.x);
            var1.println("touchscreen:" + this.y);
            var1.println("overrideWidth:" + this.z);
            var1.println("overrideHeight:" + this.A);
            var1.println("heldItemTooltips:" + this.B);
            var1.println("chatHeightFocused:" + this.F);
            var1.println("chatHeightUnfocused:" + this.E);
            var1.println("chatScale:" + this.C);
            var1.println("chatWidth:" + this.D);
            var1.println("showInventoryAchievementHint:" + this.G);
            var1.println("mipmapLevels:" + this.H);
            var1.println("anisotropicFiltering:" + this.I);
            var1.println("streamBytesPerPixel:" + this.J);
            var1.println("streamMicVolume:" + this.K);
            var1.println("streamSystemVolume:" + this.L);
            var1.println("streamKbps:" + this.M);
            var1.println("streamFps:" + this.N);
            var1.println("streamCompression:" + this.O);
            var1.println("streamSendMetadata:" + this.P);
            var1.println("streamPreferredServer:" + this.Q);
            var1.println("streamChatEnabled:" + this.R);
            var1.println("streamChatUserFilter:" + this.S);
            var1.println("streamMicToggleBehavior:" + this.T);
            var1.println("forceUnicodeFont:" + this.aL);

            for (bbv var5 : this.as) {
                var1.println("key_" + var5.g() + ":" + var5.i());
            }

            for (bye var13 : bye.values()) {
                var1.println("soundCategory_" + var13.a() + ":" + this.a(var13));
            }

            for (zl var14 : zl.values()) {
                var1.println("modelPart_" + var14.c() + ":" + this.aW.contains(var14));
            }

            var1.close();
        } catch (Exception var6) {
            aM.error("Failed to save options", var6);
        }

        this.c();
    }

    public float a(bye var1) {
        return this.aX.containsKey(var1) ? (Float)this.aX.get(var1) : 1.0F;
    }

    public void a(bye var1, float var2) {
        this.at.X().a(var1, var2);
        this.aX.put(var1, var2);
    }

    public void c() {
        if (this.at.h != null) {
            int var1 = 0;

            for (zl var3 : this.aW) {
                var1 |= var3.a();
            }

            this.at.h.b.a(new jh(this.aK, this.c, this.m, this.n, var1));
        }
    }

    public Set d() {
        return ImmutableSet.copyOf(this.aW);
    }

    public void a(zl var1, boolean var2) {
        if (var2) {
            this.aW.add(var1);
        } else {
            this.aW.remove(var1);
        }

        this.c();
    }

    public void a(zl var1) {
        if (!this.d().contains(var1)) {
            this.aW.add(var1);
        } else {
            this.aW.remove(var1);
        }

        this.c();
    }

    public boolean e() {
        return this.c >= 4 && this.k;
    }
}

