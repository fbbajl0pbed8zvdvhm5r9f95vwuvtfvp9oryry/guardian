package net.minecraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5086 {
    public static String method_22350(String var0, JsonObject var1, String var2) {
        JsonElement var3 = var1.get(var0);
        if (var3 != null) {
            return var3.isJsonNull() ? var2 : var3.getAsString();
        } else {
            return var2;
        }
    }

    public static int method_22348(String var0, JsonObject var1, int var2) {
        JsonElement var3 = var1.get(var0);
        if (var3 != null) {
            return var3.isJsonNull() ? var2 : var3.getAsInt();
        } else {
            return var2;
        }
    }

    public static long method_22349(String var0, JsonObject var1, long var2) {
        JsonElement var4 = var1.get(var0);
        if (var4 != null) {
            return var4.isJsonNull() ? var2 : var4.getAsLong();
        } else {
            return var2;
        }
    }

    public static boolean method_22351(String var0, JsonObject var1, boolean var2) {
        JsonElement var3 = var1.get(var0);
        if (var3 != null) {
            return var3.isJsonNull() ? var2 : var3.getAsBoolean();
        } else {
            return var2;
        }
    }

    public static Date method_22347(String var0, JsonObject var1) {
        JsonElement var2 = var1.get(var0);
        return var2 != null ? new Date(Long.parseLong(var2.getAsString())) : new Date();
    }
}

