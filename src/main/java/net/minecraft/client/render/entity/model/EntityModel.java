package net.minecraft.client.render.entity.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextureOffset;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;

@Environment(EnvType.CLIENT)
public abstract class EntityModel {
    public float handSwingProgress;
    public boolean riding = false;
    public List parts = new ArrayList();
    public boolean child = true;
    private Map textureMap = new HashMap();
    public int textureWidth = 64;
    public int textureHeight = 32;

    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
    }

    public void method_1177(MobEntity var1, float var2, float var3, float var4) {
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
}

