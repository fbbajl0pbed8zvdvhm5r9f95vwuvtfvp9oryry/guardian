package net.minecraft.client.realms.dto;

import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerAdressValueObject extends ValueObject {
    public String serverAddress;

    public static ServerAdressValueObject getServerAdress(String var0) {
        JsonParser var1 = new JsonParser();
        ServerAdressValueObject var2 = new ServerAdressValueObject();

        try {
            JsonObject var3 = var1.parse(var0).getAsJsonObject();
            var2.serverAddress = var3.get("address").getAsString();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var2;
    }
}

