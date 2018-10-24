package net.minecraft.server.world;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.unmapped.C_58202347;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldEventListener;

public class ServerWorldEventListener implements WorldEventListener {
    private final MinecraftServer server;
    private final ServerWorld world;

    public ServerWorldEventListener(MinecraftServer minecraftServer, ServerWorld serverWorld) {
        this.server = minecraftServer;
        this.world = serverWorld;
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
    }

    @Override
    public void notifyEntityAdded(Entity entity) {
        this.world.getEntityMap().onEntityAdded(entity);
        if (entity instanceof ServerPlayerEntity) {
            this.world.dimension.onPlayerAdded((ServerPlayerEntity)entity);
        }
    }

    @Override
    public void notifyEntityRemoved(Entity entity) {
        this.world.getEntityMap().onEntityRemoved(entity);
        this.world.getScoreboard().onEntityRemoved(entity);
        if (entity instanceof ServerPlayerEntity) {
            this.world.dimension.onPlayerRemoved((ServerPlayerEntity)entity);
        }
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h
    ) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity,
                d,
                e,
                f,
                g > 1.0F ? 16.0F * g : 16.0,
                this.world.dimension.getType(),
                new SoundEventS2CPacket(soundEvent, soundCategory, d, e, f, g, h)
            );
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity,
                entity.x,
                entity.y,
                entity.z,
                f > 1.0F ? 16.0F * f : 16.0,
                this.world.dimension.getType(),
                new C_58202347(soundEvent, soundCategory, entity, f, g)
            );
    }

    @Override
    public void notifyRegionChanged(int i, int j, int k, int l, int m, int n) {
    }

    @Override
    public void notifyBlockChanged(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.world.getChunkSource().m_17007416(blockPos);
    }

    @Override
    public void playGlobalSound(SoundEvent soundEvent, BlockPos blockPos) {
    }

    @Override
    public void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        this.server
            .getPlayerManager()
            .sendPacket(
                playerEntity,
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ(),
                64.0,
                this.world.dimension.getType(),
                new WorldEventS2CPacket(i, blockPos, j, false)
            );
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        this.server.getPlayerManager().sendPacket(new WorldEventS2CPacket(i, blockPos, j, true));
    }

    @Override
    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
        for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getAll()) {
            if (serverPlayerEntity != null && serverPlayerEntity.world == this.world && serverPlayerEntity.getNetworkId() != i) {
                double d = blockPos.getX() - serverPlayerEntity.x;
                double e = blockPos.getY() - serverPlayerEntity.y;
                double f = blockPos.getZ() - serverPlayerEntity.z;
                if (d * d + e * e + f * f < 1024.0) {
                    serverPlayerEntity.networkHandler.sendPacket(new BlockMiningProgressS2CPacket(i, blockPos, j));
                }
            }
        }
    }
}

