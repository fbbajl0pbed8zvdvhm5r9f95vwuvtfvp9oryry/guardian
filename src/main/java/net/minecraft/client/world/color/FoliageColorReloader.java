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
public class FoliageColorReloader extends C_90464606<int[]> {
    private static final Identifier FOLIAGE_LOCATION = new Identifier("textures/colormap/foliage.png");

    protected int[] m_03205478(ResourceManager resourceManager, C_74621486 c_74621486) {
        try {
            return C_73237870.m_91547354(resourceManager, FOLIAGE_LOCATION);
        } catch (IOException iOException) {
            throw new IllegalStateException("Failed to load foliage color texture", iOException);
        }
    }

    protected void m_79435188(int[] is, ResourceManager resourceManager, C_74621486 c_74621486) {
        FoliageColors.set(is);
    }
}

