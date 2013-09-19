package net.minecraft.world;

import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

public interface WorldEventListener {
    void notifyBlockChanged(int i, int j, int k);

    void notifyLightChanged(int i, int j, int k);

    void notifyRegionChanged(int i, int j, int k, int l, int m, int n);

    void playSound(String string, double d, double e, double f, float g, float h, SoundCategory soundCategory);

    void playSound(PlayerEntity playerEntity, String string, double d, double e, double f, float g, float h, SoundCategory soundCategory);

    void addParticle(String string, double d, double e, double f, double g, double h, double i);

    void notifyEntityAdded(Entity entity);

    void notifyEntityRemoved(Entity entity);

    void playRecordMusic(String string, int i, int j, int k);

    void doGlobalEvent(int i, int j, int k, int l, int m);

    void doEvent(PlayerEntity playerEntity, int i, int j, int k, int l, int m);

    void updateBlockMiningProgress(int i, int j, int k, int l, int m);

    void notifyEntityChanged();
}

