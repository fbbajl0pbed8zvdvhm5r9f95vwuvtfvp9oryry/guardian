package net.minecraft;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

@Environment(EnvType.CLIENT)
public class class_11784 implements class_11755 {
    private final MinecraftClient field_62212;
    private final class_11755 field_62213;

    public class_11784(MinecraftClient minecraftClient, class_11755 lvt2) {
        this.field_62212 = minecraftClient;
        this.field_62213 = lvt2;
    }

    @Override
    public Optional<GameProfile> method_73289(String string) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.field_62212.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            PlayerListEntry playerListEntry = clientPlayNetworkHandler.method_73471(string);
            if (playerListEntry != null) {
                return Optional.of(playerListEntry.getProfile());
            }
        }

        return this.field_62213.method_73289(string);
    }

    @Override
    public Optional<GameProfile> method_73290(UUID uUID) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.field_62212.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            PlayerListEntry playerListEntry = clientPlayNetworkHandler.getPlayerListEntry(uUID);
            if (playerListEntry != null) {
                return Optional.of(playerListEntry.getProfile());
            }
        }

        return this.field_62213.method_73290(uUID);
    }
}

