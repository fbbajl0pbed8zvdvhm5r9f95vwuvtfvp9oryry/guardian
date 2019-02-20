package net.minecraft.server.integrated;

import com.mojang.authlib.GameProfile;
import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class IntegratedPlayerManager extends PlayerManager {
    private NbtCompound playerData;

    public IntegratedPlayerManager(IntegratedServer integratedServer) {
        super(integratedServer, 8);
        this.updateViewDistance(10, 8);
    }

    @Override
    protected void save(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.getName().getString().equals(this.getServer().getUsername())) {
            this.playerData = serverPlayerEntity.writeNbtWithoutId(new NbtCompound());
        }

        super.save(serverPlayerEntity);
    }

    @Override
    public Text canLogin(SocketAddress socketAddress, GameProfile gameProfile) {
        return gameProfile.getName().equalsIgnoreCase(this.getServer().getUsername()) && this.get(gameProfile.getName()) != null
            ? new TranslatableText("multiplayer.disconnect.name_taken")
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

