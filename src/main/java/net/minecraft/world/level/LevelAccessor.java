package net.minecraft.world.level;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.LevelData;

public interface LevelAccessor extends CommonLevelAccessor, LevelTimeAccess {
    @Override
    default long dayTime() {
        return this.getLevelData().getDayTime();
    }

    TickList<Block> getBlockTicks();

    TickList<Fluid> getLiquidTicks();

    /**
     * Returns the world's WorldInfo object
     */
    LevelData getLevelData();

    DifficultyInstance getCurrentDifficultyAt(BlockPos pos);

    @Nullable
    MinecraftServer getServer();

    default Difficulty getDifficulty() {
        return this.getLevelData().getDifficulty();
    }

    /**
     * Gets the world's chunk provider
     */
    ChunkSource getChunkSource();

    @Override
    default boolean hasChunk(int chunkX, int chunkZ) {
        return this.getChunkSource().hasChunk(chunkX, chunkZ);
    }

    Random getRandom();

    default void blockUpdated(BlockPos pos, Block block) {
    }

    /**
     * Plays a sound. On the server, the sound is broadcast to all nearby <em>except</em> the given player. On the client, the sound only plays if the given player is the client player. Thus, this method is intended to be called from code running on both sides. The client plays it locally and the server plays it for everyone else.
     */
    void playSound(@Nullable Player player, BlockPos pos, SoundEvent sound, SoundSource category, float volume, float pitch);

    void addParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed);

    void levelEvent(@Nullable Player player, int type, BlockPos pos, int data);

    default int getLogicalHeight() {
        return this.dimensionType().logicalHeight();
    }

    default void levelEvent(int type, BlockPos pos, int data) {
        this.levelEvent(null, type, pos, data);
    }

    void gameEvent(@Nullable Entity entity, GameEvent gameEvent, BlockPos blockPos);

    default void gameEvent(GameEvent gameEvent, BlockPos pos) {
        this.gameEvent(null, gameEvent, pos);
    }

    default void gameEvent(GameEvent gameEvent, Entity entity) {
        this.gameEvent(null, gameEvent, entity.blockPosition());
    }

    default void gameEvent(@Nullable Entity entity, GameEvent gameEvent, Entity entity2) {
        this.gameEvent(entity, gameEvent, entity2.blockPosition());
    }
}

