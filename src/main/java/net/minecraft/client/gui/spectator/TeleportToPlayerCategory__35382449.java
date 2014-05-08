package net.minecraft.client.gui.spectator;

import com.google.common.base.Function;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;

@Environment(EnvType.CLIENT)
class TeleportToPlayerCategory__35382449 implements Function {
    TeleportToPlayerCategory__35382449(TeleportToPlayerCategory var1) {
        this.f_89700566 = var1;
    }

    public GameProfile apply(PlayerInfo var1) {
        return var1.getProfile();
    }
}

