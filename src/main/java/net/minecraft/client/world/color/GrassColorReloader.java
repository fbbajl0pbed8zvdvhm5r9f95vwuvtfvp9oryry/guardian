package net.minecraft.client.world.color;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_0318732;
import net.minecraft.unmapped.C_1222501;
import net.minecraft.unmapped.C_5142493;

@Environment(EnvType.CLIENT)
public class GrassColorReloader extends C_0318732<int[]> {
    private static final Identifier GRASS_LOCATION = new Identifier("textures/colormap/grass.png");

    protected int[] m_7165373(ResourceManager resourceManager, C_5142493 c_5142493) {
        try {
            return C_1222501.m_2934975(resourceManager, GRASS_LOCATION);
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load grass color texture", iOException);
        }
    }

    protected void m_0692734(int[] is, ResourceManager resourceManager, C_5142493 c_5142493) {
        GrassColors.set(is);
    }
}

