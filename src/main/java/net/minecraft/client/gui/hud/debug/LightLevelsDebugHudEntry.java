package net.minecraft.client.gui.hud.debug;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class LightLevelsDebugHudEntry implements DebugHudEntry {
    public static final Identifier SECTION_ID = Identifier.ofVanilla("light");

    @Override
    public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.getCameraEntity();
        if (entity != null && minecraftClient.world != null) {
            BlockPos blockPos = entity.getBlockPos();
            int i = minecraftClient.world.getChunkManager().getLightingProvider().getLight(blockPos, 0);
            int j = minecraftClient.world.getLightLevel(LightType.SKY, blockPos);
            int k = minecraftClient.world.getLightLevel(LightType.BLOCK, blockPos);
            String string = "Client Light: " + i + " (" + j + " sky, " + k + " block)";
            lines.addLineToSection(SECTION_ID, string);
        }
    }
}

