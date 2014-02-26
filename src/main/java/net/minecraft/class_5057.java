package net.minecraft;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5057 {
    private Map field_22830 = new HashMap();

    public static class_5057 method_22253(String var0, String var1) {
        class_5057 var2 = new class_5057();
        var2.field_22830.put(var0, var1);
        return var2;
    }

    public static class_5057 method_22251() {
        return new class_5057();
    }

    public class_5057 method_22255(String var1, String var2) {
        this.field_22830.put(var1, var2);
        return this;
    }

    public class_5057 method_22252(Object var1, Object var2) {
        this.field_22830.put(String.valueOf(var1), String.valueOf(var2));
        return this;
    }

    public String method_22254() {
        StringBuilder var1 = new StringBuilder();
        Iterator var2 = this.field_22830.keySet().iterator();
        if (!var2.hasNext()) {
            return null;
        }

        String var3 = (String)var2.next();
        var1.append(var3).append("=").append((String)this.field_22830.get(var3));

        while (var2.hasNext()) {
            String var4 = (String)var2.next();
            var1.append("&").append(var4).append("=").append((String)this.field_22830.get(var4));
        }

        return var1.toString();
    }
}

