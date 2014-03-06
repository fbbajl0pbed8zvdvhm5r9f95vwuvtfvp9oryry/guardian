package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import java.util.Date;

class GameProfileCache__Entry {
    private final GameProfile profile;
    private final Date expirationDate;

    private GameProfileCache__Entry(GameProfileCache var1, GameProfile var2, Date var3) {
        this.f_49945277 = var1;
        this.profile = var2;
        this.expirationDate = var3;
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public Date getExpirationDate() {
        return this.expirationDate;
    }
}

