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
public class RealmsServerAddress extends C_41700214 {
    private static final Logger f_71098231 = LogManager.getLogger();
    public String f_75632438;
    public String f_78514123;
    public String f_78890612;

    public static RealmsServerAddress m_23986345(String string) {
        JsonParser jsonParser = new JsonParser();
        RealmsServerAddress realmsServerAddress = new RealmsServerAddress();

        try {
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            realmsServerAddress.f_75632438 = C_91987563.m_42525823("address", jsonObject, null);
            realmsServerAddress.f_78514123 = C_91987563.m_42525823("resourcePackUrl", jsonObject, null);
            realmsServerAddress.f_78890612 = C_91987563.m_42525823("resourcePackHash", jsonObject, null);
        } catch (Exception exception) {
            f_71098231.error("Could not parse RealmsServerAddress: " + exception.getMessage());
        }

        return realmsServerAddress;
    }
}

