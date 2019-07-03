package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldTemplate extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    public String f_8570345;
    public String name;
    public String version;
    public String author;
    public String link;
    public String image;
    public String trailer;
    public String recommendedPlayers;
    public WorldTemplate.a type;

    public static WorldTemplate parse(JsonObject jsonObject) {
        WorldTemplate worldTemplate = new WorldTemplate();

        try {
            worldTemplate.f_8570345 = C_0849979.m_9812910("id", jsonObject, "");
            worldTemplate.name = C_0849979.m_9812910("name", jsonObject, "");
            worldTemplate.version = C_0849979.m_9812910("version", jsonObject, "");
            worldTemplate.author = C_0849979.m_9812910("author", jsonObject, "");
            worldTemplate.link = C_0849979.m_9812910("link", jsonObject, "");
            worldTemplate.image = C_0849979.m_9812910("image", jsonObject, null);
            worldTemplate.trailer = C_0849979.m_9812910("trailer", jsonObject, "");
            worldTemplate.recommendedPlayers = C_0849979.m_9812910("recommendedPlayers", jsonObject, "");
            worldTemplate.type = WorldTemplate.a.valueOf(C_0849979.m_9812910("type", jsonObject, WorldTemplate.a.f_3050222.name()));
        } catch (Exception exception) {
            LOGGER.error("Could not parse WorldTemplate: " + exception.getMessage());
        }

        return worldTemplate;
    }

    @Environment(EnvType.CLIENT)
    public enum a {
        f_3050222,
        f_2355898,
        f_7720362,
        f_2329066,
        f_5687560;
    }
}

