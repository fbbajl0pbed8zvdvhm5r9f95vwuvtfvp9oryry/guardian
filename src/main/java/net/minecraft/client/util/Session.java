package net.minecraft.client.util;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Session {
    private final String username;
    private final String uuid;
    private final String accessToken;
    private final Session.AccountType accountType;

    public Session(String string, String string2, String string3, String string4) {
        this.username = string;
        this.uuid = string2;
        this.accessToken = string3;
        this.accountType = Session.AccountType.byName(string4);
    }

    public String getSessionId() {
        return "token:" + this.accessToken + ":" + this.uuid;
    }

    public String getUuid() {
        return this.uuid;
    }

    public String getUsername() {
        return this.username;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public GameProfile getProfile() {
        try {
            UUID uUID = UUIDTypeAdapter.fromString(this.getUuid());
            return new GameProfile(uUID, this.getUsername());
        } catch (IllegalArgumentException illegalArgumentException) {
            return new GameProfile(null, this.getUsername());
        }
    }

    public Session.AccountType getAccountType() {
        return this.accountType;
    }

    @Environment(EnvType.CLIENT)
    public enum AccountType {
        LEGACY("legacy"),
        MOJANG("mojang");

        private static final Map<String, Session.AccountType> BY_NAME = Maps.newHashMap();
        private final String name;

        AccountType(String string) {
            this.name = string;
        }

        public static Session.AccountType byName(String string) {
            return BY_NAME.get(string.toLowerCase());
        }

        static {
            for (Session.AccountType accountType : values()) {
                BY_NAME.put(accountType.name, accountType);
            }
        }
    }
}

