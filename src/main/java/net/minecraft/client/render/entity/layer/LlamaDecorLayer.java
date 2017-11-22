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
        new Identifier("textures/entity/llama/decor/decor_white.png"),
        new Identifier("textures/entity/llama/decor/decor_orange.png"),
        new Identifier("textures/entity/llama/decor/decor_magenta.png"),
        new Identifier("textures/entity/llama/decor/decor_light_blue.png"),
        new Identifier("textures/entity/llama/decor/decor_yellow.png"),
        new Identifier("textures/entity/llama/decor/decor_lime.png"),
        new Identifier("textures/entity/llama/decor/decor_pink.png"),
        new Identifier("textures/entity/llama/decor/decor_gray.png"),
        new Identifier("textures/entity/llama/decor/decor_light_gray.png"),
        new Identifier("textures/entity/llama/decor/decor_cyan.png"),
        new Identifier("textures/entity/llama/decor/decor_purple.png"),
        new Identifier("textures/entity/llama/decor/decor_blue.png"),
        new Identifier("textures/entity/llama/decor/decor_brown.png"),
        new Identifier("textures/entity/llama/decor/decor_green.png"),
        new Identifier("textures/entity/llama/decor/decor_red.png"),
        new Identifier("textures/entity/llama/decor/decor_black.png")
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

