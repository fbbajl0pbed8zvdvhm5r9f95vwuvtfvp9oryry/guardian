package net.minecraft.client.gui.components.debug;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.LevelChunk;

@Environment(EnvType.CLIENT)
public class DebugEntryLight implements DebugScreenEntry {
    public static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("light");

    @Override
    public void display(DebugScreenDisplayer debugScreenDisplayer, @Nullable Level level, @Nullable LevelChunk levelChunk, @Nullable LevelChunk levelChunk2) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity != null && minecraft.level != null) {
            BlockPos blockPos = entity.blockPosition();
            int i = minecraft.level.getChunkSource().getLightEngine().getRawBrightness(blockPos, 0);
            int j = minecraft.level.getBrightness(LightLayer.SKY, blockPos);
            int k = minecraft.level.getBrightness(LightLayer.BLOCK, blockPos);
            String string = "Client Light: " + i + " (" + j + " sky, " + k + " block)";
            debugScreenDisplayer.addToGroup(GROUP, string);
        }
    }
}

