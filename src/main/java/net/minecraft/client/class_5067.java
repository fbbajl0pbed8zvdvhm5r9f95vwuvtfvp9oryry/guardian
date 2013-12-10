package net.minecraft.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@Environment(EnvType.CLIENT)
public class class_5067 {
    public long field_22850;
    public String field_22852;
    public String field_22853;
    public String field_22854;
    public String field_22855;
    public List field_22856;
    public String field_22857;
    public boolean field_22858;
    public int field_22860;
    public int field_22861;
    public int field_22862;
    public int field_22863;
    public String field_22864 = "";
    public String field_22865 = "§70";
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
        this.field_22866 = var1.field_22866;
    }

    public static class_5067 method_22320(JsonObject var0) {
        class_5067 var1 = new class_5067();

        try {
            var1.field_22850 = !var0.get("id").isJsonNull() ? var0.get("id").getAsLong() : -1L;
            var1.field_22852 = !var0.get("name").isJsonNull() ? var0.get("name").getAsString() : null;
            var1.field_22853 = !var0.get("motd").isJsonNull() ? var0.get("motd").getAsString() : null;
            var1.field_22854 = !var0.get("state").isJsonNull() ? var0.get("state").getAsString() : class_5070.CLOSED.name();
            var1.field_22855 = !var0.get("owner").isJsonNull() ? var0.get("owner").getAsString() : null;
            if (var0.get("invited").isJsonArray()) {
                var1.field_22856 = method_22319(var0.get("invited").getAsJsonArray());
            } else {
                var1.field_22856 = new ArrayList();
            }

            var1.field_22862 = !var0.get("daysLeft").isJsonNull() ? var0.get("daysLeft").getAsInt() : 0;
            var1.field_22857 = !var0.get("ip").isJsonNull() ? var0.get("ip").getAsString() : null;
            var1.field_22858 = !var0.get("expired").isJsonNull() && var0.get("expired").getAsBoolean();
            var1.field_22860 = !var0.get("difficulty").isJsonNull() ? var0.get("difficulty").getAsInt() : 0;
            var1.field_22861 = !var0.get("gameMode").isJsonNull() ? var0.get("gameMode").getAsInt() : 0;
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List method_22319(JsonArray var0) {
        ArrayList var1 = new ArrayList();
        Iterator var2 = var0.iterator();

        while (var2.hasNext()) {
            var1.add(((JsonElement)var2.next()).getAsString());
        }

        return var1;
    }

    public static class_5067 method_22325(String var0) {
        class_5067 var1 = new class_5067();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1 = method_22320(var3);
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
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
            .isEquals();
    }
}

