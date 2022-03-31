package net.minecraft;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.WardenEntity;

@Environment(EnvType.CLIENT)
public interface class_7288$class_7311<T extends WardenEntity, M extends EntityModel<T>> {
    List<ModelPart> getPartsToDraw(M entityModel);
}

