package net.minecraft.client;

import java.net.URLEncoder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class class_1506 {
    private static class_1520 field_5895 = class_1520.method_5126();
    private final String field_5896;
    private final String field_5897;
    private static String field_5898 = "https://mcoapi.minecraft.net/";

    public class_1506(Session var1) {
        this.field_5896 = var1.field_1048;
        this.field_5897 = var1.username;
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

    public void method_5085(String var1, String var2, String var3) {
        String var4 = field_5898 + "worlds" + "/$NAME/$LOCATION_ID".replace("$NAME", this.method_5084(var1)).replace("$LOCATION_ID", var3);
        if (var2 != null && !var2.trim().equals("")) {
            var4 = var4 + "?motd=" + this.method_5084(var2);
        }

        this.method_5083(class_1508.method_5102(var4, ""));
    }

    public Boolean method_5086() {
        String var1 = field_5898 + "mco" + "/available";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return Boolean.valueOf(var2);
    }

    public int method_5089() {
        String var1 = field_5898 + "payments" + "/unused";
        String var2 = this.method_5083(class_1508.method_5096(var1));
        return Integer.valueOf(var2);
    }

    public void method_5081(long var1, String var3) {
        String var4 = field_5898 + "worlds" + "/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        this.method_5083(class_1508.method_5100(var4));
    }

    public class_1513 method_5088(long var1, String var3) {
        String var4 = field_5898 + "worlds" + "/$WORLD_ID/invites/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3);
        String var5 = this.method_5083(class_1508.method_5102(var4, ""));
        return class_1513.method_5119(var5);
    }

    public void method_5082(long var1, String var3, String var4) {
        String var5 = field_5898 + "worlds" + "/$WORLD_ID/$NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$NAME", this.method_5084(var3));
        if (var4 != null && !var4.trim().equals("")) {
            var5 = var5 + "?motd=" + this.method_5084(var4);
        }

        this.method_5083(class_1508.method_5104(var5, ""));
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

    public Boolean method_5091(long var1) {
        String var3 = field_5898 + "worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_5083(class_1508.method_5101(var3, "", 30000, 80000));
        return Boolean.valueOf(var4);
    }

    public class_4529 method_21788() {
        String var1 = this.method_5083(class_1508.method_5096(field_5898 + "worlds" + "/locations"));
        return class_4529.method_21791(var1);
    }

    public class_1518 method_5093(long var1) {
        String var3 = this.method_5083(class_1508.method_5096(field_5898 + "subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1))));
        return class_1518.method_5122(var3);
    }

    private String method_5084(String var1) {
        return URLEncoder.encode(var1, "UTF-8");
    }

    private String method_5083(class_1508 var1) {
        var1.method_5097("sid", this.field_5896);
        var1.method_5097("user", this.field_5897);
        if (field_5895 instanceof class_1522) {
            class_1523 var2 = (class_1523)field_5895.method_5124();
            var1.method_5097((String)var2.method_5127(), (String)var2.method_5129());
        }

        try {
            int var5 = var1.method_5094();
            if (var5 == 503) {
                throw new class_1517(10);
            }

            if (var5 >= 200 && var5 < 300) {
                class_1520 var3 = var1.method_5099();
                if (var3 instanceof class_1522) {
                    field_5895 = var3;
                }

                return var1.method_5103();
            } else {
                throw new class_1516(var1.method_5094(), var1.method_5103());
            }
        } catch (class_1507 var4) {
            throw new class_1516(500, "Server not available!");
        }
    }
}

