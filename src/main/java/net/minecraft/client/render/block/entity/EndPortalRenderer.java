package net.minecraft.client.render.block.entity;

import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndPortalRenderer extends BlockEntityRenderer<EndPortalBlockEntity> {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Random RANDOM = new Random(31100L);
    private static final FloatBuffer MODELVIEW = MemoryTracker.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION = MemoryTracker.createFloatBuffer(16);
    private FloatBuffer buffer = MemoryTracker.createFloatBuffer(16);
}

