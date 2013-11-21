package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_9646922 {
    private String f_1928996;
    private String f_7975541;

    public static C_9646922 m_3574797(String var0) {
        C_9646922 var1 = new C_9646922();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.f_1928996 = var3.get("statusMessage").isJsonNull() ? null : var3.get("statusMessage").getAsString();
            var1.f_7975541 = var3.get("buyLink").isJsonNull() ? null : var3.get("buyLink").getAsString();
        } catch (Exception var4) {
        }

        return var1;
    }

    public String m_0810770() {
        return this.f_1928996;
    }

    public String m_9808815() {
        return this.f_7975541;
    }
}

