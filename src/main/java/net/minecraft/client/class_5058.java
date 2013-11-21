package net.minecraft.client;

import java.net.Proxy;
import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5077;

@Environment(EnvType.CLIENT)
public class class_5058 {
    private final String field_22832;
    private final String field_22833;
    private final String field_22834;
    private final Proxy field_22958;
    private static String field_22835 = "https://mcoapi.minecraft.net/";

    public class_5058(String var1, String var2, String var3, Proxy var4) {
        this.field_22832 = var1;
        this.field_22833 = var2;
        this.field_22834 = var3;
        this.field_22958 = var4;
    }

    public class_5072 method_22256() {
        String var1 = this.method_22261(class_5060.method_22294(field_22835 + "worlds"));
        return class_5072.method_22330(var1);
    }

    public class_5067 method_22257(long var1) {
        String var3 = this.method_22261(class_5060.method_22294(field_22835 + "worlds" + "/$ID".replace("$ID", String.valueOf(var1))));
        return class_5067.method_22325(var3);
    }

    public class_5071 method_22268(long var1) {
        String var3 = field_22835 + "worlds" + "/$ID/join".replace("$ID", "" + var1);
        String var4 = this.method_22261(class_5060.method_22295(var3, 5000, 30000));
        return class_5071.method_22329(var4);
    }

    public void method_22259(String var1, String var2) {
        StringBuilder var3 = new StringBuilder();
        var3.append(field_22835).append("worlds");
        var3.append("?name=").append(this.method_22417(var1));
        var3.append("&template=").append(var2);
        this.method_22261(class_5060.method_22419(var3.toString(), "", 5000, 30000));
    }

    public Boolean method_22264() {
        String var1 = field_22835 + "mco" + "/available";
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean method_22267() {
        String var1 = field_22835 + "mco" + "/client/outdated";
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Boolean.valueOf(var2);
    }

    public int method_22418() {
        String var1 = field_22835 + "payments" + "/unused";
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Integer.valueOf(var2);
    }

    public void method_22258(long var1, String var3) {
        String var4 = field_22835 + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.method_22261(class_5060.method_22298(var4));
    }

    public void method_22272(long var1) {
        String var3 = field_22835 + "invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        this.method_22261(class_5060.method_22298(var3));
    }

    public class_5067 method_22265(long var1, String var3) {
        String var4 = field_22835 + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.method_22261(class_5060.method_22302(var4, ""));
        return class_5067.method_22325(var5);
    }

    public class_5066 method_22275(long var1) {
        String var3 = field_22835 + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_22261(class_5060.method_22294(var3));
        return class_5066.method_22315(var4);
    }

    public void method_22260(long var1, String var3, String var4, int var5, int var6) {
        StringBuilder var7 = new StringBuilder();
        var7.append(field_22835).append("worlds").append("/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        var7.append("?name=").append(this.method_22417(var3));
        if (var4 != null && !var4.trim().equals("")) {
            var7.append("&motd=").append(this.method_22417(var4));
        } else {
            var7.append("&motd=");
        }

        var7.append("&difficulty=").append(var5).append("&gameMode=").append(var6);
        this.method_22261(class_5060.method_22304(var7.toString(), ""));
    }

    public void method_22269(long var1, String var3) {
        String var4 = field_22835 + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)) + "?backupId=" + var3;
        this.method_22261(class_5060.method_22299(var4, "", 40000, 40000));
    }

    public class_5082 method_22271() {
        String var1 = field_22835 + "worlds" + "/templates";
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5082.method_22346(var2);
    }

    public Boolean method_22284(long var1) {
        String var3 = field_22835 + "worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_22261(class_5060.method_22304(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_22287(long var1) {
        String var3 = field_22835 + "worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_22261(class_5060.method_22304(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_22282(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(field_22835).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null && var3.length() > 0) {
            var4.append("?seed=").append(this.method_22417(var3));
        }

        String var5 = this.method_22261(class_5060.method_22299(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public Boolean method_22285(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(field_22835).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null) {
            var4.append("?template=").append(var3);
        }

        String var5 = this.method_22261(class_5060.method_22299(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public class_5078 method_22288(long var1) {
        String var3 = this.method_22261(class_5060.method_22294(field_22835 + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return class_5078.method_22342(var3);
    }

    public int method_22277() {
        String var1 = this.method_22261(class_5060.method_22294(field_22835 + "invites" + "/count/pending"));
        return Integer.parseInt(var1);
    }

    public class_5075 method_22280() {
        String var1 = this.method_22261(class_5060.method_22294(field_22835 + "invites" + "/pending"));
        return class_5075.method_22333(var1);
    }

    public void method_22262(String var1) {
        this.method_22261(class_5060.method_22304(field_22835 + "invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public class_5077 method_22283() {
        String var1 = this.method_22261(class_5060.method_22294(field_22835 + "mco" + "/buy"));
        return class_5077.method_22340(var1);
    }

    public String method_22289(long var1) {
        return this.method_22261(class_5060.method_22294(field_22835 + "worlds" + "/$WORLD_ID/backups/download".replace("$WORLD_ID", String.valueOf(var1))));
    }

    public void method_22266(String var1) {
        this.method_22261(class_5060.method_22304(field_22835 + "invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public void method_22286() {
        this.method_22261(class_5060.method_22302(field_22835 + "mco" + "/tos/agreed", ""));
    }

    private String method_22417(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String method_22261(class_5060 var1) {
        class_5059.method_22291(this.field_22958);
        var1.method_22296("sid", this.field_22832);
        var1.method_22296("user", this.field_22833);
        var1.method_22296("version", this.field_22834);

        try {
            int var2 = var1.method_22292();
            if (var2 == 503) {
                int var3 = var1.method_22297();
                throw new class_5085(var3);
            } else if (var2 >= 200 && var2 < 300) {
                return var1.method_22300();
            } else {
                throw new class_5084(var1.method_22292(), var1.method_22300(), var1.method_22306(), var1.method_22307());
            }
        } catch (class_5083 var4) {
            throw new class_5084(500, "Server not available!", -1, "");
        }
    }
}

