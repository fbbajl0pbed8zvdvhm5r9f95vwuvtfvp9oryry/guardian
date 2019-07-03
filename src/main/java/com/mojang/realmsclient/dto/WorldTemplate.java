package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldTemplate extends C_41700214 {
    private static final Logger f_25179388 = LogManager.getLogger();
    public String f_09087826;
    public String f_66585714;
    public String f_74855998;
    public String f_64273812;
    public String f_60543683;
    public String f_92167984;
    public String f_91384260;
    public String f_36558518;
    public WorldTemplate.C_62243261 f_11409481;

    public static WorldTemplate m_28323121(JsonObject jsonObject) {
        WorldTemplate worldTemplate = new WorldTemplate();

        try {
            worldTemplate.f_09087826 = C_91987563.m_42525823("id", jsonObject, "");
            worldTemplate.f_66585714 = C_91987563.m_42525823("name", jsonObject, "");
            worldTemplate.f_74855998 = C_91987563.m_42525823("version", jsonObject, "");
            worldTemplate.f_64273812 = C_91987563.m_42525823("author", jsonObject, "");
            worldTemplate.f_60543683 = C_91987563.m_42525823("link", jsonObject, "");
            worldTemplate.f_92167984 = C_91987563.m_42525823("image", jsonObject, null);
            worldTemplate.f_91384260 = C_91987563.m_42525823("trailer", jsonObject, "");
            worldTemplate.f_36558518 = C_91987563.m_42525823("recommendedPlayers", jsonObject, "");
            worldTemplate.f_11409481 = WorldTemplate.C_62243261.valueOf(
                C_91987563.m_42525823("type", jsonObject, WorldTemplate.C_62243261.WORLD_TEMPLATE.name())
            );
        } catch (Exception exception) {
            f_25179388.error("Could not parse WorldTemplate: " + exception.getMessage());
        }

        return worldTemplate;
    }

    @Environment(EnvType.CLIENT)
    public enum C_62243261 {
        WORLD_TEMPLATE,
        MINIGAME,
        ADVENTUREMAP,
        EXPERIENCE,
        INSPIRATION;
    }
}

