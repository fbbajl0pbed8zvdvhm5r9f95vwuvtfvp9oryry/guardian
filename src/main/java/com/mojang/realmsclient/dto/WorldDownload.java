package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldDownload extends C_41700214 {
    private static final Logger f_82563153 = LogManager.getLogger();
    public String f_75941806;
    public String f_42431509;
    public String f_22050051;

    public static WorldDownload m_17459955(String string) {
        JsonParser jsonParser = new JsonParser();
        JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
        WorldDownload worldDownload = new WorldDownload();

        try {
            worldDownload.f_75941806 = C_91987563.m_42525823("downloadLink", jsonObject, "");
            worldDownload.f_42431509 = C_91987563.m_42525823("resourcePackUrl", jsonObject, "");
            worldDownload.f_22050051 = C_91987563.m_42525823("resourcePackHash", jsonObject, "");
        } catch (Exception exception) {
            f_82563153.error("Could not parse WorldDownload: " + exception.getMessage());
        }

        return worldDownload;
    }
}

