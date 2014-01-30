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
    public List parts = Lists.newArrayList();
    private Map texturePositions = Maps.newHashMap();
    public int textureWidth = 64;
    public int textureHeight = 32;

    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
    }

    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
    }

    public ModelPart pickPart(Random var1) {
        return (ModelPart)this.parts.get(var1.nextInt(this.parts.size()));
    }

    protected void setTexturePos(String var1, int var2, int var3) {
        this.texturePositions.put(var1, new TexturePos(var2, var3));
    }

    public TexturePos getTexturePos(String var1) {
        return (TexturePos)this.texturePositions.get(var1);
    }

    public static void copyRotation(ModelPart var0, ModelPart var1) {
        var1.rotationX = var0.rotationX;
        var1.rotationY = var0.rotationY;
        var1.rotationZ = var0.rotationZ;
        var1.x = var0.x;
        var1.y = var0.y;
        var1.z = var0.z;
    }

    public void copyPropertiesFrom(Model var1) {
        this.attackAnimationProgress = var1.attackAnimationProgress;
        this.riding = var1.riding;
        this.isBaby = var1.isBaby;
    }
}

