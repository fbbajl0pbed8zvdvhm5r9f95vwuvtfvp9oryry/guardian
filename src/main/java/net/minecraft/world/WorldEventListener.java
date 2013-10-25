package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public interface WorldEventListener {
    void method_3743(int i, int j, int k);

    void method_3751(int i, int j, int k);

    void onRenderRegionUpdate(int x1, int y1, int z1, int x2, int y2, int z2);

    void playSound(String name, double x, double y, double z, float volume, float pitch);

    void playSound(PlayerEntity except, String name, double x, double y, double z, float volume, float pitch);

    void spawnParticle(String particleName, double x, double y, double z, double velocityX, double velocityY, double velocityZ);

    void onEntitySpawned(Entity entity);

    void onEntityRemoved(Entity entity);

    void playRecord(String recordName, int x, int y, int z);

    void dispatchWorldEvent(int eventId, int x, int y, int z, int data);

    void dispatchEvent(PlayerEntity player, int type, int x, int y, int z, int data);

    void method_3744(int i, int j, int k, int l, int m);

    void method_6413();
}

