package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class PendingInvitesList extends C_41700214 {
    private static final Logger f_93852972 = LogManager.getLogger();
    public List<PendingInvite> f_82597699 = Lists.newArrayList();

    public static PendingInvitesList m_13147974(String string) {
        PendingInvitesList pendingInvitesList = new PendingInvitesList();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            if (jsonObject.get("invites").isJsonArray()) {
                Iterator<JsonElement> iterator = jsonObject.get("invites").getAsJsonArray().iterator();

                while (iterator.hasNext()) {
                    pendingInvitesList.f_82597699.add(PendingInvite.m_28089264(iterator.next().getAsJsonObject()));
                }
            }
        } catch (Exception exception) {
            f_93852972.error("Could not parse PendingInvitesList: " + exception.getMessage());
        }

        return pendingInvitesList;
    }
}

