import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum bcu {
    a("options.invertMouse", false, true),
    b("options.sensitivity", true, false),
    c("options.fov", true, false),
    d("options.gamma", true, false),
    e("options.saturation", true, false),
    f("options.renderDistance", true, false, 2.0F, 16.0F, 1.0F),
    g("options.viewBobbing", false, true),
    h("options.anaglyph", false, true),
    i("options.advancedOpengl", false, true),
    j("options.framerateLimit", true, false, 10.0F, 260.0F, 10.0F),
    k("options.fboEnable", false, true),
    l("options.graphics", false, false),
    m("options.ao", false, false),
    n("options.guiScale", false, false),
    o("options.renderClouds", false, true),
    p("options.particles", false, false),
    q("options.chat.visibility", false, false),
    r("options.chat.color", false, true),
    s("options.chat.links", false, true),
    t("options.chat.opacity", true, false),
    u("options.chat.links.prompt", false, true),
    v("options.serverTextures", false, true),
    w("options.snooper", false, true),
    x("options.fullscreen", false, true),
    y("options.vsync", false, true),
    z("options.touchscreen", false, true),
    A("options.chat.scale", true, false),
    B("options.chat.width", true, false),
    C("options.chat.height.focused", true, false),
    D("options.chat.height.unfocused", true, false),
    E("options.mipmapLevels", true, false, 0.0F, 4.0F, 1.0F),
    F("options.anisotropicFiltering", true, false, 1.0F, 16.0F, 0.0F),
    G("options.forceUnicodeFont", false, true),
    H("options.stream.bytesPerPixel", true, false),
    I("options.stream.micVolumne", true, false),
    J("options.stream.systemVolume", true, false),
    K("options.stream.kbps", true, false),
    L("options.stream.fps", true, false),
    M("options.stream.compression", false, false),
    N("options.stream.sendMetadata", false, true),
    O("options.stream.chat.enabled", false, false),
    P("options.stream.chat.userFilter", false, false),
    Q("options.stream.micToggleBehavior", false, false);

    private final boolean R;
    private final boolean S;
    private final String T;
    private final float U;
    private float V;
    private float W;

    public static bcu a(int var0) {
        for (bcu var4 : values()) {
            if (var4.c() == var0) {
                return var4;
            }
        }

        return null;
    }

    bcu(String var3, boolean var4, boolean var5) {
        this(var3, var4, var5, 0.0F, 1.0F, 0.0F);
    }

    bcu(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
        this.T = var3;
        this.R = var4;
        this.S = var5;
        this.V = var6;
        this.W = var7;
        this.U = var8;
    }

    public boolean a() {
        return this.R;
    }

    public boolean b() {
        return this.S;
    }

    public int c() {
        return this.ordinal();
    }

    public String d() {
        return this.T;
    }

    public float f() {
        return this.W;
    }

    public void a(float var1) {
        this.W = var1;
    }

    public float c(float var1) {
        return py.a((this.e(var1) - this.V) / (this.W - this.V), 0.0F, 1.0F);
    }

    public float d(float var1) {
        return this.e(this.V + (this.W - this.V) * py.a(var1, 0.0F, 1.0F));
    }

    public float e(float var1) {
        var1 = this.f(var1);
        return py.a(var1, this.V, this.W);
    }

    protected float f(float var1) {
        if (this.U > 0.0F) {
            var1 = this.U * Math.round(var1 / this.U);
        }

        return var1;
    }
}

