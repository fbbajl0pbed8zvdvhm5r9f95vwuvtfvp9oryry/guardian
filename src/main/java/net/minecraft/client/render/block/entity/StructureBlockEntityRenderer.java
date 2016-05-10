package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.StructureBlockEntity;

@Environment(EnvType.CLIENT)
public class StructureBlockEntityRenderer extends BlockEntityRenderer<StructureBlockEntity> {
    public void render(StructureBlockEntity structureBlockEntity, double d, double e, double f, float g, int i) {
    }

    public boolean method_12412(StructureBlockEntity structureBlockEntity) {
        return true;
    }
}

