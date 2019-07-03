package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldDownload extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    public String downloadLink;
    public String resourcePackUrl;
    public String resourcePackHash;

    public static WorldDownload parse(String string) {
        JsonParser jsonParser = new JsonParser();
        JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
        WorldDownload worldDownload = new WorldDownload();

        try {
            worldDownload.downloadLink = C_0849979.m_9812910("downloadLink", jsonObject, "");
            worldDownload.resourcePackUrl = C_0849979.m_9812910("resourcePackUrl", jsonObject, "");
            worldDownload.resourcePackHash = C_0849979.m_9812910("resourcePackHash", jsonObject, "");
        } catch (Exception exception) {
            LOGGER.error("Could not parse WorldDownload: " + exception.getMessage());
        }

        return worldDownload;
    }
}

