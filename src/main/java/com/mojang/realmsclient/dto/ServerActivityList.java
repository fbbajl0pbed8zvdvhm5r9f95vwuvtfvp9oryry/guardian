package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;

@Environment(EnvType.CLIENT)
public class ServerActivityList extends C_41700214 {
    public long f_65712973;
    public List<ServerActivity> f_62500737 = new ArrayList<>();

    public static ServerActivityList m_62104464(String string) {
        ServerActivityList serverActivityList = new ServerActivityList();
        JsonParser jsonParser = new JsonParser();

        try {
            JsonElement jsonElement = jsonParser.parse(string);
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            serverActivityList.f_65712973 = C_91987563.m_37025390("periodInMillis", jsonObject, -1L);
            JsonElement jsonElement2 = jsonObject.get("playerActivityDto");
            if (jsonElement2 != null && jsonElement2.isJsonArray()) {
                for (JsonElement jsonElement3 : jsonElement2.getAsJsonArray()) {
                    ServerActivity serverActivity = ServerActivity.m_77789669(jsonElement3.getAsJsonObject());
                    serverActivityList.f_62500737.add(serverActivity);
                }
            }
        } catch (Exception var10) {
        }

        return serverActivityList;
    }
}

