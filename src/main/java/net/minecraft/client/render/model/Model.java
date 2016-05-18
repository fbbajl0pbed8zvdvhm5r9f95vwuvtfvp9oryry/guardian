package net.minecraft.client.render.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public abstract class Model {
    public float attackAnimationProgress;
    public boolean riding;
    public boolean isBaby = true;
    public List<ModelPart> parts = Lists.newArrayList();
    private final Map<String, TexturePos> texturePositions = Maps.newHashMap();
    public int textureWidth = 64;
    public int textureHeight = 32;

    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
    }

    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
    }

    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
    }

    public ModelPart pickPart(Random random) {
        return this.parts.get(random.nextInt(this.parts.size()));
    }

    protected void setTexturePos(String string, int i, int j) {
        this.texturePositions.put(string, new TexturePos(i, j));
    }

    public TexturePos getTexturePos(String string) {
        return this.texturePositions.get(string);
    }

    public static void copyRotation(ModelPart modelPart, ModelPart modelPart2) {
        modelPart2.rotationX = modelPart.rotationX;
        modelPart2.rotationY = modelPart.rotationY;
        modelPart2.rotationZ = modelPart.rotationZ;
        modelPart2.x = modelPart.x;
        modelPart2.y = modelPart.y;
        modelPart2.z = modelPart.z;
    }

    public void copyPropertiesFrom(Model model) {
        this.attackAnimationProgress = model.attackAnimationProgress;
        this.riding = model.riding;
        this.isBaby = model.isBaby;
    }
}

