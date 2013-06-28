package net.minecraft.client;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class class_1506 {
    private final String field_5896;
    private final String field_5897;
    private static String field_5898 = "https://mcoapi.minecraft.net/";

    public class_1506(Session var1) {
        this.field_5896 = var1.getSessionId();
        this.field_5897 = var1.getUsername();
    }

    public class_1515 method_5079() {
        String var1 = this.method_5083(class_1508.method_5096(field_5898 + "worlds"));
        return class_1515.method_5121(var1);
    }

    public class_1513 method_5080(long var1) {
        String var3 = this.method_5083(class_1508.method_5096(field_5898 + "worlds" + "/$ID".replace("$ID", String.valueOf(var1))));
        return class_1513.method_5119(var3);
    }

    public class_1514 method_5087(long var1) {
        String var3 = field_5898 + "worlds" + "/$ID/join".replace("$ID", "" + var1);
        String var4 = this.method_5083(class_1508.method_5096(var3));
        return class_1514.method_5120(var4);
    }

    public void method_5085(String var1, String var2, String var3, String var4) {
        StringBuilder var5 = new StringBuilder();
        var5.append(field_5898).append("worlds").append("/$NAME/$LOCATION_ID".replace("$NAME", this.method_5084(var1)));
        HashMap var6 = new HashMap();
        if (var2 != null && !var2.trim().equals("")) {
            var6.put("motd", var2);
        }

        if (var3 != null && !var3.equals("")) {
            var6.put("seed", var3);
        }

        var6.put("template", var4);
        if (!var6.isEmpty()) {
            boolean var7 = true;

            for (Entry var9 : var6.entrySet()) {
                if (var7) {
                    var5.append("?");
                    var7 = false;
                } else {
                    var5.append("&");
                }

                var5.append((String)var9.getKey()).append("=").append(this.method_5084((String)var9.getValue()));
            }
        }

        this.method_5083(class_1508.method_5098(var5.toString(), "", 5000, 30000));
    }

    public Boolean method_5086() {
        String var1 = field_5898 + "mco" + "/available";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean method_5688() {
        String var1 = field_5898 + "mco" + "/client/outdated";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return Boolean.valueOf(var2);
    }

    public int method_5089() {
        String var1 = field_5898 + "payments" + "/unused";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return Integer.valueOf(var2);
    }

    public void method_5081(long var1, String var3) {
        String var4 = field_5898 + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.method_5083(class_1508.method_5100(var4));
    }

    public void method_5689(long var1) {
        String var3 = field_5898 + "invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        this.method_5083(class_1508.method_5100(var3));
    }

    public class_1513 method_5088(long var1, String var3) {
        String var4 = field_5898 + "invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.method_5083(class_1508.method_5102(var4, ""));
        return class_1513.method_5119(var5);
    }

    public class_1622 method_5691(long var1) {
        String var3 = field_5898 + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_5083(class_1508.method_5096(var3));
        return class_1622.method_5699(var4);
    }

    public void method_5082(long var1, String var3, String var4, int var5, int var6) {
        StringBuilder var7 = new StringBuilder();
        var7.append(field_5898).append("worlds").append("/$WORLD_ID/$NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$NAME", this.method_5084(var3)));
        if (var4 != null && !var4.trim().equals("")) {
            var7.append("?motd=").append(this.method_5084(var4));
        }

        var7.append("&difficulty=").append(var5).append("&gameMode=").append(var6);
        this.method_5083(class_1508.method_5104(var7.toString(), ""));
    }

    public void method_5690(long var1, String var3) {
        String var4 = field_5898 + "worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)) + "?backupId=" + var3;
        this.method_5083(class_1508.method_5104(var4, ""));
    }

    public class_1626 method_5692() {
        String var1 = field_5898 + "worlds" + "/templates";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return class_1626.method_5704(var2);
    }

    public Boolean method_5090(long var1) {
        String var3 = field_5898 + "worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_5083(class_1508.method_5104(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_5092(long var1) {
        String var3 = field_5898 + "worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_5083(class_1508.method_5104(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_5091(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(field_5898).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null && var3.length() > 0) {
            var4.append("?seed=").append(this.method_5084(var3));
        }

        String var5 = this.method_5083(class_1508.method_5101(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public Boolean method_5693(long var1, String var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append(field_5898).append("worlds").append("/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)));
        if (var3 != null) {
            var4.append("?template=").append(var3);
        }

        String var5 = this.method_5083(class_1508.method_5101(var4.toString(), "", 30000, 80000));
        return Boolean.valueOf(var5);
    }

    public class_1518 method_5093(long var1) {
        String var3 = this.method_5083(class_1508.method_5096(field_5898 + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return class_1518.method_5122(var3);
    }

    public int method_5694() {
        String var1 = this.method_5083(class_1508.method_5096(field_5898 + "invites" + "/count/pending"));
        return Integer.parseInt(var1);
    }

    public class_1624 method_5695() {
        String var1 = this.method_5083(class_1508.method_5096(field_5898 + "invites" + "/pending"));
        return class_1624.method_5702(var1);
    }

    public void method_5686(String var1) {
        this.method_5083(class_1508.method_5104(field_5898 + "invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    public void method_5687(String var1) {
        this.method_5083(class_1508.method_5104(field_5898 + "invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1), ""));
    }

    private String method_5084(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String method_5083(class_1508 var1) {
        var1.method_5097("sid", this.field_5896);
        var1.method_5097("user", this.field_5897);
        var1.method_5097("version", "1.6.1");

        try {
            int var2 = var1.method_5094();
            if (var2 == 503) {
                int var3 = var1.method_5696();
                throw new class_1517(var3);
            } else if (var2 >= 200 && var2 < 300) {
                return var1.method_5103();
            } else {
                throw new class_1516(var1.method_5094(), var1.method_5103(), var1.method_5697());
            }
        } catch (class_1507 var4) {
            throw new class_1516(500, "Server not available!", -1);
        }
    }
}

