package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LlamaRenderer;
import net.minecraft.client.render.model.entity.LlamaModel;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class LlamaDecorLayer implements EntityRenderLayer<LlamaEntity> {
    private static final Identifier[] TEXTURES = new Identifier[]{
        new Identifier("textures/entity/llama/decor/white.png"),
        new Identifier("textures/entity/llama/decor/orange.png"),
        new Identifier("textures/entity/llama/decor/magenta.png"),
        new Identifier("textures/entity/llama/decor/light_blue.png"),
        new Identifier("textures/entity/llama/decor/yellow.png"),
        new Identifier("textures/entity/llama/decor/lime.png"),
        new Identifier("textures/entity/llama/decor/pink.png"),
        new Identifier("textures/entity/llama/decor/gray.png"),
        new Identifier("textures/entity/llama/decor/light_gray.png"),
        new Identifier("textures/entity/llama/decor/cyan.png"),
        new Identifier("textures/entity/llama/decor/purple.png"),
        new Identifier("textures/entity/llama/decor/blue.png"),
        new Identifier("textures/entity/llama/decor/brown.png"),
        new Identifier("textures/entity/llama/decor/green.png"),
        new Identifier("textures/entity/llama/decor/red.png"),
        new Identifier("textures/entity/llama/decor/black.png")
    };
    private final LlamaRenderer renderer;
    private final LlamaModel model = new LlamaModel(0.5F);

    public LlamaDecorLayer(LlamaRenderer llamaRenderer) {
        this.renderer = llamaRenderer;
    }

    public void render(LlamaEntity llamaEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (llamaEntity.isSwag()) {
            this.renderer.bindTexture(TEXTURES[llamaEntity.getSwag().getId()]);
            this.model.copyPropertiesFrom(this.renderer.getModel());
            this.model.render(llamaEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

