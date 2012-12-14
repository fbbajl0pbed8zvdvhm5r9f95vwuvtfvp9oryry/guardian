package net.minecraft.server.integrated;

import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.PlayerManager;

@Environment(EnvType.CLIENT)
public class IntegratedPlayerManager extends PlayerManager {
    private NbtCompound userData = null;

    public IntegratedPlayerManager(IntegratedServer var1) {
        super(var1);
        this.viewDistance = 10;
    }

    @Override
    protected void savePlayerData(ServerPlayerEntity var1) {
        if (var1.getUsername().equals(this.getServer().getUserName())) {
            this.userData = new NbtCompound();
            var1.writePlayerData(this.userData);
        }

        super.savePlayerData(var1);
    }

    @Override
    public String checkCanJoin(SocketAddress var1, String var2) {
        return var2.equalsIgnoreCase(this.getServer().getUserName()) ? "That name is already taken." : super.checkCanJoin(var1, var2);
    }

    public IntegratedServer getServer() {
        return (IntegratedServer)super.getServer();
    }

    @Override
    public NbtCompound getUserData() {
        return this.userData;
    }
}

