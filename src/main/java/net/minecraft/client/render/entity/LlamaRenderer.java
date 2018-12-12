package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.LlamaDecorLayer;
import net.minecraft.client.render.model.entity.LlamaModel;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LlamaRenderer extends MobRenderer<LlamaEntity, LlamaModel<LlamaEntity>> {
    private static final Identifier[] LLAMA_LOCATIONS = new Identifier[]{
        new Identifier("textures/entity/llama/creamy.png"),
        new Identifier("textures/entity/llama/white.png"),
        new Identifier("textures/entity/llama/brown.png"),
        new Identifier("textures/entity/llama/gray.png")
    };

    public LlamaRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new LlamaModel<>(0.0F), 0.7F);
        this.addLayer(new LlamaDecorLayer(this));
    }

    protected Identifier getTextureLocation(LlamaEntity llamaEntity) {
        return LLAMA_LOCATIONS[llamaEntity.getVariant()];
    }
}

