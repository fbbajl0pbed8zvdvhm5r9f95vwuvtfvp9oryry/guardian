import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ahx {
    public static final ahx[] a = new ahx[16];
    public static final ahx b = new ahx(0, "default", 1).i();
    public static final ahx c = new ahx(1, "flat");
    public static final ahx d = new ahx(2, "largeBiomes");
    public static final ahx e = new ahx(3, "amplified").j();
    public static final ahx f = new ahx(8, "default_1_1", 0).a(false);
    private final int g;
    private final String h;
    private final int i;
    private boolean j;
    private boolean k;
    private boolean l;

    private ahx(int var1, String var2) {
        this(var1, var2, 0);
    }

    private ahx(int var1, String var2, int var3) {
        this.h = var2;
        this.i = var3;
        this.j = true;
        this.g = var1;
        a[var1] = this;
    }

    public String a() {
        return this.h;
    }

    @Environment(EnvType.CLIENT)
    public String b() {
        return "generator." + this.h;
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return this.b() + ".info";
    }

    public int d() {
        return this.i;
    }

    public ahx a(int var1) {
        return this == b && var1 == 0 ? f : this;
    }

    private ahx a(boolean var1) {
        this.j = var1;
        return this;
    }

    private ahx i() {
        this.k = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean e() {
        return this.j;
    }

    public boolean f() {
        return this.k;
    }

    public static ahx a(String var0) {
        for (int var1 = 0; var1 < a.length; var1++) {
            if (a[var1] != null && a[var1].h.equalsIgnoreCase(var0)) {
                return a[var1];
            }
        }

        return null;
    }

    public int g() {
        return this.g;
    }

    private ahx j() {
        this.l = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean h() {
        return this.l;
    }
}

