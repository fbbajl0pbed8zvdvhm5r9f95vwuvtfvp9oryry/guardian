package net.minecraft.client.render.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ModelPart {
    public float textureWidth = 64.0F;
    public float textureHeight = 32.0F;
    private int u;
    private int v;
    public float x;
    public float y;
    public float z;
    public float rotationX;
    public float rotationY;
    public float rotationZ;
    private boolean compiled;
    private int glList;
    public boolean flipped;
    public boolean visible = true;
    public boolean invisible;
    public List boxes = Lists.newArrayList();
    public List children;
    public final String id;
    private Model model;
    public float translateX;
    public float translateY;
    public float translateZ;

    public ModelPart(Model var1, String var2) {
        this.model = var1;
        var1.parts.add(this);
        this.id = var2;
        this.setTextureSize(var1.textureWidth, var1.textureHeight);
    }

    public ModelPart(Model var1) {
        this(var1, null);
    }

    public ModelPart(Model var1, int var2, int var3) {
        this(var1);
        this.setTextureCoords(var2, var3);
    }

    public void addChild(ModelPart var1) {
        if (this.children == null) {
            this.children = Lists.newArrayList();
        }

        this.children.add(var1);
    }

    public ModelPart setTextureCoords(int var1, int var2) {
        this.u = var1;
        this.v = var2;
        return this;
    }

    public ModelPart addBox(String var1, float var2, float var3, float var4, int var5, int var6, int var7) {
        var1 = this.id + "." + var1;
        TexturePos var8 = this.model.getTexturePos(var1);
        this.setTextureCoords(var8.u, var8.v);
        this.boxes.add(new Box(this, this.u, this.v, var2, var3, var4, var5, var6, var7, 0.0F).setId(var1));
        return this;
    }

    public ModelPart addBox(float var1, float var2, float var3, int var4, int var5, int var6) {
        this.boxes.add(new Box(this, this.u, this.v, var1, var2, var3, var4, var5, var6, 0.0F));
        return this;
    }

    public ModelPart addBox(float var1, float var2, float var3, int var4, int var5, int var6, boolean var7) {
        this.boxes.add(new Box(this, this.u, this.v, var1, var2, var3, var4, var5, var6, 0.0F, var7));
        return this;
    }

    public void addBox(float var1, float var2, float var3, int var4, int var5, int var6, float var7) {
        this.boxes.add(new Box(this, this.u, this.v, var1, var2, var3, var4, var5, var6, var7));
    }

    public void setPos(float var1, float var2, float var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public void render(float var1) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(var1);
                }

                GlStateManager.translatef(this.translateX, this.translateY, this.translateZ);
                if (this.rotationX != 0.0F || this.rotationY != 0.0F || this.rotationZ != 0.0F) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(this.x * var1, this.y * var1, this.z * var1);
                    if (this.rotationZ != 0.0F) {
                        GlStateManager.rotatef(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotationY != 0.0F) {
                        GlStateManager.rotatef(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotationX != 0.0F) {
                        GlStateManager.rotatef(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }

                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int var4 = 0; var4 < this.children.size(); var4++) {
                            ((ModelPart)this.children.get(var4)).render(var1);
                        }
                    }

                    GlStateManager.popMatrix();
                } else if (this.x == 0.0F && this.y == 0.0F && this.z == 0.0F) {
                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int var3 = 0; var3 < this.children.size(); var3++) {
                            ((ModelPart)this.children.get(var3)).render(var1);
                        }
                    }
                } else {
                    GlStateManager.translatef(this.x * var1, this.y * var1, this.z * var1);
                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int var2 = 0; var2 < this.children.size(); var2++) {
                            ((ModelPart)this.children.get(var2)).render(var1);
                        }
                    }

                    GlStateManager.translatef(-this.x * var1, -this.y * var1, -this.z * var1);
                }

                GlStateManager.translatef(-this.translateX, -this.translateY, -this.translateZ);
            }
        }
    }

    public void renderForceTransform(float var1) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(var1);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.x * var1, this.y * var1, this.z * var1);
                if (this.rotationY != 0.0F) {
                    GlStateManager.rotatef(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.rotationX != 0.0F) {
                    GlStateManager.rotatef(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.rotationZ != 0.0F) {
                    GlStateManager.rotatef(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                }

                GlStateManager.callList(this.glList);
                GlStateManager.popMatrix();
            }
        }
    }

    public void transform(float var1) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(var1);
                }

                if (this.rotationX != 0.0F || this.rotationY != 0.0F || this.rotationZ != 0.0F) {
                    GlStateManager.translatef(this.x * var1, this.y * var1, this.z * var1);
                    if (this.rotationZ != 0.0F) {
                        GlStateManager.rotatef(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotationY != 0.0F) {
                        GlStateManager.rotatef(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotationX != 0.0F) {
                        GlStateManager.rotatef(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }
                } else if (this.x != 0.0F || this.y != 0.0F || this.z != 0.0F) {
                    GlStateManager.translatef(this.x * var1, this.y * var1, this.z * var1);
                }
            }
        }
    }

    private void compile(float var1) {
        this.glList = MemoryTracker.getLists(1);
        GL11.glNewList(this.glList, 4864);
        BufferBuilder var2 = Tesselator.getInstance().getBuffer();

        for (int var3 = 0; var3 < this.boxes.size(); var3++) {
            ((Box)this.boxes.get(var3)).compile(var2, var1);
        }

        GL11.glEndList();
        this.compiled = true;
    }

    public ModelPart setTextureSize(int var1, int var2) {
        this.textureWidth = var1;
        this.textureHeight = var2;
        return this;
    }
}

