package net.minecraft.server;

import com.google.gson.JsonObject;
import java.util.Date;

public class BannedIpEntry extends BanEntry {
    public BannedIpEntry(String var1) {
        this(var1, null, null, null, null);
    }

    public BannedIpEntry(String var1, Date var2, String var3, Date var4, String var5) {
        super(var1, var2, var3, var4, var5);
    }

    public BannedIpEntry(JsonObject var1) {
        super(getIpFromJson(var1), var1);
    }

    private static String getIpFromJson(JsonObject var0) {
        return var0.has("ip") ? var0.get("ip").getAsString() : null;
    }

    @Override
    protected void serialize(JsonObject var1) {
        if (this.getKey() != null) {
            var1.addProperty("ip", (String)this.getKey());
            super.serialize(var1);
        }
    }
}

