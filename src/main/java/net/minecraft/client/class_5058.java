package net.minecraft.client;

import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5057;
import net.minecraft.class_5073;
import net.minecraft.class_5077;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5058 {
    private static final Logger field_22831 = LogManager.getLogger();
    private final String field_22832;
    private final String field_22833;
    private final String field_22834;
    private static String field_22835 = "mcoapi.minecraft.net";

    public class_5058(String var1, String var2, String var3, Proxy var4) {
        this.field_22832 = var1;
        this.field_22833 = var2;
        this.field_22834 = var3;
        class_5059.method_22291(var4);
    }

    public class_5072 method_22256() {
        String var1 = this.method_22270("worlds");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5072.method_22330(var2);
    }

    public class_5067 method_22257(long var1) {
        String var3 = this.method_22270("worlds" + "/$ID".replace("$ID", String.valueOf(var1)));
        String var4 = this.method_22261(class_5060.method_22294(var3));
        return class_5067.method_22325(var4);
    }

    public class_5071 method_22268(long var1) {
        String var3 = this.method_22270("worlds" + "/$ID/join".replace("$ID", "" + var1));
        String var4 = this.method_22261(class_5060.method_22295(var3, 5000, 30000));
        return class_5071.method_22329(var4);
    }

    public void method_22259(long var1, String var3, String var4) {
        String var5 = class_5057.method_22253("name", var3).method_22255("template", var4).method_22254();
        String var6 = this.method_22263("worlds" + "/$WORLD_ID/initialize".replace("$WORLD_ID", String.valueOf(var1)), var5);
        this.method_22261(class_5060.method_22299(var6, "", 5000, 10000));
    }

    public Boolean method_22264() {
        String var1 = this.method_22270("mco/available");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Boolean.valueOf(var2);
    }

    public Boolean method_22267() {
        String var1 = this.method_22270("mco/client/outdated");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Boolean.valueOf(var2);
    }

    public void method_22258(long var1, String var3) {
        String var4 = this.method_22270("invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3));
        this.method_22261(class_5060.method_22298(var4));
    }

    public void method_22272(long var1) {
        String var3 = this.method_22270("invites" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        this.method_22261(class_5060.method_22298(var3));
    }

    public class_5067 method_22265(long var1, String var3) {
        String var4 = this.method_22270("invites" + "/$WORLD_ID/invite/$USER_NAME".replace("$WORLD_ID", String.valueOf(var1)).replace("$USER_NAME", var3));
        String var5 = this.method_22261(class_5060.method_22302(var4, ""));
        return class_5067.method_22325(var5);
    }

    public class_5066 method_22275(long var1) {
        String var3 = this.method_22270("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.method_22261(class_5060.method_22294(var3));
        return class_5066.method_22315(var4);
    }

    public void method_22260(long var1, String var3, String var4, int var5, int var6) {
        class_5057 var7 = class_5057.method_22253("name", var3);
        if (var4 != null) {
            var7 = var7.method_22255("motd", var4);
        }

        String var8 = var7.method_22252("difficulty", var5).method_22252("gameMode", var6).method_22254();
        String var9 = this.method_22263("worlds" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)), var8);
        this.method_22261(class_5060.method_22304(var9, ""));
    }

    public void method_22269(long var1, String var3) {
        String var4 = this.method_22263("worlds" + "/$WORLD_ID/backups".replace("$WORLD_ID", String.valueOf(var1)), "backupId=" + var3);
        this.method_22261(class_5060.method_22299(var4, "", 40000, 40000));
    }

    public class_5082 method_22271() {
        String var1 = this.method_22270("worlds/templates");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5082.method_22346(var2);
    }

    public class_5082 method_22274() {
        String var1 = this.method_22270("worlds/minigames");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5082.method_22346(var2);
    }

    public Boolean method_22273(long var1, String var3) {
        String var4 = "/minigames/$MINIGAME_ID/$WORLD_ID".replace("$MINIGAME_ID", var3).replace("$WORLD_ID", String.valueOf(var1));
        String var5 = this.method_22270("worlds" + var4);
        return Boolean.valueOf(this.method_22261(class_5060.method_22304(var5, "")));
    }

    public Boolean method_22278(long var1) {
        String var3 = "/minigames/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_22270("worlds" + var3);
        return Boolean.valueOf(this.method_22261(class_5060.method_22298(var4)));
    }

    public class_5073 method_22281(long var1) {
        String var3 = "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        String var4 = this.method_22270("ops" + var3);
        return class_5073.method_22331(this.method_22261(class_5060.method_22294(var4)));
    }

    public class_5073 method_22276(long var1, String var3) {
        String var4 = class_5057.method_22253("profileName", var3).method_22254();
        String var5 = "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        String var6 = this.method_22263("ops" + var5, var4);
        return class_5073.method_22331(this.method_22261(class_5060.method_22302(var6, "")));
    }

    public class_5073 method_22279(long var1, String var3) {
        String var4 = class_5057.method_22253("profileName", var3).method_22254();
        String var5 = "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1));
        String var6 = this.method_22263("ops" + var5, var4);
        return class_5073.method_22331(this.method_22261(class_5060.method_22298(var6)));
    }

    public Boolean method_22284(long var1) {
        String var3 = this.method_22270("worlds" + "/$WORLD_ID/open".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.method_22261(class_5060.method_22304(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_22287(long var1) {
        String var3 = this.method_22270("worlds" + "/$WORLD_ID/close".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.method_22261(class_5060.method_22304(var3, ""));
        return Boolean.valueOf(var4);
    }

    public Boolean method_22282(long var1, String var3) {
        class_5057 var4 = class_5057.method_22251();
        if (var3 != null && var3.length() > 0) {
            var4 = var4.method_22255("seed", var3);
        }

        String var5 = this.method_22263("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)), var4.method_22254());
        String var6 = this.method_22261(class_5060.method_22299(var5, "", 30000, 80000));
        return Boolean.valueOf(var6);
    }

    public Boolean method_22285(long var1, String var3) {
        class_5057 var4 = class_5057.method_22251();
        if (var3 != null) {
            var4 = var4.method_22255("template", var3);
        }

        String var5 = this.method_22263("worlds" + "/$WORLD_ID/reset".replace("$WORLD_ID", String.valueOf(var1)), var4.method_22254());
        String var6 = this.method_22261(class_5060.method_22299(var5, "", 30000, 80000));
        return Boolean.valueOf(var6);
    }

    public class_5078 method_22288(long var1) {
        String var3 = this.method_22270("subscriptions" + "/$WORLD_ID".replace("$WORLD_ID", String.valueOf(var1)));
        String var4 = this.method_22261(class_5060.method_22294(var3));
        return class_5078.method_22342(var4);
    }

    public int method_22277() {
        String var1 = this.method_22270("invites/count/pending");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return Integer.parseInt(var2);
    }

    public class_5075 method_22280() {
        String var1 = this.method_22270("invites/pending");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5075.method_22333(var2);
    }

    public void method_22262(String var1) {
        String var2 = this.method_22270("invites" + "/accept/$INVITATION_ID".replace("$INVITATION_ID", var1));
        this.method_22261(class_5060.method_22304(var2, ""));
    }

    public class_5077 method_22283() {
        String var1 = this.method_22270("mco/buy");
        String var2 = this.method_22261(class_5060.method_22294(var1));
        return class_5077.method_22340(var2);
    }

    public String method_22289(long var1) {
        String var3 = this.method_22270("worlds" + "/$WORLD_ID/backups/download".replace("$WORLD_ID", String.valueOf(var1)));
        return this.method_22261(class_5060.method_22294(var3));
    }

    public void method_22266(String var1) {
        String var2 = this.method_22270("invites" + "/reject/$INVITATION_ID".replace("$INVITATION_ID", var1));
        this.method_22261(class_5060.method_22304(var2, ""));
    }

    public void method_22286() {
        String var1 = this.method_22270("mco/tos/agreed");
        this.method_22261(class_5060.method_22302(var1, ""));
    }

    private String method_22270(String var1) {
        return this.method_22263(var1, null);
    }

    private String method_22263(String var1, String var2) {
        try {
            URI var3 = new URI("https", field_22835, "/" + var1, var2, null);
            return var3.toASCIIString();
        } catch (URISyntaxException var4) {
            var4.printStackTrace();
            return null;
        }
    }

    private String method_22261(class_5060 var1) {
        var1.method_22296("sid", this.field_22832);
        var1.method_22296("user", this.field_22833);
        var1.method_22296("version", this.field_22834);

        try {
            int var2 = var1.method_22292();
            if (var2 == 503) {
                int var3 = var1.method_22297();
                throw new class_5085(var3);
            }

            if (var2 >= 200 && var2 < 300) {
                return var1.method_22300();
            }

            if (var2 == 401) {
                field_22831.info("Could not authorize you against Realms server: " + var1.method_22301("WWW-Authenticate"));
            }

            throw new class_5084(var1.method_22292(), var1.method_22300(), var1.method_22306(), var1.method_22307());
        } catch (class_5083 var4) {
            throw new class_5084(500, "Server not available!", -1, "");
        }
    }
}

