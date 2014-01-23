import com.google.common.collect.Lists;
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
public class car {
    public long a;
    public String b;
    public String c;
    public String d;
    public String e;
    public List f;
    public String g;
    public boolean h;
    public int i;
    public int j;
    public int k;
    public int l;
    public String m = "";
    public String n = "§70";
    public long o = 0L;

    public String a() {
        return this.c;
    }

    public String b() {
        return this.b;
    }

    public void a(String var1) {
        this.b = var1;
    }

    public void b(String var1) {
        this.c = var1;
    }

    public void a(car var1) {
        this.m = var1.m;
        this.l = var1.l;
        this.o = var1.o;
    }

    public static car a(JsonObject var0) {
        car var1 = new car();

        try {
            var1.a = !var0.get("id").isJsonNull() ? var0.get("id").getAsLong() : -1L;
            var1.b = !var0.get("name").isJsonNull() ? var0.get("name").getAsString() : null;
            var1.c = !var0.get("motd").isJsonNull() ? var0.get("motd").getAsString() : null;
            var1.d = !var0.get("state").isJsonNull() ? var0.get("state").getAsString() : cas.a.name();
            var1.e = !var0.get("owner").isJsonNull() ? var0.get("owner").getAsString() : null;
            if (var0.get("invited").isJsonArray()) {
                var1.f = a(var0.get("invited").getAsJsonArray());
            } else {
                var1.f = Lists.newArrayList();
            }

            var1.k = !var0.get("daysLeft").isJsonNull() ? var0.get("daysLeft").getAsInt() : 0;
            var1.g = !var0.get("ip").isJsonNull() ? var0.get("ip").getAsString() : null;
            var1.h = !var0.get("expired").isJsonNull() && var0.get("expired").getAsBoolean();
            var1.i = !var0.get("difficulty").isJsonNull() ? var0.get("difficulty").getAsInt() : 0;
            var1.j = !var0.get("gameMode").isJsonNull() ? var0.get("gameMode").getAsInt() : 0;
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List a(JsonArray var0) {
        ArrayList var1 = Lists.newArrayList();
        Iterator var2 = var0.iterator();

        while (var2.hasNext()) {
            var1.add(((JsonElement)var2.next()).getAsString());
        }

        return var1;
    }

    public static car c(String var0) {
        car var1 = new car();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1 = a(var3);
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
    }

    public boolean a(long var1) {
        return var1 - this.o >= 6000L;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37).append(this.a).append(this.b).append(this.c).append(this.d).append(this.e).append(this.h).toHashCode();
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

        car var2 = (car)var1;
        return new EqualsBuilder()
            .append(this.a, var2.a)
            .append(this.b, var2.b)
            .append(this.c, var2.c)
            .append(this.d, var2.d)
            .append(this.e, var2.e)
            .append(this.h, var2.h)
            .isEquals();
    }
}

