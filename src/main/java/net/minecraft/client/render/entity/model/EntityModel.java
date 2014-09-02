package net.minecraft.client.render.entity.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextureOffset;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public abstract class EntityModel {
    public float handSwingProgress;
    public boolean riding;
    public boolean child = true;
    public List parts = Lists.newArrayList();
    private Map textureMap = Maps.newHashMap();
    public int textureWidth = 64;
    public int textureHeight = 32;

    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
    }

    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
    }

    public ModelPart method_4273(Random var1) {
        return (ModelPart)this.parts.get(var1.nextInt(this.parts.size()));
    }

    protected void putTexture(String var1, int var2, int var3) {
        this.textureMap.put(var1, new TextureOffset(var2, var3));
    }

    public TextureOffset getTexture(String var1) {
        return (TextureOffset)this.textureMap.get(var1);
    }

    public static void copyModelPart(ModelPart var0, ModelPart var1) {
        var1.posX = var0.posX;
        var1.posY = var0.posY;
        var1.posZ = var0.posZ;
        var1.pivotX = var0.pivotX;
        var1.pivotY = var0.pivotY;
        var1.pivotZ = var0.pivotZ;
    }

    public void copy(EntityModel var1) {
        this.handSwingProgress = var1.handSwingProgress;
        this.riding = var1.riding;
        this.child = var1.child;
    }
}

