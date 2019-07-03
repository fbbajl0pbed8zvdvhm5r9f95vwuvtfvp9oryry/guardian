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
public class Subscription extends C_41700214 {
    private static final Logger f_77640702 = LogManager.getLogger();
    public long f_07647629;
    public int f_68152385;
    public Subscription.C_21410484 f_50896441 = Subscription.C_21410484.NORMAL;

    public static Subscription m_76306215(String string) {
        Subscription subscription = new Subscription();

        try {
            JsonParser jsonParser = new JsonParser();
            JsonObject jsonObject = jsonParser.parse(string).getAsJsonObject();
            subscription.f_07647629 = C_91987563.m_37025390("startDate", jsonObject, 0L);
            subscription.f_68152385 = C_91987563.m_95040923("daysLeft", jsonObject, 0);
            subscription.f_50896441 = m_63892381(C_91987563.m_42525823("subscriptionType", jsonObject, Subscription.C_21410484.NORMAL.name()));
        } catch (Exception exception) {
            f_77640702.error("Could not parse Subscription: " + exception.getMessage());
        }

        return subscription;
    }

    private static Subscription.C_21410484 m_63892381(String string) {
        try {
            return Subscription.C_21410484.valueOf(string);
        } catch (Exception exception) {
            return Subscription.C_21410484.NORMAL;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_21410484 {
        NORMAL,
        RECURRING;
    }
}

