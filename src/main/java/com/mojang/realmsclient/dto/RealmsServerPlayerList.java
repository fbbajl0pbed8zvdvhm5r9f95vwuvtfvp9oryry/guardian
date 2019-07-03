package com.mojang.realmsclient.dto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerPlayerList extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final JsonParser jsonParser = new JsonParser();
    public long serverId;
    public List<String> players;

    public static RealmsServerPlayerList parse(JsonObject jsonObject) {
        RealmsServerPlayerList realmsServerPlayerList = new RealmsServerPlayerList();

        try {
            realmsServerPlayerList.serverId = C_0849979.m_5983320("serverId", jsonObject, -1L);
            String string = C_0849979.m_9812910("playerList", jsonObject, null);
            if (string != null) {
                JsonElement jsonElement = jsonParser.parse(string);
                if (jsonElement.isJsonArray()) {
                    realmsServerPlayerList.players = parsePlayers(jsonElement.getAsJsonArray());
                } else {
                    realmsServerPlayerList.players = new ArrayList<>();
                }
            } else {
                realmsServerPlayerList.players = new ArrayList<>();
            }
        } catch (Exception exception) {
            LOGGER.error("Could not parse RealmsServerPlayerList: " + exception.getMessage());
        }

        return realmsServerPlayerList;
    }

    private static List<String> parsePlayers(JsonArray jsonArray) {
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

