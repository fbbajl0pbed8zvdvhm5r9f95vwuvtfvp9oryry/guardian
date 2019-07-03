package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class PendingInvite extends C_41700214 {
    private static final Logger f_62148265 = LogManager.getLogger();
    public String f_51094444;
    public String f_71072937;
    public String f_28731862;
    public String f_01126133;
    public Date f_10808106;

    public static PendingInvite m_28089264(JsonObject jsonObject) {
        PendingInvite pendingInvite = new PendingInvite();

        try {
            pendingInvite.f_51094444 = C_91987563.m_42525823("invitationId", jsonObject, "");
            pendingInvite.f_71072937 = C_91987563.m_42525823("worldName", jsonObject, "");
            pendingInvite.f_28731862 = C_91987563.m_42525823("worldOwnerName", jsonObject, "");
            pendingInvite.f_01126133 = C_91987563.m_42525823("worldOwnerUuid", jsonObject, "");
            pendingInvite.f_10808106 = C_91987563.m_37286894("date", jsonObject);
        } catch (Exception exception) {
            f_62148265.error("Could not parse PendingInvite: " + exception.getMessage());
        }

        return pendingInvite;
    }
}

