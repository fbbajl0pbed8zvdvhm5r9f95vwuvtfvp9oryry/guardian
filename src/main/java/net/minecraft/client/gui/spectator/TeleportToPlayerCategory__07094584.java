package net.minecraft.client.gui.spectator;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;

@Environment(EnvType.CLIENT)
final class TeleportToPlayerCategory__07094584 implements Comparator {
    public int compare(PlayerInfo var1, PlayerInfo var2) {
        return ComparisonChain.start().compare(var1.getProfile().getId(), var2.getProfile().getId()).result();
    }
}

