package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_23620635 {
    private String f_69745871;
    private String f_12125227;

    public static C_23620635 m_64030301(String var0) {
        C_23620635 var1 = new C_23620635();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.f_69745871 = var3.get("statusMessage").isJsonNull() ? null : var3.get("statusMessage").getAsString();
            var1.f_12125227 = var3.get("buyLink").isJsonNull() ? null : var3.get("buyLink").getAsString();
        } catch (Exception var4) {
        }

        return var1;
    }

    public String m_46411945() {
        return this.f_69745871;
    }

    public String m_69961557() {
        return this.f_12125227;
    }
}

