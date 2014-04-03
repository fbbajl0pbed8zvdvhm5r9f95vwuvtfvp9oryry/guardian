package net.minecraft;

import com.mojang.authlib.GameProfile;
import java.util.Date;
import net.minecraft.util.UserCache;

class class_2119 {
    private final GameProfile field_8981;
    private final Date field_8982;

    private class_2119(UserCache var1, GameProfile var2, Date var3) {
        this.field_8980 = var1;
        this.field_8981 = var2;
        this.field_8982 = var3;
    }

    public GameProfile method_8192() {
        return this.field_8981;
    }

    public Date method_8194() {
        return this.field_8982;
    }
}

