package net.minecraft.client.render.model;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_05340280;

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
    public final List<Box> boxes = Lists.newArrayList();
    public List<ModelPart> children;
    public final String id;
    public float translateX;
    public float translateY;
    public float translateZ;

    public ModelPart(C_05340280 c_05340280, String string) {
        c_05340280.f_92079471.add(this);
        this.id = string;
        this.setTextureSize(c_05340280.f_35376783, c_05340280.f_50207596);
    }

    public ModelPart(C_05340280 c_05340280) {
        this(c_05340280, null);
    }

    public ModelPart(C_05340280 c_05340280, int i, int j) {
        this(c_05340280);
        this.setTextureCoords(i, j);
    }

    public void m_77517850(ModelPart modelPart) {
        this.rotationX = modelPart.rotationX;
        this.rotationY = modelPart.rotationY;
        this.rotationZ = modelPart.rotationZ;
        this.x = modelPart.x;
        this.y = modelPart.y;
        this.z = modelPart.z;
    }

    public void addChild(ModelPart modelPart) {
        if (this.children == null) {
            this.children = Lists.newArrayList();
        }

        this.children.add(modelPart);
    }

    public void m_67659449(ModelPart modelPart) {
        if (this.children != null) {
            this.children.remove(modelPart);
        }
    }

    public ModelPart setTextureCoords(int i, int j) {
        this.u = i;
        this.v = j;
        return this;
    }

    public ModelPart addBox(String string, float f, float g, float h, int i, int j, int k, float l, int m, int n) {
        string = this.id + "." + string;
        this.setTextureCoords(m, n);
        this.boxes.add(new Box(this, this.u, this.v, f, g, h, i, j, k, l).setId(string));
        return this;
    }

    public ModelPart addBox(float f, float g, float h, int i, int j, int k) {
        this.boxes.add(new Box(this, this.u, this.v, f, g, h, i, j, k, 0.0F));
        return this;
    }

    public ModelPart addBox(float f, float g, float h, int i, int j, int k, boolean bl) {
        this.boxes.add(new Box(this, this.u, this.v, f, g, h, i, j, k, 0.0F, bl));
        return this;
    }

    public void addBox(float f, float g, float h, int i, int j, int k, float l) {
        this.boxes.add(new Box(this, this.u, this.v, f, g, h, i, j, k, l));
    }

    public void addBox(float f, float g, float h, int i, int j, int k, float l, boolean bl) {
        this.boxes.add(new Box(this, this.u, this.v, f, g, h, i, j, k, l, bl));
    }

    public void setPos(float f, float g, float h) {
        this.x = f;
        this.y = g;
        this.z = h;
    }

    public void render(float f) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translate(this.translateX, this.translateY, this.translateZ);
                if (this.rotationX != 0.0F || this.rotationY != 0.0F || this.rotationZ != 0.0F) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(this.x * f, this.y * f, this.z * f);
                    if (this.rotationZ != 0.0F) {
                        GlStateManager.rotate(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotationY != 0.0F) {
                        GlStateManager.rotate(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotationX != 0.0F) {
                        GlStateManager.rotate(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }

                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int i = 0; i < this.children.size(); i++) {
                            this.children.get(i).render(f);
                        }
                    }

                    GlStateManager.popMatrix();
                } else if (this.x == 0.0F && this.y == 0.0F && this.z == 0.0F) {
                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int k = 0; k < this.children.size(); k++) {
                            this.children.get(k).render(f);
                        }
                    }
                } else {
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(this.x * f, this.y * f, this.z * f);
                    GlStateManager.callList(this.glList);
                    if (this.children != null) {
                        for (int j = 0; j < this.children.size(); j++) {
                            this.children.get(j).render(f);
                        }
                    }

                    GlStateManager.popMatrix();
                }

                GlStateManager.popMatrix();
            }
        }
    }

    public void renderForceTransform(float f) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translate(this.x * f, this.y * f, this.z * f);
                if (this.rotationY != 0.0F) {
                    GlStateManager.rotate(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.rotationX != 0.0F) {
                    GlStateManager.rotate(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.rotationZ != 0.0F) {
                    GlStateManager.rotate(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                }

                GlStateManager.callList(this.glList);
                GlStateManager.popMatrix();
            }
        }
    }

    public void transform(float f) {
        if (!this.invisible) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                if (this.rotationX != 0.0F || this.rotationY != 0.0F || this.rotationZ != 0.0F) {
                    GlStateManager.translate(this.x * f, this.y * f, this.z * f);
                    if (this.rotationZ != 0.0F) {
                        GlStateManager.rotate(this.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotationY != 0.0F) {
                        GlStateManager.rotate(this.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotationX != 0.0F) {
                        GlStateManager.rotate(this.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                    }
                } else if (this.x != 0.0F || this.y != 0.0F || this.z != 0.0F) {
                    GlStateManager.translate(this.x * f, this.y * f, this.z * f);
                }
            }
        }
    }

    private void compile(float f) {
        this.glList = MemoryTracker.getLists(1);
        GlStateManager.newList(this.glList, 4864);
        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();

        for (int i = 0; i < this.boxes.size(); i++) {
            this.boxes.get(i).compile(bufferBuilder, f);
        }

        GlStateManager.endList();
        this.compiled = true;
    }

    public ModelPart setTextureSize(int i, int j) {
        this.textureWidth = i;
        this.textureHeight = j;
        return this;
    }
}

