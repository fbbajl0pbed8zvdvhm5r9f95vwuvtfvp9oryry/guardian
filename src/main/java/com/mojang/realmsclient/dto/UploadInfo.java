package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.Expose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class UploadInfo extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    @Expose
    private boolean worldClosed;
    @Expose
    private String token = "";
    @Expose
    private String uploadEndpoint = "";
    private int port;

    public static UploadInfo parse(String string) {
        UploadInfo uploadInfo = new UploadInfo();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            uploadInfo.worldClosed = C_0849979.m_3954447("worldClosed", jsonObject, false);
            uploadInfo.token = C_0849979.m_9812910("token", jsonObject, null);
            uploadInfo.uploadEndpoint = C_0849979.m_9812910("uploadEndpoint", jsonObject, null);
            uploadInfo.port = C_0849979.m_8741628("port", jsonObject, 8080);
        } catch (Exception exception) {
            LOGGER.error("Could not parse UploadInfo: " + exception.getMessage());
        }

        return uploadInfo;
    }

    public String getToken() {
        return this.token;
    }

    public String getUploadEndpoint() {
        return this.uploadEndpoint;
    }

    public boolean isWorldClosed() {
        return this.worldClosed;
    }

    public void setToken(String string) {
        this.token = string;
    }

    public int getPort() {
        return this.port;
    }
}

