package net.minecraft.server.world;

import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.WorldEventListener;

public class ServerWorldEventListener implements WorldEventListener {
    private MinecraftServer server;
    private ServerWorld world;

    public ServerWorldEventListener(MinecraftServer var1, ServerWorld var2) {
        this.server = var1;
        this.world = var2;
    }

    @Override
    public void addParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
    }

    @Override
    public void notifyEntityAdded(Entity var1) {
        this.world.getEntityMap().onEntityAdded(var1);
    }

    @Override
    public void notifyEntityRemoved(Entity var1) {
        this.world.getEntityMap().onEntityRemoved(var1);
    }

    @Override
    public void playSound(String var1, double var2, double var4, double var6, float var8, float var9, SoundCategory var10) {
        this.server
            .getPlayerManager()
            .sendPacket(
                var2,
                var4,
                var6,
                var8 > 1.0F ? 16.0F * var8 : 16.0,
                this.world.dimension.id,
                new SoundEventS2CPacket(var1, var2, var4, var6, var8, var9, var10)
            );
    }

    @Override
    public void playSound(PlayerEntity var1, String var2, double var3, double var5, double var7, float var9, float var10, SoundCategory var11) {
        this.server
            .getPlayerManager()
            .sendPacket(
                var1,
                var3,
                var5,
                var7,
                var9 > 1.0F ? 16.0F * var9 : 16.0,
                this.world.dimension.id,
                new SoundEventS2CPacket(var2, var3, var5, var7, var9, var10, var11)
            );
    }

    @Override
    public void notifyRegionChanged(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void notifyBlockChanged(int var1, int var2, int var3) {
        this.world.getChunkMap().onBlockChanged(var1, var2, var3);
    }

    @Override
    public void notifyLightChanged(int var1, int var2, int var3) {
    }

    @Override
    public void playRecordMusic(String var1, int var2, int var3, int var4) {
    }

    @Override
    public void doEvent(PlayerEntity var1, int var2, int var3, int var4, int var5, int var6) {
        this.server
            .getPlayerManager()
            .sendPacket(var1, var3, var4, var5, 64.0, this.world.dimension.id, new WorldEventS2CPacket(var2, var3, var4, var5, var6, false));
    }

    @Override
    public void doGlobalEvent(int var1, int var2, int var3, int var4, int var5) {
        this.server.getPlayerManager().sendPacket(new WorldEventS2CPacket(var1, var2, var3, var4, var5, true));
    }

    @Override
    public void updateBlockMiningProgress(int var1, int var2, int var3, int var4, int var5) {
        for (ServerPlayerEntity var7 : this.server.getPlayerManager().players) {
            if (var7 != null && var7.world == this.world && var7.getNetworkId() != var1) {
                double var8 = var2 - var7.x;
                double var10 = var3 - var7.y;
                double var12 = var4 - var7.z;
                if (var8 * var8 + var10 * var10 + var12 * var12 < 1024.0) {
                    var7.networkHandler.sendPacket(new BlockMiningProgressS2CPacket(var1, var2, var3, var4, var5));
                }
            }
        }
    }

    @Override
    public void notifyEntityChanged() {
    }
}

