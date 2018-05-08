package net.minecraft.world.gen.chunk;

public interface WorldGenTasksTracker {
    void addRunningWorldGenTasks(int i);

    boolean hasRunningWorldGenTasks();
}

