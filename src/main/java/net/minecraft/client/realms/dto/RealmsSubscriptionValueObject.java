package net.minecraft.client.realms.dto;

import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionValueObject extends ValueObject {
    public long startDate;
    public int daysLeft;

    public static RealmsSubscriptionValueObject parse(String var0) {
        RealmsSubscriptionValueObject var1 = new RealmsSubscriptionValueObject();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1.startDate = var3.get("startDate").getAsLong();
            var1.daysLeft = var3.get("daysLeft").getAsInt();
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
    }
}

