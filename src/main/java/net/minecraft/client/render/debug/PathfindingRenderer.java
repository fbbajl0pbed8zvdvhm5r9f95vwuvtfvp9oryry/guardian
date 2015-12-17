package net.minecraft.client.render.debug;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.ai.pathing.Path;

@Environment(EnvType.CLIENT)
public class PathfindingRenderer {
    private final Minecraft minecraft;
    private Map<Integer, Path> paths = new HashMap<>();
    private Map<Integer, Float> maxDistances = new HashMap<>();
    private Map<Integer, Long> startTimes = new HashMap<>();
    private static float f_57679760 = 40.0F;

    public PathfindingRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addPath(int i, Path path, float f) {
        this.paths.put(i, path);
        this.startTimes.put(i, System.currentTimeMillis());
        this.maxDistances.put(i, f);
    }
}

