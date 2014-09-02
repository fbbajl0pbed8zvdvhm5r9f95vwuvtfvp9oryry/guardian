package net.minecraft.client.render.model;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.ModelBox;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.TextureOffset;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.GlAllocationUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ModelPart {
    public float textureWidth = 64.0F;
    public float textureHeight = 32.0F;
    private int textureOffsetU;
    private int textureOffsetV;
    public float pivotX;
    public float pivotY;
    public float pivotZ;
    public float posX;
    public float posY;
    public float posZ;
    private boolean compiledList;
    private int glList;
    public boolean mirror;
    public boolean visible = true;
    public boolean hide;
    public List cuboids = Lists.newArrayList();
    public List modelList;
    public final String name;
    private EntityModel renderer;
    public float offsetX;
    public float offsetY;
    public float offsetZ;

    public ModelPart(EntityModel var1, String var2) {
        this.renderer = var1;
        var1.parts.add(this);
        this.name = var2;
        this.setTextureSize(var1.textureWidth, var1.textureHeight);
    }

    public ModelPart(EntityModel var1) {
        this(var1, null);
    }

    public ModelPart(EntityModel var1, int var2, int var3) {
        this(var1);
        this.setTextureOffset(var2, var3);
    }

    public void add(ModelPart var1) {
        if (this.modelList == null) {
            this.modelList = Lists.newArrayList();
        }

        this.modelList.add(var1);
    }

    public ModelPart setTextureOffset(int var1, int var2) {
        this.textureOffsetU = var1;
        this.textureOffsetV = var2;
        return this;
    }

    public ModelPart addCuboid(String var1, float var2, float var3, float var4, int var5, int var6, int var7) {
        var1 = this.name + "." + var1;
        TextureOffset var8 = this.renderer.getTexture(var1);
        this.setTextureOffset(var8.x, var8.y);
        this.cuboids.add(new ModelBox(this, this.textureOffsetU, this.textureOffsetV, var2, var3, var4, var5, var6, var7, 0.0F).setName(var1));
        return this;
    }

    public ModelPart addCuboid(float var1, float var2, float var3, int var4, int var5, int var6) {
        this.cuboids.add(new ModelBox(this, this.textureOffsetU, this.textureOffsetV, var1, var2, var3, var4, var5, var6, 0.0F));
        return this;
    }

    public ModelPart addCuboid(float var1, float var2, float var3, int var4, int var5, int var6, boolean var7) {
        this.cuboids.add(new ModelBox(this, this.textureOffsetU, this.textureOffsetV, var1, var2, var3, var4, var5, var6, 0.0F, var7));
        return this;
    }

    public void addCuboid(float var1, float var2, float var3, int var4, int var5, int var6, float var7) {
        this.cuboids.add(new ModelBox(this, this.textureOffsetU, this.textureOffsetV, var1, var2, var3, var4, var5, var6, var7));
    }

    public void setPivot(float var1, float var2, float var3) {
        this.pivotX = var1;
        this.pivotY = var2;
        this.pivotZ = var3;
    }

    public void render(float var1) {
        if (!this.hide) {
            if (this.visible) {
                if (!this.compiledList) {
                    this.compileList(var1);
                }

                GlStateManager.translate(this.offsetX, this.offsetY, this.offsetZ);
                if (this.posX != 0.0F || this.posY != 0.0F || this.posZ != 0.0F) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(this.pivotX * var1, this.pivotY * var1, this.pivotZ * var1);
                    if (this.posZ != 0.0F) {
                        GlStateManager.rotate(this.posZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.posY != 0.0F) {
                        GlStateManager.rotate(this.posY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.posX != 0.0F) {
                        GlStateManager.rotate(this.posX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }

                    GlStateManager.callList(this.glList);
                    if (this.modelList != null) {
                        for (int var4 = 0; var4 < this.modelList.size(); var4++) {
                            ((ModelPart)this.modelList.get(var4)).render(var1);
                        }
                    }

                    GlStateManager.popMatrix();
                } else if (this.pivotX == 0.0F && this.pivotY == 0.0F && this.pivotZ == 0.0F) {
                    GlStateManager.callList(this.glList);
                    if (this.modelList != null) {
                        for (int var3 = 0; var3 < this.modelList.size(); var3++) {
                            ((ModelPart)this.modelList.get(var3)).render(var1);
                        }
                    }
                } else {
                    GlStateManager.translate(this.pivotX * var1, this.pivotY * var1, this.pivotZ * var1);
                    GlStateManager.callList(this.glList);
                    if (this.modelList != null) {
                        for (int var2 = 0; var2 < this.modelList.size(); var2++) {
                            ((ModelPart)this.modelList.get(var2)).render(var1);
                        }
                    }

                    GlStateManager.translate(-this.pivotX * var1, -this.pivotY * var1, -this.pivotZ * var1);
                }

                GlStateManager.translate(-this.offsetX, -this.offsetY, -this.offsetZ);
            }
        }
    }

    public void rotateAndRender(float var1) {
        if (!this.hide) {
            if (this.visible) {
                if (!this.compiledList) {
                    this.compileList(var1);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translate(this.pivotX * var1, this.pivotY * var1, this.pivotZ * var1);
                if (this.posY != 0.0F) {
                    GlStateManager.rotate(this.posY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.posX != 0.0F) {
                    GlStateManager.rotate(this.posX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.posZ != 0.0F) {
                    GlStateManager.rotate(this.posZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                }

                GlStateManager.callList(this.glList);
                GlStateManager.popMatrix();
            }
        }
    }

    public void preRender(float var1) {
        if (!this.hide) {
            if (this.visible) {
                if (!this.compiledList) {
                    this.compileList(var1);
                }

                if (this.posX != 0.0F || this.posY != 0.0F || this.posZ != 0.0F) {
                    GlStateManager.translate(this.pivotX * var1, this.pivotY * var1, this.pivotZ * var1);
                    if (this.posZ != 0.0F) {
                        GlStateManager.rotate(this.posZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.posY != 0.0F) {
                        GlStateManager.rotate(this.posY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.posX != 0.0F) {
                        GlStateManager.rotate(this.posX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }
                } else if (this.pivotX != 0.0F || this.pivotY != 0.0F || this.pivotZ != 0.0F) {
                    GlStateManager.translate(this.pivotX * var1, this.pivotY * var1, this.pivotZ * var1);
                }
            }
        }
    }

    private void compileList(float var1) {
        this.glList = GlAllocationUtils.genLists(1);
        GL11.glNewList(this.glList, 4864);
        BufferBuilder var2 = Tessellator.getInstance().getBuffer();

        for (int var3 = 0; var3 < this.cuboids.size(); var3++) {
            ((ModelBox)this.cuboids.get(var3)).draw(var2, var1);
        }

        GL11.glEndList();
        this.compiledList = true;
    }

    public ModelPart setTextureSize(int var1, int var2) {
        this.textureWidth = var1;
        this.textureHeight = var2;
        return this;
    }
}

