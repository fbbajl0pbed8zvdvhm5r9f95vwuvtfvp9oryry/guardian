package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class PendingInvite extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    public String invitationId;
    public String worldName;
    public String worldOwnerName;
    public String worldOwnerUuid;
    public Date date;

    public static PendingInvite parse(JsonObject jsonObject) {
        PendingInvite pendingInvite = new PendingInvite();

        try {
            pendingInvite.invitationId = C_0849979.m_9812910("invitationId", jsonObject, "");
            pendingInvite.worldName = C_0849979.m_9812910("worldName", jsonObject, "");
            pendingInvite.worldOwnerName = C_0849979.m_9812910("worldOwnerName", jsonObject, "");
            pendingInvite.worldOwnerUuid = C_0849979.m_9812910("worldOwnerUuid", jsonObject, "");
            pendingInvite.date = C_0849979.m_4762863("date", jsonObject);
        } catch (Exception exception) {
            LOGGER.error("Could not parse PendingInvite: " + exception.getMessage());
        }

        return pendingInvite;
    }
}

