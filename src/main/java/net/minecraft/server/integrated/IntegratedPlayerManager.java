package net.minecraft.server.integrated;

import com.mojang.authlib.GameProfile;
import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

@Environment(EnvType.CLIENT)
public class IntegratedPlayerManager extends PlayerManager {
    private NbtCompound playerData;

    public IntegratedPlayerManager(IntegratedServer integratedServer) {
        super(integratedServer);
        this.updateViewDistance(10);
    }

    @Override
    protected void save(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.getName().equals(this.getServer().getUsername())) {
            this.playerData = new NbtCompound();
            serverPlayerEntity.writeNbtWithoutId(this.playerData);
        }

        super.save(serverPlayerEntity);
    }

    @Override
    public String canLogin(SocketAddress socketAddress, GameProfile gameProfile) {
        return gameProfile.getName().equalsIgnoreCase(this.getServer().getUsername()) && this.get(gameProfile.getName()) != null
            ? "That name is already taken."
            : super.canLogin(socketAddress, gameProfile);
    }

    public IntegratedServer getServer() {
        return (IntegratedServer)super.getServer();
    }

    @Override
    public NbtCompound getSingleplayerData() {
        return this.playerData;
    }
}

