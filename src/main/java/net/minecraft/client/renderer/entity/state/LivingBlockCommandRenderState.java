package net.minecraft.client.renderer.entity.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.LivingBlockCommand;

@Environment(EnvType.CLIENT)
public class LivingBlockCommandRenderState extends EntityRenderState {
    public LivingBlockCommand.Type commandType = LivingBlockCommand.Type.TYPE_MOVE;
    public float visibility = 1.0F;
}

