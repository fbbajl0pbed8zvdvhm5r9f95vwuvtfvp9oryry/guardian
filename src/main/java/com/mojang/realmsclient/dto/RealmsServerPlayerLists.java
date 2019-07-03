package com.mojang.realmsclient.dto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerPlayerLists extends C_41700214 {
    private static final Logger f_20121884 = LogManager.getLogger();
    public List<RealmsServerPlayerList> f_89244276;

    public static RealmsServerPlayerLists m_35306372(String string) {
        RealmsServerPlayerLists realmsServerPlayerLists = new RealmsServerPlayerLists();
        realmsServerPlayerLists.f_89244276 = new ArrayList<>();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            if (jsonObject.get("lists").isJsonArray()) {
                JsonArray jsonArray = jsonObject.get("lists").getAsJsonArray();
                Iterator<JsonElement> iterator = jsonArray.iterator();

                while (iterator.hasNext()) {
                    realmsServerPlayerLists.f_89244276.add(RealmsServerPlayerList.m_03401644(iterator.next().getAsJsonObject()));
                }
            }
        } catch (Exception exception) {
            f_20121884.error("Could not parse RealmsServerPlayerLists: " + exception.getMessage());
        }

        return realmsServerPlayerLists;
    }
}

