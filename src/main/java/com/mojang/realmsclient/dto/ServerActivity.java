package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;

@Environment(EnvType.CLIENT)
public class ServerActivity extends C_41700214 {
    public String f_88094046;
    public long f_60240658;
    public long f_33652104;

    public static ServerActivity m_77789669(JsonObject jsonObject) {
        ServerActivity serverActivity = new ServerActivity();

        try {
            serverActivity.f_88094046 = C_91987563.m_42525823("profileUuid", jsonObject, null);
            serverActivity.f_60240658 = C_91987563.m_37025390("joinTime", jsonObject, Long.MIN_VALUE);
            serverActivity.f_33652104 = C_91987563.m_37025390("leaveTime", jsonObject, Long.MIN_VALUE);
        } catch (Exception var3) {
        }

        return serverActivity;
    }
}

