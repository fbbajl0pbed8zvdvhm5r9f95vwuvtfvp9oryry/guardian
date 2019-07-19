package net.minecraft.client.model.geom;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;

@Environment(EnvType.CLIENT)
public class ModelPart {
    public float xTexSize;
    public float yTexSize;
    private int xTexOffs;
    private int yTexOffs;
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    private boolean compiled;
    private int list;
    public boolean mirror;
    public boolean visible;
    public boolean neverRender;
    public final List<Cube> cubes;
    public List<ModelPart> children;
    public final String id;
    public float translateX;
    public float translateY;
    public float translateZ;

    public ModelPart(Model model, String string) {
        this.xTexSize = 64.0F;
        this.yTexSize = 32.0F;
        this.visible = true;
        this.cubes = Lists.newArrayList();
        model.cubes.add(this);
        this.id = string;
        this.setTexSize(model.texWidth, model.texHeight);
    }

    public ModelPart(Model model) {
        this(model, (String)null);
    }

    public ModelPart(Model model, int i, int j) {
        this(model);
        this.texOffs(i, j);
    }

    public void copyFrom(ModelPart modelPart) {
        this.xRot = modelPart.xRot;
        this.yRot = modelPart.yRot;
        this.zRot = modelPart.zRot;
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

    public void removeChild(ModelPart modelPart) {
        if (this.children != null) {
            this.children.remove(modelPart);
        }

    }

    public ModelPart texOffs(int i, int j) {
        this.xTexOffs = i;
        this.yTexOffs = j;
        return this;
    }

    public ModelPart addBox(String string, float f, float g, float h, int i, int j, int k, float l, int m, int n) {
        string = this.id + "." + string;
        this.texOffs(m, n);
        this.cubes.add((new Cube(this, this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l)).setId(string));
        return this;
    }

    public ModelPart addBox(float f, float g, float h, int i, int j, int k) {
        this.cubes.add(new Cube(this, this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, 0.0F));
        return this;
    }

    public ModelPart addBox(float f, float g, float h, int i, int j, int k, boolean bl) {
        this.cubes.add(new Cube(this, this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, 0.0F, bl));
        return this;
    }

    public void addBox(float f, float g, float h, int i, int j, int k, float l) {
        this.cubes.add(new Cube(this, this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l));
    }

    public void addBox(float f, float g, float h, int i, int j, int k, float l, boolean bl) {
        this.cubes.add(new Cube(this, this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l, bl));
    }

    public void setPos(float f, float g, float h) {
        this.x = f;
        this.y = g;
        this.z = h;
    }

    public void render(float f) {
        if (!this.neverRender) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.translateX, this.translateY, this.translateZ);
                int i;
                if (this.xRot == 0.0F && this.yRot == 0.0F && this.zRot == 0.0F) {
                    if (this.x == 0.0F && this.y == 0.0F && this.z == 0.0F) {
                        GlStateManager.callList(this.list);
                        if (this.children != null) {
                            for(i = 0; i < this.children.size(); ++i) {
                                ((ModelPart)this.children.get(i)).render(f);
                            }
                        }
                    } else {
                        GlStateManager.pushMatrix();
                        GlStateManager.translatef(this.x * f, this.y * f, this.z * f);
                        GlStateManager.callList(this.list);
                        if (this.children != null) {
                            for(i = 0; i < this.children.size(); ++i) {
                                ((ModelPart)this.children.get(i)).render(f);
                            }
                        }

                        GlStateManager.popMatrix();
                    }
                } else {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(this.x * f, this.y * f, this.z * f);
                    if (this.zRot != 0.0F) {
                        GlStateManager.rotatef(this.zRot * 57.295776F, 0.0F, 0.0F, 1.0F);
                    }

                    if (this.yRot != 0.0F) {
                        GlStateManager.rotatef(this.yRot * 57.295776F, 0.0F, 1.0F, 0.0F);
                    }

                    if (this.xRot != 0.0F) {
                        GlStateManager.rotatef(this.xRot * 57.295776F, 1.0F, 0.0F, 0.0F);
                    }

                    GlStateManager.callList(this.list);
                    if (this.children != null) {
                        for(i = 0; i < this.children.size(); ++i) {
                            ((ModelPart)this.children.get(i)).render(f);
                        }
                    }

                    GlStateManager.popMatrix();
                }

                GlStateManager.popMatrix();
            }
        }
    }

    public void renderRollable(float f) {
        if (!this.neverRender) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.x * f, this.y * f, this.z * f);
                if (this.yRot != 0.0F) {
                    GlStateManager.rotatef(this.yRot * 57.295776F, 0.0F, 1.0F, 0.0F);
                }

                if (this.xRot != 0.0F) {
                    GlStateManager.rotatef(this.xRot * 57.295776F, 1.0F, 0.0F, 0.0F);
                }

                if (this.zRot != 0.0F) {
                    GlStateManager.rotatef(this.zRot * 57.295776F, 0.0F, 0.0F, 1.0F);
                }

                GlStateManager.callList(this.list);
                GlStateManager.popMatrix();
            }
        }
    }

    public void translateTo(float f) {
        if (!this.neverRender) {
            if (this.visible) {
                if (!this.compiled) {
                    this.compile(f);
                }

                if (this.xRot == 0.0F && this.yRot == 0.0F && this.zRot == 0.0F) {
                    if (this.x != 0.0F || this.y != 0.0F || this.z != 0.0F) {
                        GlStateManager.translatef(this.x * f, this.y * f, this.z * f);
                    }
                } else {
                    GlStateManager.translatef(this.x * f, this.y * f, this.z * f);
                    if (this.zRot != 0.0F) {
                        GlStateManager.rotatef(this.zRot * 57.295776F, 0.0F, 0.0F, 1.0F);
                    }

                    if (this.yRot != 0.0F) {
                        GlStateManager.rotatef(this.yRot * 57.295776F, 0.0F, 1.0F, 0.0F);
                    }

                    if (this.xRot != 0.0F) {
                        GlStateManager.rotatef(this.xRot * 57.295776F, 1.0F, 0.0F, 0.0F);
                    }
                }

            }
        }
    }

    private void compile(float f) {
        this.list = MemoryTracker.genLists(1);
        GlStateManager.newList(this.list, 4864);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();

        for(int i = 0; i < this.cubes.size(); ++i) {
            ((Cube)this.cubes.get(i)).compile(bufferBuilder, f);
        }

        GlStateManager.endList();
        this.compiled = true;
    }

    public ModelPart setTexSize(int i, int j) {
        this.xTexSize = (float)i;
        this.yTexSize = (float)j;
        return this;
    }
}

