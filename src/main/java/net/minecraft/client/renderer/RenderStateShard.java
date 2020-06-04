package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public abstract class RenderStateShard {
    protected final String name;
    private final Runnable setupState;
    private final Runnable clearState;
    protected static final TransparencyStateShard NO_TRANSPARENCY = new TransparencyStateShard("no_transparency", () -> {
        RenderSystem.disableBlend();
    }, () -> {
    });
    protected static final TransparencyStateShard ADDITIVE_TRANSPARENCY = new TransparencyStateShard("additive_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard LIGHTNING_TRANSPARENCY = new TransparencyStateShard("lightning_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().levelRenderer.getWeatherTarget().bindWrite(false);
        }

    }, () -> {
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        }

        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard GLINT_TRANSPARENCY = new TransparencyStateShard("glint_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().levelRenderer.getItemEntityTarget().bindWrite(false);
        }

    }, () -> {
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        }

        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard GLINT_DIRECT_TRANSPARENCY = new TransparencyStateShard("glint_gui_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard CRUMBLING_TRANSPARENCY = new TransparencyStateShard("crumbling_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard TRANSLUCENT_TRANSPARENCY = new TransparencyStateShard("translucent_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard DRAGON_EXPLOSION_TRANSPARENCY = new TransparencyStateShard("dragon_explosion_transparency", () -> {
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().levelRenderer.getWeatherTarget().bindWrite(false);
        }

    }, () -> {
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        }

    });
    protected static final TransparencyStateShard ITEM_TRANSPARENCY = new TransparencyStateShard("item_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().levelRenderer.getItemEntityTarget().bindWrite(false);
        }

    }, () -> {
        if (Minecraft.useShaderTransparency()) {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        }

        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final AlphaStateShard NO_ALPHA = new AlphaStateShard(0.0F);
    protected static final AlphaStateShard DEFAULT_ALPHA = new AlphaStateShard(0.003921569F);
    protected static final AlphaStateShard MIDWAY_ALPHA = new AlphaStateShard(0.5F);
    protected static final ShadeModelStateShard FLAT_SHADE = new ShadeModelStateShard(false);
    protected static final ShadeModelStateShard SMOOTH_SHADE = new ShadeModelStateShard(true);
    protected static final TextureStateShard BLOCK_SHEET_MIPPED;
    protected static final TextureStateShard BLOCK_SHEET;
    protected static final TextureStateShard NO_TEXTURE;
    protected static final TexturingStateShard DEFAULT_TEXTURING;
    protected static final TexturingStateShard OUTLINE_TEXTURING;
    protected static final TexturingStateShard GLINT_TEXTURING;
    protected static final TexturingStateShard ENTITY_GLINT_TEXTURING;
    protected static final LightmapStateShard LIGHTMAP;
    protected static final LightmapStateShard NO_LIGHTMAP;
    protected static final OverlayStateShard OVERLAY;
    protected static final OverlayStateShard NO_OVERLAY;
    protected static final DiffuseLightingStateShard DIFFUSE_LIGHTING;
    protected static final DiffuseLightingStateShard NO_DIFFUSE_LIGHTING;
    protected static final CullStateShard CULL;
    protected static final CullStateShard NO_CULL;
    protected static final DepthTestStateShard NO_DEPTH_TEST;
    protected static final DepthTestStateShard EQUAL_DEPTH_TEST;
    protected static final DepthTestStateShard LEQUAL_DEPTH_TEST;
    protected static final WriteMaskStateShard COLOR_DEPTH_WRITE;
    protected static final WriteMaskStateShard COLOR_WRITE;
    protected static final WriteMaskStateShard DEPTH_WRITE;
    protected static final LayeringStateShard NO_LAYERING;
    protected static final LayeringStateShard POLYGON_OFFSET_LAYERING;
    protected static final LayeringStateShard VIEW_OFFSET_Z_LAYERING;
    protected static final FogStateShard NO_FOG;
    protected static final FogStateShard FOG;
    protected static final FogStateShard BLACK_FOG;
    protected static final OutputStateShard MAIN_TARGET;
    protected static final OutputStateShard OUTLINE_TARGET;
    protected static final OutputStateShard TRANSLUCENT_TARGET;
    protected static final OutputStateShard PARTICLES_TARGET;
    protected static final OutputStateShard WEATHER_TARGET;
    protected static final OutputStateShard CLOUDS_TARGET;
    protected static final LineStateShard DEFAULT_LINE;

    public RenderStateShard(String string, Runnable runnable, Runnable runnable2) {
        this.name = string;
        this.setupState = runnable;
        this.clearState = runnable2;
    }

    public void setupRenderState() {
        this.setupState.run();
    }

    public void clearRenderState() {
        this.clearState.run();
    }

    public boolean equals(@Nullable Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            RenderStateShard renderStateShard = (RenderStateShard)object;
            return this.name.equals(renderStateShard.name);
        } else {
            return false;
        }
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public String toString() {
        return this.name;
    }

    private static void setupGlintTexturing(float f) {
        RenderSystem.matrixMode(5890);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        long l = Util.getMillis() * 8L;
        float g = (float)(l % 110000L) / 110000.0F;
        float h = (float)(l % 30000L) / 30000.0F;
        RenderSystem.translatef(-g, h, 0.0F);
        RenderSystem.rotatef(10.0F, 0.0F, 0.0F, 1.0F);
        RenderSystem.scalef(f, f, f);
        RenderSystem.matrixMode(5888);
    }

    static {
        BLOCK_SHEET_MIPPED = new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, true);
        BLOCK_SHEET = new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, false);
        NO_TEXTURE = new TextureStateShard();
        DEFAULT_TEXTURING = new TexturingStateShard("default_texturing", () -> {
        }, () -> {
        });
        OUTLINE_TEXTURING = new TexturingStateShard("outline_texturing", () -> {
            RenderSystem.setupOutline();
        }, () -> {
            RenderSystem.teardownOutline();
        });
        GLINT_TEXTURING = new TexturingStateShard("glint_texturing", () -> {
            setupGlintTexturing(8.0F);
        }, () -> {
            RenderSystem.matrixMode(5890);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(5888);
        });
        ENTITY_GLINT_TEXTURING = new TexturingStateShard("entity_glint_texturing", () -> {
            setupGlintTexturing(0.16F);
        }, () -> {
            RenderSystem.matrixMode(5890);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(5888);
        });
        LIGHTMAP = new LightmapStateShard(true);
        NO_LIGHTMAP = new LightmapStateShard(false);
        OVERLAY = new OverlayStateShard(true);
        NO_OVERLAY = new OverlayStateShard(false);
        DIFFUSE_LIGHTING = new DiffuseLightingStateShard(true);
        NO_DIFFUSE_LIGHTING = new DiffuseLightingStateShard(false);
        CULL = new CullStateShard(true);
        NO_CULL = new CullStateShard(false);
        NO_DEPTH_TEST = new DepthTestStateShard("always", 519);
        EQUAL_DEPTH_TEST = new DepthTestStateShard("==", 514);
        LEQUAL_DEPTH_TEST = new DepthTestStateShard("<=", 515);
        COLOR_DEPTH_WRITE = new WriteMaskStateShard(true, true);
        COLOR_WRITE = new WriteMaskStateShard(true, false);
        DEPTH_WRITE = new WriteMaskStateShard(false, true);
        NO_LAYERING = new LayeringStateShard("no_layering", () -> {
        }, () -> {
        });
        POLYGON_OFFSET_LAYERING = new LayeringStateShard("polygon_offset_layering", () -> {
            RenderSystem.polygonOffset(-1.0F, -10.0F);
            RenderSystem.enablePolygonOffset();
        }, () -> {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
        });
        VIEW_OFFSET_Z_LAYERING = new LayeringStateShard("view_offset_z_layering", () -> {
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.99975586F, 0.99975586F, 0.99975586F);
        }, RenderSystem::popMatrix);
        NO_FOG = new FogStateShard("no_fog", () -> {
        }, () -> {
        });
        FOG = new FogStateShard("fog", () -> {
            FogRenderer.levelFogColor();
            RenderSystem.enableFog();
        }, () -> {
            RenderSystem.disableFog();
        });
        BLACK_FOG = new FogStateShard("black_fog", () -> {
            RenderSystem.fog(2918, 0.0F, 0.0F, 0.0F, 1.0F);
            RenderSystem.enableFog();
        }, () -> {
            FogRenderer.levelFogColor();
            RenderSystem.disableFog();
        });
        MAIN_TARGET = new OutputStateShard("main_target", () -> {
        }, () -> {
        });
        OUTLINE_TARGET = new OutputStateShard("outline_target", () -> {
            Minecraft.getInstance().levelRenderer.entityTarget().bindWrite(false);
        }, () -> {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        });
        TRANSLUCENT_TARGET = new OutputStateShard("translucent_target", () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().levelRenderer.getTranslucentTarget().bindWrite(false);
            }

        }, () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }

        });
        PARTICLES_TARGET = new OutputStateShard("particles_target", () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().levelRenderer.getParticlesTarget().bindWrite(false);
            }

        }, () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }

        });
        WEATHER_TARGET = new OutputStateShard("weather_target", () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().levelRenderer.getWeatherTarget().bindWrite(false);
            }

        }, () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }

        });
        CLOUDS_TARGET = new OutputStateShard("clouds_target", () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().levelRenderer.getCloudsTarget().bindWrite(false);
            }

        }, () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }

        });
        DEFAULT_LINE = new LineStateShard(OptionalDouble.of(1.0));
    }

    @Environment(EnvType.CLIENT)
    public static class LineStateShard extends RenderStateShard {
        private final OptionalDouble width;

        public LineStateShard(OptionalDouble optionalDouble) {
            super("line_width", () -> {
                if (!Objects.equals(optionalDouble, OptionalDouble.of(1.0))) {
                    if (optionalDouble.isPresent()) {
                        RenderSystem.lineWidth((float)optionalDouble.getAsDouble());
                    } else {
                        RenderSystem.lineWidth(Math.max(2.5F, (float)Minecraft.getInstance().getWindow().getWidth() / 1920.0F * 2.5F));
                    }
                }

            }, () -> {
                if (!Objects.equals(optionalDouble, OptionalDouble.of(1.0))) {
                    RenderSystem.lineWidth(1.0F);
                }

            });
            this.width = optionalDouble;
        }

        public boolean equals(@Nullable Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                return !super.equals(object) ? false : Objects.equals(this.width, ((LineStateShard)object).width);
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{super.hashCode(), this.width});
        }

        public String toString() {
            return this.name + '[' + (this.width.isPresent() ? this.width.getAsDouble() : "window_scale") + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static class OutputStateShard extends RenderStateShard {
        public OutputStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class FogStateShard extends RenderStateShard {
        public FogStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LayeringStateShard extends RenderStateShard {
        public LayeringStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WriteMaskStateShard extends RenderStateShard {
        private final boolean writeColor;
        private final boolean writeDepth;

        public WriteMaskStateShard(boolean bl, boolean bl2) {
            super("write_mask_state", () -> {
                if (!bl2) {
                    RenderSystem.depthMask(bl2);
                }

                if (!bl) {
                    RenderSystem.colorMask(bl, bl, bl, bl);
                }

            }, () -> {
                if (!bl2) {
                    RenderSystem.depthMask(true);
                }

                if (!bl) {
                    RenderSystem.colorMask(true, true, true, true);
                }

            });
            this.writeColor = bl;
            this.writeDepth = bl2;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                WriteMaskStateShard writeMaskStateShard = (WriteMaskStateShard)object;
                return this.writeColor == writeMaskStateShard.writeColor && this.writeDepth == writeMaskStateShard.writeDepth;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.writeColor, this.writeDepth});
        }

        public String toString() {
            return this.name + "[writeColor=" + this.writeColor + ", writeDepth=" + this.writeDepth + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DepthTestStateShard extends RenderStateShard {
        private final String functionName;
        private final int function;

        public DepthTestStateShard(String string, int i) {
            super("depth_test", () -> {
                if (i != 519) {
                    RenderSystem.enableDepthTest();
                    RenderSystem.depthFunc(i);
                }

            }, () -> {
                if (i != 519) {
                    RenderSystem.disableDepthTest();
                    RenderSystem.depthFunc(515);
                }

            });
            this.functionName = string;
            this.function = i;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                DepthTestStateShard depthTestStateShard = (DepthTestStateShard)object;
                return this.function == depthTestStateShard.function;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Integer.hashCode(this.function);
        }

        public String toString() {
            return this.name + '[' + this.functionName + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static class CullStateShard extends BooleanStateShard {
        public CullStateShard(boolean bl) {
            super("cull", () -> {
                if (!bl) {
                    RenderSystem.disableCull();
                }

            }, () -> {
                if (!bl) {
                    RenderSystem.enableCull();
                }

            }, bl);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DiffuseLightingStateShard extends BooleanStateShard {
        public DiffuseLightingStateShard(boolean bl) {
            super("diffuse_lighting", () -> {
                if (bl) {
                    Lighting.turnBackOn();
                }

            }, () -> {
                if (bl) {
                    Lighting.turnOff();
                }

            }, bl);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class OverlayStateShard extends BooleanStateShard {
        public OverlayStateShard(boolean bl) {
            super("overlay", () -> {
                if (bl) {
                    Minecraft.getInstance().gameRenderer.overlayTexture().setupOverlayColor();
                }

            }, () -> {
                if (bl) {
                    Minecraft.getInstance().gameRenderer.overlayTexture().teardownOverlayColor();
                }

            }, bl);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LightmapStateShard extends BooleanStateShard {
        public LightmapStateShard(boolean bl) {
            super("lightmap", () -> {
                if (bl) {
                    Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
                }

            }, () -> {
                if (bl) {
                    Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
                }

            }, bl);
        }
    }

    @Environment(EnvType.CLIENT)
    static class BooleanStateShard extends RenderStateShard {
        private final boolean enabled;

        public BooleanStateShard(String string, Runnable runnable, Runnable runnable2, boolean bl) {
            super(string, runnable, runnable2);
            this.enabled = bl;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                BooleanStateShard booleanStateShard = (BooleanStateShard)object;
                return this.enabled == booleanStateShard.enabled;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Boolean.hashCode(this.enabled);
        }

        public String toString() {
            return this.name + '[' + this.enabled + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class PortalTexturingStateShard extends TexturingStateShard {
        private final int iteration;

        public PortalTexturingStateShard(int i) {
            super("portal_texturing", () -> {
                RenderSystem.matrixMode(5890);
                RenderSystem.pushMatrix();
                RenderSystem.loadIdentity();
                RenderSystem.translatef(0.5F, 0.5F, 0.0F);
                RenderSystem.scalef(0.5F, 0.5F, 1.0F);
                RenderSystem.translatef(17.0F / (float)i, (2.0F + (float)i / 1.5F) * ((float)(Util.getMillis() % 800000L) / 800000.0F), 0.0F);
                RenderSystem.rotatef(((float)(i * i) * 4321.0F + (float)i * 9.0F) * 2.0F, 0.0F, 0.0F, 1.0F);
                RenderSystem.scalef(4.5F - (float)i / 4.0F, 4.5F - (float)i / 4.0F, 1.0F);
                RenderSystem.mulTextureByProjModelView();
                RenderSystem.matrixMode(5888);
                RenderSystem.setupEndPortalTexGen();
            }, () -> {
                RenderSystem.matrixMode(5890);
                RenderSystem.popMatrix();
                RenderSystem.matrixMode(5888);
                RenderSystem.clearTexGen();
            });
            this.iteration = i;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                PortalTexturingStateShard portalTexturingStateShard = (PortalTexturingStateShard)object;
                return this.iteration == portalTexturingStateShard.iteration;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Integer.hashCode(this.iteration);
        }
    }

    @Environment(EnvType.CLIENT)
    public static final class OffsetTexturingStateShard extends TexturingStateShard {
        private final float uOffset;
        private final float vOffset;

        public OffsetTexturingStateShard(float f, float g) {
            super("offset_texturing", () -> {
                RenderSystem.matrixMode(5890);
                RenderSystem.pushMatrix();
                RenderSystem.loadIdentity();
                RenderSystem.translatef(f, g, 0.0F);
                RenderSystem.matrixMode(5888);
            }, () -> {
                RenderSystem.matrixMode(5890);
                RenderSystem.popMatrix();
                RenderSystem.matrixMode(5888);
            });
            this.uOffset = f;
            this.vOffset = g;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                OffsetTexturingStateShard offsetTexturingStateShard = (OffsetTexturingStateShard)object;
                return Float.compare(offsetTexturingStateShard.uOffset, this.uOffset) == 0 && Float.compare(offsetTexturingStateShard.vOffset, this.vOffset) == 0;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{this.uOffset, this.vOffset});
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TexturingStateShard extends RenderStateShard {
        public TexturingStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TextureStateShard extends RenderStateShard {
        private final Optional<ResourceLocation> texture;
        private final boolean blur;
        private final boolean mipmap;

        public TextureStateShard(ResourceLocation resourceLocation, boolean bl, boolean bl2) {
            super("texture", () -> {
                RenderSystem.enableTexture();
                TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                textureManager.bind(resourceLocation);
                textureManager.getTexture(resourceLocation).setFilter(bl, bl2);
            }, () -> {
            });
            this.texture = Optional.of(resourceLocation);
            this.blur = bl;
            this.mipmap = bl2;
        }

        public TextureStateShard() {
            super("texture", () -> {
                RenderSystem.disableTexture();
            }, () -> {
                RenderSystem.enableTexture();
            });
            this.texture = Optional.empty();
            this.blur = false;
            this.mipmap = false;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                TextureStateShard textureStateShard = (TextureStateShard)object;
                return this.texture.equals(textureStateShard.texture) && this.blur == textureStateShard.blur && this.mipmap == textureStateShard.mipmap;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return this.texture.hashCode();
        }

        public String toString() {
            return this.name + '[' + this.texture + "(blur=" + this.blur + ", mipmap=" + this.mipmap + ")]";
        }

        protected Optional<ResourceLocation> texture() {
            return this.texture;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ShadeModelStateShard extends RenderStateShard {
        private final boolean smooth;

        public ShadeModelStateShard(boolean bl) {
            super("shade_model", () -> {
                RenderSystem.shadeModel(bl ? 7425 : 7424);
            }, () -> {
                RenderSystem.shadeModel(7424);
            });
            this.smooth = bl;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                ShadeModelStateShard shadeModelStateShard = (ShadeModelStateShard)object;
                return this.smooth == shadeModelStateShard.smooth;
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Boolean.hashCode(this.smooth);
        }

        public String toString() {
            return this.name + '[' + (this.smooth ? "smooth" : "flat") + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static class AlphaStateShard extends RenderStateShard {
        private final float cutoff;

        public AlphaStateShard(float f) {
            super("alpha", () -> {
                if (f > 0.0F) {
                    RenderSystem.enableAlphaTest();
                    RenderSystem.alphaFunc(516, f);
                } else {
                    RenderSystem.disableAlphaTest();
                }

            }, () -> {
                RenderSystem.disableAlphaTest();
                RenderSystem.defaultAlphaFunc();
            });
            this.cutoff = f;
        }

        public boolean equals(@Nullable Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                if (!super.equals(object)) {
                    return false;
                } else {
                    return this.cutoff == ((AlphaStateShard)object).cutoff;
                }
            } else {
                return false;
            }
        }

        public int hashCode() {
            return Objects.hash(new Object[]{super.hashCode(), this.cutoff});
        }

        public String toString() {
            return this.name + '[' + this.cutoff + ']';
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TransparencyStateShard extends RenderStateShard {
        public TransparencyStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }
}

