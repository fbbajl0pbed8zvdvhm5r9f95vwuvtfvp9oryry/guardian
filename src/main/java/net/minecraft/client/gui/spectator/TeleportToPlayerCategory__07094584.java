package net.minecraft.client.gui.spectator;

import com.google.common.collect.ComparisonChain;
import com.mojang.authlib.GameProfile;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class TeleportToPlayerCategory__07094584 implements Comparator {
    public int compare(GameProfile var1, GameProfile var2) {
        return ComparisonChain.start().compare(var1.getId(), var2.getId()).result();
    }
}

