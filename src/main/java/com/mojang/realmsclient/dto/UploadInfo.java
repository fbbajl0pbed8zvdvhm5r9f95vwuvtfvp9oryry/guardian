package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.Expose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class UploadInfo extends C_41700214 {
    private static final Logger f_14753960 = LogManager.getLogger();
    @Expose
    private boolean f_38824379;
    @Expose
    private String f_86276855 = "";
    @Expose
    private String f_32699015 = "";
    private int f_11809934;

    public static UploadInfo m_41545102(String string) {
        UploadInfo uploadInfo = new UploadInfo();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            uploadInfo.f_38824379 = C_91987563.m_26843440("worldClosed", jsonObject, false);
            uploadInfo.f_86276855 = C_91987563.m_42525823("token", jsonObject, null);
            uploadInfo.f_32699015 = C_91987563.m_42525823("uploadEndpoint", jsonObject, null);
            uploadInfo.f_11809934 = C_91987563.m_95040923("port", jsonObject, 8080);
        } catch (Exception exception) {
            f_14753960.error("Could not parse UploadInfo: " + exception.getMessage());
        }

        return uploadInfo;
    }

    public String m_37929641() {
        return this.f_86276855;
    }

    public String m_49345177() {
        return this.f_32699015;
    }

    public boolean m_08803544() {
        return this.f_38824379;
    }

    public void m_49543767(String string) {
        this.f_86276855 = string;
    }

    public int m_17884705() {
        return this.f_11809934;
    }
}

