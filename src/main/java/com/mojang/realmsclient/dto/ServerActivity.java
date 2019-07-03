package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;

@Environment(EnvType.CLIENT)
public class ServerActivity extends C_0192857 {
    public String profileUuid;
    public long joinTime;
    public long leaveTime;

    public static ServerActivity parse(JsonObject jsonObject) {
        ServerActivity serverActivity = new ServerActivity();

        try {
            serverActivity.profileUuid = C_0849979.m_9812910("profileUuid", jsonObject, null);
            serverActivity.joinTime = C_0849979.m_5983320("joinTime", jsonObject, Long.MIN_VALUE);
            serverActivity.leaveTime = C_0849979.m_5983320("leaveTime", jsonObject, Long.MIN_VALUE);
        } catch (Exception var3) {
        }

        return serverActivity;
    }
}

