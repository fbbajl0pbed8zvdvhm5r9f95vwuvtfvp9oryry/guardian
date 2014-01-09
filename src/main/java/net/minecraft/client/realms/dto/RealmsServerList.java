package net.minecraft.client.realms.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsServerList extends ValueObject {
    public List servers;

    public static RealmsServerList parse(String var0) {
        RealmsServerList var1 = new RealmsServerList();
        var1.servers = Lists.newArrayList();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            if (var3.get("servers").isJsonArray()) {
                JsonArray var4 = var3.get("servers").getAsJsonArray();
                Iterator var5 = var4.iterator();

                while (var5.hasNext()) {
                    var1.servers.add(RealmsServer.parse(((JsonElement)var5.next()).getAsJsonObject()));
                }
            }
        } catch (JsonIOException var6) {
        } catch (JsonSyntaxException var7) {
        }

        return var1;
    }
}

