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
public class RealmsNews extends C_41700214 {
    private static final Logger f_08002190 = LogManager.getLogger();
    public String f_00898895;

    public static RealmsNews m_73419300(String string) {
        RealmsNews realmsNews = new RealmsNews();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            realmsNews.f_00898895 = C_91987563.m_42525823("newsLink", jsonObject, null);
        } catch (Exception exception) {
            f_08002190.error("Could not parse RealmsNews: " + exception.getMessage());
        }

        return realmsNews;
    }
}

