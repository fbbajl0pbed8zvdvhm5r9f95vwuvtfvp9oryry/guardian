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
public class FoliageColorReloader extends C_0318732<int[]> {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    protected int[] m_6387389(ResourceManager resourceManager, C_5142493 c_5142493) {
        try {
            return C_1222501.m_2934975(resourceManager, FOLIAGE_LOCATION);
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load foliage color texture", iOException);
        }
    }

    protected void m_0692734(int[] is, ResourceManager resourceManager, C_5142493 c_5142493) {
        FoliageColors.set(is);
    }
}

