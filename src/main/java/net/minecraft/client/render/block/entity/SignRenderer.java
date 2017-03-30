package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.render.model.block.entity.SignModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/entity/sign.png");
    private final SignModel model = new SignModel();
}

