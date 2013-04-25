package net.minecraft.server.integrated;

import java.net.SocketAddress;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

@Environment(EnvType.CLIENT)
public class IntegratedPlayerManager extends PlayerManager {
    private NbtCompound playerData = null;

    public IntegratedPlayerManager(IntegratedServer var1) {
        super(var1);
        this.viewDistance = 10;
    }

    @Override
    protected void save(ServerPlayerEntity var1) {
        if (var1.getCommandSourceName().equals(this.getServer().getUsername())) {
            this.playerData = new NbtCompound();
            var1.writeNbtWithoutId(this.playerData);
        }

        super.save(var1);
    }

    @Override
    public String canLogin(SocketAddress var1, String var2) {
        return var2.equalsIgnoreCase(this.getServer().getUsername()) ? "That name is already taken." : super.canLogin(var1, var2);
    }

    public IntegratedServer getServer() {
        return (IntegratedServer)super.getServer();
    }

    @Override
    public NbtCompound getSingleplayerData() {
        return this.playerData;
    }
}

