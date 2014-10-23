package net.minecraft.server.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundIdS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldEventListener;

public class ServerWorldManager implements WorldEventListener {
    private MinecraftServer server;
    private ServerWorld world;

    public ServerWorldManager(MinecraftServer var1, ServerWorld var2) {
        this.server = var1;
        this.world = var2;
    }

    @Override
    public void addParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
    }

    @Override
    public void onEntitySpawned(Entity var1) {
        this.world.getEntityTracker().startTracking(var1);
    }

    @Override
    public void onEntityRemoved(Entity var1) {
        this.world.getEntityTracker().method_2101(var1);
        this.world.getScoreboard().resetEntityScore(var1);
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
                this.world.dimension.getType(),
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
                this.world.dimension.getType(),
                new PlaySoundIdS2CPacket(var2, var3, var5, var7, var9, var10)
            );
    }

    @Override
    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    @Override
    public void onBlockUpdate(BlockPos var1) {
        this.world.getPlayerWorldManager().method_10748(var1);
    }

    @Override
    public void onLightUpdate(BlockPos var1) {
    }

    @Override
    public void playMusicDisc(String var1, BlockPos var2) {
    }

    @Override
    public void processWorldEvent(PlayerEntity var1, int var2, BlockPos var3, int var4) {
        this.server
            .getPlayerManager()
            .sendToAround(var1, var3.getX(), var3.getY(), var3.getZ(), 64.0, this.world.dimension.getType(), new WorldEventS2CPacket(var2, var3, var4, false));
    }

    @Override
    public void processGlobalEvent(int var1, BlockPos var2, int var3) {
        this.server.getPlayerManager().sendToAll(new WorldEventS2CPacket(var1, var2, var3, true));
    }

    @Override
    public void setBlockBreakInfo(int var1, BlockPos var2, int var3) {
        for (ServerPlayerEntity var5 : this.server.getPlayerManager().getPlayers()) {
            if (var5 != null && var5.world == this.world && var5.getEntityId() != var1) {
                double var6 = var2.getX() - var5.x;
                double var8 = var2.getY() - var5.y;
                double var10 = var2.getZ() - var5.z;
                if (var6 * var6 + var8 * var8 + var10 * var10 < 1024.0) {
                    var5.networkHandler.sendPacket(new BlockBreakingProgressS2CPacket(var1, var2, var3));
                }
            }
        }
    }
}

