import java.net.Proxy;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class cai {
    private final String a;
    private final String b;
    private final String c;
    private final Proxy d;
    private static String e = "https://mcoapi.minecraft.net/";

    public cai(String var1, String var2, String var3, Proxy var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    public cau a() {
        String var1 = this.a(cak.a(e + "worlds"));
        return cau.a(var1);
    }

    public car a(long var1) {
        String var3 = this.a(cak.a(e + "worlds" + "/$ID".replace("$ID", String.valueOf(var1))));
        return car.c(var3);
    }

    public cat b(long var1) {
        String var3 = e + "worlds" + "/$ID/join".replace("$ID", "" + var1);
        String var4 = this.a(cak.a(var3, 5000, 30000));
        return cat.a(var4);
    }

    public void a(String var1, String var2) {
        StringBuilder var3 = new StringBuilder();
        var3.append(e).append("worlds");
        var3.append("?name=").append(this.c(var1));
        var3.append("&template=").append(var2);
        this.a(cak.a(var3.toString(), "", 5000, 30000));
    }

    public Boolean b() {
        String var1 = e + "mco" + "/available";
        String var2 = this.a(cak.a(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean c() {
        String var1 = e + "mco" + "/client/outdated";
        String var2 = this.a(cak.a(var1));
        return Boolean.valueOf(var2);
    }

    public int d() {
        String var1 = e + "payments" + "/unused";
        String var2 = this.a(cak.a(var1));
        return Integer.valueOf(var2);
    }

    public void a(long var1, String var3) {
        String var4 = e + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.a(cak.b(var4));
    }

    public void c(long var1) {
        String var3 = e + "invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        this.a(cak.b(var3));
    }

    public car b(long var1, String var3) {
        String var4 = e + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.a(cak.c(var4, ""));
        return car.c(var5);
    }

    public caq d(long var1) {
        String var3 = e + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.a(cak.a(var3));
        return caq.a(var4);
    }

    public void a(long var1, String var3, String var4, int var5, int var6) {
        StringBuilder var7 = new StringBuilder();
        var7.append(e).append("worlds").append("/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        var7.append("?name=").append(this.c(var3));
        if (var4 != null && !var4.trim().equals("")) {
            var7.append("&motd=").append(this.c(var4));
        } else {
            var7.append("&motd=");
        }

        var7.append("&difficulty=").append(var5).append("&gameMode=").append(var6);
        this.a(cak.d(var7.toString(), ""));
    }

    public void c(long var1, String var3) {
        String var4 = e + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)) + "?backupId=" + var3;
        this.a(cak.b(var4, "", 40000, 40000));
    }

    public cbb e() {
        String var1 = e + "worlds" + "/templates";
        String var2 = this.a(cak.a(var1));
        return cbb.a(var2);
    }

    public Boolean e(long var1) {
        String var3 = e + "worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.a(cak.d(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean f(long var1) {
        String var3 = e + "worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.a(cak.d(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean d(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(e).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null && var3.length() > 0) {
            var4.append("?seed=").append(this.c(var3));
        }

        String var5 = this.a(cak.b(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public Boolean e(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(e).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null) {
            var4.append("?template=").append(var3);
        }

        String var5 = this.a(cak.b(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public cay g(long var1) {
        String var3 = this.a(cak.a(e + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return cay.a(var3);
    }

    public int f() {
        String var1 = this.a(cak.a(e + "invites" + "/count/pending"));
        return Integer.parseInt(var1);
    }

    public caw g() {
        String var1 = this.a(cak.a(e + "invites" + "/pending"));
        return caw.a(var1);
    }

    public void a(String var1) {
        this.a(cak.d(e + "invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public cax h() {
        String var1 = this.a(cak.a(e + "mco" + "/buy"));
        return cax.a(var1);
    }

    public String h(long var1) {
        return this.a(cak.a(e + "worlds" + "/$WORLD_ID/backups/download".replace("$WORLD_ID", String.valueOf(var1))));
    }

    public void b(String var1) {
        this.a(cak.d(e + "invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public void i() {
        this.a(cak.c(e + "mco" + "/tos/agreed", ""));
    }

    private String c(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String a(cak var1) {
        caj.a(this.d);
        var1.a("sid", this.a);
        var1.a("user", this.b);
        var1.a("version", this.c);

        try {
            int var2 = var1.a();
            if (var2 == 503) {
                int var3 = var1.b();
                throw new cbe(var3);
            } else if (var2 >= 200 && var2 < 300) {
                return var1.d();
            } else {
                throw new cbd(var1.a(), var1.d(), var1.g(), var1.h());
            }
        } catch (cbc var4) {
            throw new cbd(500, "Server not available!", -1, "");
        }
    }
}

