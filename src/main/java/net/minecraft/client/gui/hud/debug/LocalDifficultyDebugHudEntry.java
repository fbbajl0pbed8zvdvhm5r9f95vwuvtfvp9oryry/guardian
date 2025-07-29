package net.minecraft.client.gui.hud.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class LocalDifficultyDebugHudEntry implements DebugHudEntry {
    @Override
    public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.getCameraEntity();
        if (entity != null && minecraftClient.world != null && chunk != null && world != null) {
            BlockPos blockPos = entity.getBlockPos();
            if (minecraftClient.world.isInHeightLimit(blockPos.getY())) {
                float f = world.getMoonSize();
                long l = chunk.getInhabitedTime();
                LocalDifficulty localDifficulty = new LocalDifficulty(world.getDifficulty(), world.getTimeOfDay(), l, f);
                lines.addLine(
                    String.format(
                        Locale.ROOT,
                        "Local Difficulty: %.2f // %.2f (Day %d)",
                        localDifficulty.getLocalDifficulty(),
                        localDifficulty.getClampedLocalDifficulty(),
                        minecraftClient.world.getTimeOfDay() / 24000L
                    )
                );
            }
        }
    }
}

