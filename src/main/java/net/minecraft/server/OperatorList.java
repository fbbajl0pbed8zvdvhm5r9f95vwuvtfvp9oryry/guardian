package net.minecraft.server;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class OperatorList extends ServerConfigList {
    public OperatorList(File var1) {
        super(var1);
    }

    @Override
    protected ServerConfigEntry fromJson(JsonObject var1) {
        return new OperatorEntry(var1);
    }

    @Override
    public String[] getNames() {
        String[] var1 = new String[this.values().size()];
        int var2 = 0;

        for (OperatorEntry var4 : this.values().values()) {
            var1[var2++] = ((GameProfile)var4.getKey()).getName();
        }

        return var1;
    }

    protected String toString(GameProfile var1) {
        return var1.getId().toString();
    }

    public GameProfile getOperatorPlayer(String var1) {
        for (OperatorEntry var3 : this.values().values()) {
            if (var1.equalsIgnoreCase(((GameProfile)var3.getKey()).getName())) {
                return (GameProfile)var3.getKey();
            }
        }

        return null;
    }
}

