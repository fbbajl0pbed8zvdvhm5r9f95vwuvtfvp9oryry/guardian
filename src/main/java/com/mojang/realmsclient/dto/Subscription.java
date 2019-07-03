package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Subscription extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    public long startDate;
    public int daysLeft;
    public Subscription.a type = Subscription.a.f_6421159;

    public static Subscription parse(String string) {
        Subscription subscription = new Subscription();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            subscription.startDate = C_0849979.m_5983320("startDate", jsonObject, 0L);
            subscription.daysLeft = C_0849979.m_8741628("daysLeft", jsonObject, 0);
            subscription.type = typeFrom(C_0849979.m_9812910("subscriptionType", jsonObject, Subscription.a.f_6421159.name()));
        } catch (Exception exception) {
            LOGGER.error("Could not parse Subscription: " + exception.getMessage());
        }

        return subscription;
    }

    private static Subscription.a typeFrom(String string) {
        try {
            return Subscription.a.valueOf(string);
        } catch (Exception exception) {
            return Subscription.a.f_6421159;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum a {
        f_6421159,
        f_5806969;
    }
}

