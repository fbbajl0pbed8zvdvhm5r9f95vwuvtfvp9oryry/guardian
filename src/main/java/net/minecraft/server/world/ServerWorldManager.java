package net.minecraft.server.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundIdS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldEventListener;

public class ServerWorldManager implements WorldEventListener {
    private MinecraftServer server;
    private ServerWorld world;

    public ServerWorldManager(MinecraftServer var1, ServerWorld var2) {
        this.server = var1;
        this.world = var2;
    }

    @Override
    public void spawnParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
    }

    @Override
    public void onEntitySpawned(Entity var1) {
        this.world.getEntityTracker().startTracking(var1);
    }

    @Override
    public void onEntityRemoved(Entity var1) {
        this.world.getEntityTracker().method_2101(var1);
    }

    @Override
    public void playSound(String var1, double var2, double var4, double var6, float var8, float var9) {
        this.server
            .getPlayerManager()
            .sendToAround(
                var2,
                var4,
                var6,
                var8 > 1.0F ? 16.0F * var8 : 16.0,
                this.world.dimension.dimensionType,
                new PlaySoundIdS2CPacket(var1, var2, var4, var6, var8, var9)
            );
    }

    @Override
    public void playSound(PlayerEntity var1, String var2, double var3, double var5, double var7, float var9, float var10) {
        this.server
            .getPlayerManager()
            .sendToAround(
                var1,
                var3,
                var5,
                var7,
                var9 > 1.0F ? 16.0F * var9 : 16.0,
                this.world.dimension.dimensionType,
                new PlaySoundIdS2CPacket(var2, var3, var5, var7, var9, var10)
            );
    }

    @Override
    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void method_3743(int var1, int var2, int var3) {
        this.world.getPlayerWorldManager().method_2105(var1, var2, var3);
    }

    @Override
    public void method_3751(int var1, int var2, int var3) {
    }

    @Override
    public void playRecord(String var1, int var2, int var3, int var4) {
    }

    @Override
    public void dispatchEvent(PlayerEntity var1, int var2, int var3, int var4, int var5, int var6) {
        this.server
            .getPlayerManager()
            .sendToAround(var1, var3, var4, var5, 64.0, this.world.dimension.dimensionType, new WorldEventS2CPacket(var2, var3, var4, var5, var6, false));
    }

    @Override
    public void dispatchWorldEvent(int var1, int var2, int var3, int var4, int var5) {
        this.server.getPlayerManager().sendToAll(new WorldEventS2CPacket(var1, var2, var3, var4, var5, true));
    }

    @Override
    public void method_3744(int var1, int var2, int var3, int var4, int var5) {
        for (ServerPlayerEntity var7 : this.server.getPlayerManager().players) {
            if (var7 != null && var7.world == this.world && var7.getEntityId() != var1) {
                double var8 = var2 - var7.x;
                double var10 = var3 - var7.y;
                double var12 = var4 - var7.z;
                if (var8 * var8 + var10 * var10 + var12 * var12 < 1024.0) {
                    var7.networkHandler.sendPacket(new BlockBreakingProgressS2CPacket(var1, var2, var3, var4, var5));
                }
            }
        }
    }

    @Override
    public void method_6413() {
    }
}

