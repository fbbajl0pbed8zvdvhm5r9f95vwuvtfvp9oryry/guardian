package com.mojang.realmsclient.dto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerPlayerList extends C_41700214 {
    private static final Logger f_09526939 = LogManager.getLogger();
    private static final JsonParser f_78660135 = new JsonParser();
    public long f_40087985;
    public List<String> f_25911407;

    public static RealmsServerPlayerList m_03401644(JsonObject jsonObject) {
        RealmsServerPlayerList realmsServerPlayerList = new RealmsServerPlayerList();

        try {
            realmsServerPlayerList.f_40087985 = C_91987563.m_37025390("serverId", jsonObject, -1L);
            String string = C_91987563.m_42525823("playerList", jsonObject, null);
            if (string != null) {
                JsonElement jsonElement = f_78660135.parse(string);
                if (jsonElement.isJsonArray()) {
                    realmsServerPlayerList.f_25911407 = m_41018153(jsonElement.getAsJsonArray());
                } else {
                    realmsServerPlayerList.f_25911407 = new ArrayList<>();
                }
            } else {
                realmsServerPlayerList.f_25911407 = new ArrayList<>();
            }
        } catch (Exception exception) {
            f_09526939.error("Could not parse RealmsServerPlayerList: " + exception.getMessage());
        }

        return realmsServerPlayerList;
    }

    private static List<String> m_41018153(JsonArray jsonArray) {
        ArrayList<String> arrayList = new ArrayList<>();

        for (JsonElement jsonElement : jsonArray) {
            try {
                arrayList.add(jsonElement.getAsString());
            } catch (Exception var5) {
            }
        }

        return arrayList;
    }
}

