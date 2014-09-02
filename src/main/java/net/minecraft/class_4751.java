package net.minecraft;

import com.google.common.collect.ComparisonChain;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;

@Environment(EnvType.CLIENT)
final class class_4751 implements Comparator {
    public int compare(PlayerListEntry var1, PlayerListEntry var2) {
        return ComparisonChain.start().compare(var1.getProfile().getId(), var2.getProfile().getId()).result();
    }
}

