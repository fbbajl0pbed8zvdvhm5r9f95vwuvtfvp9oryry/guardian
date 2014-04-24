package net.minecraft.world.border;

public interface WorldBorderListener {
    void onSizeChanged(WorldBorder worldBorder, double d);

    void onSizeChanged(WorldBorder worldBorder, double d, double e, int i);

    void onCenterChanged(WorldBorder worldBorder, double d, double e);
}

