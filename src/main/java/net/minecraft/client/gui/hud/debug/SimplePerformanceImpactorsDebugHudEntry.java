package net.minecraft.client.gui.hud.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class SimplePerformanceImpactorsDebugHudEntry implements DebugHudEntry {
    @Override
    public void render(DebugHudLines lines, @Nullable World world, @Nullable WorldChunk clientChunk, @Nullable WorldChunk chunk) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        GameOptions gameOptions = minecraftClient.options;
        lines.addLine(
            String.format(
                Locale.ROOT,
                "%s%s B: %d",
                gameOptions.getImprovedTransparency().getValue() ? "improved-transparency" : "",
                gameOptions.getCloudRenderMode().getValue() == CloudRenderMode.OFF
                    ? ""
                    : (gameOptions.getCloudRenderMode().getValue() == CloudRenderMode.FAST ? " fast-clouds" : " fancy-clouds"),
                gameOptions.getBiomeBlendRadius().getValue()
            )
        );
    }

    @Override
    public boolean canShow(boolean reducedDebugInfo) {
        return true;
    }
}

