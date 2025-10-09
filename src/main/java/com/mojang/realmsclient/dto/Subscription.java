package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.LenientJsonParser;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public record Subscription(long startDate, int daysLeft, Subscription.SubscriptionType type) {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static Subscription parse(String string) {
        try {
            JsonObject jsonObject = LenientJsonParser.parse(string).getAsJsonObject();
            return new Subscription(
                JsonUtils.getLongOr("startDate", jsonObject, 0L),
                JsonUtils.getIntOr("daysLeft", jsonObject, 0),
                typeFrom(JsonUtils.getStringOr("subscriptionType", jsonObject, null))
            );
        } catch (Exception exception) {
            LOGGER.error("Could not parse Subscription", exception);
            return new Subscription(0L, 0, Subscription.SubscriptionType.NORMAL);
        }
    }

    private static Subscription.SubscriptionType typeFrom(@Nullable String string) {
        try {
            if (string != null) {
                return Subscription.SubscriptionType.valueOf(string);
            }
        } catch (Exception var2) {
        }

        return Subscription.SubscriptionType.NORMAL;
    }

    @Environment(EnvType.CLIENT)
    public enum SubscriptionType {
        NORMAL,
        RECURRING;
    }
}

