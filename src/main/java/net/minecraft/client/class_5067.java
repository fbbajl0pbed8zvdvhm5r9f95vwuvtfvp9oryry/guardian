package net.minecraft.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5068;
import net.minecraft.class_5076;
import net.minecraft.class_5086;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5067 extends class_5080 {
    private static final Logger field_22867 = LogManager.getLogger();
    public long field_22850;
    public String field_22851;
    public String field_22852;
    public String field_22853;
    public class_5070 field_22854;
    public String field_22855;
    public List field_22856;
    public String field_22857;
    public boolean field_22858;
    public boolean field_22859;
    public int field_22860;
    public int field_22861;
    public int field_22862;
    public int field_22863;
    public String field_22864 = "";
    public String field_22865 = "0";
    public long field_22866 = 0L;

    public String method_22316() {
        return this.field_22853;
    }

    public String method_22322() {
        return this.field_22852;
    }

    public void method_22321(String var1) {
        this.field_22852 = var1;
    }

    public void method_22324(String var1) {
        this.field_22853 = var1;
    }

    public void method_22318(class_5067 var1) {
        this.field_22864 = var1.field_22864;
        this.field_22863 = var1.field_22863;
        this.field_22865 = var1.field_22865;
        this.field_22866 = var1.field_22866;
    }

    public static class_5067 method_22320(JsonObject var0) {
        class_5067 var1 = new class_5067();

        try {
            var1.field_22850 = class_5086.method_22349("id", var0, -1L);
            var1.field_22851 = class_5086.method_22350("remoteSubscriptionId", var0, null);
            var1.field_22852 = class_5086.method_22350("name", var0, null);
            var1.field_22853 = class_5086.method_22350("motd", var0, null);
            var1.field_22854 = method_22326(class_5086.method_22350("state", var0, class_5070.CLOSED.name()));
            var1.field_22855 = class_5086.method_22350("owner", var0, null);
            if (var0.get("players") != null && var0.get("players").isJsonArray()) {
                var1.field_22856 = method_22319(var0.get("players").getAsJsonArray());
                method_22323(var1);
            } else {
                var1.field_22856 = new ArrayList();
            }

            var1.field_22862 = class_5086.method_22348("daysLeft", var0, 0);
            var1.field_22857 = class_5086.method_22350("ip", var0, null);
            var1.field_22858 = class_5086.method_22351("expired", var0, false);
            var1.field_22859 = class_5086.method_22351("minigame", var0, false);
            var1.field_22860 = class_5086.method_22348("difficulty", var0, 0);
            var1.field_22861 = class_5086.method_22348("gameMode", var0, 0);
        } catch (Exception var3) {
            field_22867.error("Could not parse McoServer: " + var3.getMessage());
        }

        return var1;
    }

    private static void method_22323(class_5067 var0) {
        Collections.sort(var0.field_22856, new class_5068());
    }

    private static List method_22319(JsonArray var0) {
        ArrayList var1 = new ArrayList();

        for (JsonElement var3 : var0) {
            try {
                JsonObject var4 = var3.getAsJsonObject();
                class_5076 var5 = new class_5076();
                var5.method_22335(class_5086.method_22350("name", var4, null));
                var5.method_22338(class_5086.method_22350("uuid", var4, null));
                var5.method_22336(class_5086.method_22351("operator", var4, false));
                var1.add(var5);
            } catch (Exception var6) {
            }
        }

        return var1;
    }

    public static class_5067 method_22325(String var0) {
        class_5067 var1 = new class_5067();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1 = method_22320(var3);
        } catch (Exception var4) {
            field_22867.error("Could not parse McoServer: " + var4.getMessage());
        }

        return var1;
    }

    private static class_5070 method_22326(String var0) {
        try {
            return class_5070.valueOf(var0);
        } catch (Exception var2) {
            return class_5070.CLOSED;
        }
    }

    public boolean method_22317(long var1) {
        return var1 - this.field_22866 >= 6000L;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
            .append(this.field_22850)
            .append(this.field_22852)
            .append(this.field_22853)
            .append(this.field_22854)
            .append(this.field_22855)
            .append(this.field_22858)
            .append(this.field_22859)
            .toHashCode();
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this) {
            return true;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        class_5067 var2 = (class_5067)var1;
        return new EqualsBuilder()
            .append(this.field_22850, var2.field_22850)
            .append(this.field_22852, var2.field_22852)
            .append(this.field_22853, var2.field_22853)
            .append(this.field_22854, var2.field_22854)
            .append(this.field_22855, var2.field_22855)
            .append(this.field_22858, var2.field_22858)
            .append(this.field_22859, var2.field_22859)
            .isEquals();
    }
}

