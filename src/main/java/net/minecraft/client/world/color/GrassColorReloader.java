package net.minecraft.client.world.color;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_73237870;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_90464606;

@Environment(EnvType.CLIENT)
public class GrassColorReloader extends C_90464606<int[]> {
    private static final Identifier GRASS_LOCATION = new Identifier("textures/colormap/grass.png");

    protected int[] m_15612913(ResourceManager resourceManager, C_74621486 c_74621486) {
        try {
            return C_73237870.m_91547354(resourceManager, GRASS_LOCATION);
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load grass color texture", iOException);
        }
    }

    protected void m_60122225(int[] is, ResourceManager resourceManager, C_74621486 c_74621486) {
        GrassColors.set(is);
    }
}

