package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public abstract class RenderStateShard {
    private static final float VIEW_SCALE_Z_EPSILON = 0.99975586F;
    public static final double MAX_ENCHANTMENT_GLINT_SPEED_MILLIS = 8.0;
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
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    protected static final TransparencyStateShard GLINT_TRANSPARENCY = new TransparencyStateShard("glint_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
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
    protected static final ShaderStateShard NO_SHADER = new ShaderStateShard();
    protected static final ShaderStateShard POSITION_COLOR_LIGHTMAP_SHADER = new ShaderStateShard(GameRenderer::getPositionColorLightmapShader);
    protected static final ShaderStateShard POSITION_SHADER = new ShaderStateShard(GameRenderer::getPositionShader);
    protected static final ShaderStateShard POSITION_COLOR_TEX_SHADER = new ShaderStateShard(GameRenderer::getPositionColorTexShader);
    protected static final ShaderStateShard POSITION_TEX_SHADER = new ShaderStateShard(GameRenderer::getPositionTexShader);
    protected static final ShaderStateShard POSITION_COLOR_TEX_LIGHTMAP_SHADER = new ShaderStateShard(GameRenderer::getPositionColorTexLightmapShader);
    protected static final ShaderStateShard POSITION_COLOR_SHADER = new ShaderStateShard(GameRenderer::getPositionColorShader);
    protected static final ShaderStateShard RENDERTYPE_SOLID_SHADER = new ShaderStateShard(GameRenderer::getRendertypeSolidShader);
    protected static final ShaderStateShard RENDERTYPE_CUTOUT_MIPPED_SHADER = new ShaderStateShard(GameRenderer::getRendertypeCutoutMippedShader);
    protected static final ShaderStateShard RENDERTYPE_CUTOUT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeCutoutShader);
    protected static final ShaderStateShard RENDERTYPE_TRANSLUCENT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTranslucentShader);
    protected static final ShaderStateShard RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTranslucentMovingBlockShader);
    protected static final ShaderStateShard RENDERTYPE_TRANSLUCENT_NO_CRUMBLING_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTranslucentNoCrumblingShader);
    protected static final ShaderStateShard RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeArmorCutoutNoCullShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SOLID_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntitySolidShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityCutoutShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityCutoutNoCullShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityCutoutNoCullZOffsetShader);
    protected static final ShaderStateShard RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeItemEntityTranslucentCullShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityTranslucentCullShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityTranslucentShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityTranslucentEmissiveShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntitySmoothCutoutShader);
    protected static final ShaderStateShard RENDERTYPE_BEACON_BEAM_SHADER = new ShaderStateShard(GameRenderer::getRendertypeBeaconBeamShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_DECAL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityDecalShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_NO_OUTLINE_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityNoOutlineShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_SHADOW_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityShadowShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_ALPHA_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityAlphaShader);
    protected static final ShaderStateShard RENDERTYPE_EYES_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEyesShader);
    protected static final ShaderStateShard RENDERTYPE_ENERGY_SWIRL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEnergySwirlShader);
    protected static final ShaderStateShard RENDERTYPE_LEASH_SHADER = new ShaderStateShard(GameRenderer::getRendertypeLeashShader);
    protected static final ShaderStateShard RENDERTYPE_WATER_MASK_SHADER = new ShaderStateShard(GameRenderer::getRendertypeWaterMaskShader);
    protected static final ShaderStateShard RENDERTYPE_OUTLINE_SHADER = new ShaderStateShard(GameRenderer::getRendertypeOutlineShader);
    protected static final ShaderStateShard RENDERTYPE_ARMOR_GLINT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeArmorGlintShader);
    protected static final ShaderStateShard RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeArmorEntityGlintShader);
    protected static final ShaderStateShard RENDERTYPE_GLINT_TRANSLUCENT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGlintTranslucentShader);
    protected static final ShaderStateShard RENDERTYPE_GLINT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGlintShader);
    protected static final ShaderStateShard RENDERTYPE_GLINT_DIRECT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGlintDirectShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_GLINT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityGlintShader);
    protected static final ShaderStateShard RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEntityGlintDirectShader);
    protected static final ShaderStateShard RENDERTYPE_CRUMBLING_SHADER = new ShaderStateShard(GameRenderer::getRendertypeCrumblingShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextBackgroundShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextIntensityShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_SEE_THROUGH_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextSeeThroughShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextBackgroundSeeThroughShader);
    protected static final ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTextIntensitySeeThroughShader);
    protected static final ShaderStateShard RENDERTYPE_LIGHTNING_SHADER = new ShaderStateShard(GameRenderer::getRendertypeLightningShader);
    protected static final ShaderStateShard RENDERTYPE_TRIPWIRE_SHADER = new ShaderStateShard(GameRenderer::getRendertypeTripwireShader);
    protected static final ShaderStateShard RENDERTYPE_END_PORTAL_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEndPortalShader);
    protected static final ShaderStateShard RENDERTYPE_END_GATEWAY_SHADER = new ShaderStateShard(GameRenderer::getRendertypeEndGatewayShader);
    protected static final ShaderStateShard RENDERTYPE_LINES_SHADER = new ShaderStateShard(GameRenderer::getRendertypeLinesShader);
    protected static final ShaderStateShard RENDERTYPE_GUI_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGuiShader);
    protected static final ShaderStateShard RENDERTYPE_GUI_OVERLAY_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGuiOverlayShader);
    protected static final ShaderStateShard RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGuiTextHighlightShader);
    protected static final ShaderStateShard RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER = new ShaderStateShard(GameRenderer::getRendertypeGuiGhostRecipeOverlayShader);
    protected static final TextureStateShard BLOCK_SHEET_MIPPED;
    protected static final TextureStateShard BLOCK_SHEET;
    protected static final EmptyTextureStateShard NO_TEXTURE;
    protected static final TexturingStateShard DEFAULT_TEXTURING;
    protected static final TexturingStateShard GLINT_TEXTURING;
    protected static final TexturingStateShard ENTITY_GLINT_TEXTURING;
    protected static final LightmapStateShard LIGHTMAP;
    protected static final LightmapStateShard NO_LIGHTMAP;
    protected static final OverlayStateShard OVERLAY;
    protected static final OverlayStateShard NO_OVERLAY;
    protected static final CullStateShard CULL;
    protected static final CullStateShard NO_CULL;
    protected static final DepthTestStateShard NO_DEPTH_TEST;
    protected static final DepthTestStateShard EQUAL_DEPTH_TEST;
    protected static final DepthTestStateShard LEQUAL_DEPTH_TEST;
    protected static final DepthTestStateShard GREATER_DEPTH_TEST;
    protected static final WriteMaskStateShard COLOR_DEPTH_WRITE;
    protected static final WriteMaskStateShard COLOR_WRITE;
    protected static final WriteMaskStateShard DEPTH_WRITE;
    protected static final LayeringStateShard NO_LAYERING;
    protected static final LayeringStateShard POLYGON_OFFSET_LAYERING;
    protected static final LayeringStateShard VIEW_OFFSET_Z_LAYERING;
    protected static final OutputStateShard MAIN_TARGET;
    protected static final OutputStateShard OUTLINE_TARGET;
    protected static final OutputStateShard TRANSLUCENT_TARGET;
    protected static final OutputStateShard PARTICLES_TARGET;
    protected static final OutputStateShard WEATHER_TARGET;
    protected static final OutputStateShard CLOUDS_TARGET;
    protected static final OutputStateShard ITEM_ENTITY_TARGET;
    protected static final LineStateShard DEFAULT_LINE;
    protected static final ColorLogicStateShard NO_COLOR_LOGIC;
    protected static final ColorLogicStateShard OR_REVERSE_COLOR_LOGIC;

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

    public String toString() {
        return this.name;
    }

    private static void setupGlintTexturing(float f) {
        long l = (long)((double)Util.getMillis() * (Double)Minecraft.getInstance().options.glintSpeed().get() * 8.0);
        float g = (float)(l % 110000L) / 110000.0F;
        float h = (float)(l % 30000L) / 30000.0F;
        Matrix4f matrix4f = (new Matrix4f()).translation(-g, h, 0.0F);
        matrix4f.rotateZ(0.17453292F).scale(f);
        RenderSystem.setTextureMatrix(matrix4f);
    }

    static {
        BLOCK_SHEET_MIPPED = new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, true);
        BLOCK_SHEET = new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, false);
        NO_TEXTURE = new EmptyTextureStateShard();
        DEFAULT_TEXTURING = new TexturingStateShard("default_texturing", () -> {
        }, () -> {
        });
        GLINT_TEXTURING = new TexturingStateShard("glint_texturing", () -> {
            setupGlintTexturing(8.0F);
        }, () -> {
            RenderSystem.resetTextureMatrix();
        });
        ENTITY_GLINT_TEXTURING = new TexturingStateShard("entity_glint_texturing", () -> {
            setupGlintTexturing(0.16F);
        }, () -> {
            RenderSystem.resetTextureMatrix();
        });
        LIGHTMAP = new LightmapStateShard(true);
        NO_LIGHTMAP = new LightmapStateShard(false);
        OVERLAY = new OverlayStateShard(true);
        NO_OVERLAY = new OverlayStateShard(false);
        CULL = new CullStateShard(true);
        NO_CULL = new CullStateShard(false);
        NO_DEPTH_TEST = new DepthTestStateShard("always", 519);
        EQUAL_DEPTH_TEST = new DepthTestStateShard("==", 514);
        LEQUAL_DEPTH_TEST = new DepthTestStateShard("<=", 515);
        GREATER_DEPTH_TEST = new DepthTestStateShard(">", 516);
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
            PoseStack poseStack = RenderSystem.getModelViewStack();
            poseStack.pushPose();
            poseStack.scale(0.99975586F, 0.99975586F, 0.99975586F);
            RenderSystem.applyModelViewMatrix();
        }, () -> {
            PoseStack poseStack = RenderSystem.getModelViewStack();
            poseStack.popPose();
            RenderSystem.applyModelViewMatrix();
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
        ITEM_ENTITY_TARGET = new OutputStateShard("item_entity_target", () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().levelRenderer.getItemEntityTarget().bindWrite(false);
            }

        }, () -> {
            if (Minecraft.useShaderTransparency()) {
                Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            }

        });
        DEFAULT_LINE = new LineStateShard(OptionalDouble.of(1.0));
        NO_COLOR_LOGIC = new ColorLogicStateShard("no_color_logic", () -> {
            RenderSystem.disableColorLogicOp();
        }, () -> {
        });
        OR_REVERSE_COLOR_LOGIC = new ColorLogicStateShard("or_reverse", () -> {
            RenderSystem.enableColorLogicOp();
            RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        }, () -> {
            RenderSystem.disableColorLogicOp();
        });
    }

    @Environment(EnvType.CLIENT)
    protected static class TransparencyStateShard extends RenderStateShard {
        public TransparencyStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class ShaderStateShard extends RenderStateShard {
        private final Optional<Supplier<ShaderInstance>> shader;

        public ShaderStateShard(Supplier<ShaderInstance> supplier) {
            super("shader", () -> {
                RenderSystem.setShader(supplier);
            }, () -> {
            });
            this.shader = Optional.of(supplier);
        }

        public ShaderStateShard() {
            super("shader", () -> {
                RenderSystem.setShader(() -> {
                    return null;
                });
            }, () -> {
            });
            this.shader = Optional.empty();
        }

        public String toString() {
            return this.name + "[" + this.shader + "]";
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class TextureStateShard extends EmptyTextureStateShard {
        private final Optional<ResourceLocation> texture;
        private final boolean blur;
        private final boolean mipmap;

        public TextureStateShard(ResourceLocation resourceLocation, boolean bl, boolean bl2) {
            super(() -> {
                TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                textureManager.getTexture(resourceLocation).setFilter(bl, bl2);
                RenderSystem.setShaderTexture(0, resourceLocation);
            }, () -> {
            });
            this.texture = Optional.of(resourceLocation);
            this.blur = bl;
            this.mipmap = bl2;
        }

        public String toString() {
            return this.name + "[" + this.texture + "(blur=" + this.blur + ", mipmap=" + this.mipmap + ")]";
        }

        protected Optional<ResourceLocation> cutoutTexture() {
            return this.texture;
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class EmptyTextureStateShard extends RenderStateShard {
        public EmptyTextureStateShard(Runnable runnable, Runnable runnable2) {
            super("texture", runnable, runnable2);
        }

        EmptyTextureStateShard() {
            super("texture", () -> {
            }, () -> {
            });
        }

        protected Optional<ResourceLocation> cutoutTexture() {
            return Optional.empty();
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class TexturingStateShard extends RenderStateShard {
        public TexturingStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class LightmapStateShard extends BooleanStateShard {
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
    protected static class OverlayStateShard extends BooleanStateShard {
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
    protected static class CullStateShard extends BooleanStateShard {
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
    protected static class DepthTestStateShard extends RenderStateShard {
        private final String functionName;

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
        }

        public String toString() {
            return this.name + "[" + this.functionName + "]";
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class WriteMaskStateShard extends RenderStateShard {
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

        public String toString() {
            return this.name + "[writeColor=" + this.writeColor + ", writeDepth=" + this.writeDepth + "]";
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class LayeringStateShard extends RenderStateShard {
        public LayeringStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class OutputStateShard extends RenderStateShard {
        public OutputStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class LineStateShard extends RenderStateShard {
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

        public String toString() {
            String var10000 = this.name;
            return var10000 + "[" + (this.width.isPresent() ? this.width.getAsDouble() : "window_scale") + "]";
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class ColorLogicStateShard extends RenderStateShard {
        public ColorLogicStateShard(String string, Runnable runnable, Runnable runnable2) {
            super(string, runnable, runnable2);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class BooleanStateShard extends RenderStateShard {
        private final boolean enabled;

        public BooleanStateShard(String string, Runnable runnable, Runnable runnable2, boolean bl) {
            super(string, runnable, runnable2);
            this.enabled = bl;
        }

        public String toString() {
            return this.name + "[" + this.enabled + "]";
        }
    }

    @Environment(EnvType.CLIENT)
    protected static final class OffsetTexturingStateShard extends TexturingStateShard {
        public OffsetTexturingStateShard(float f, float g) {
            super("offset_texturing", () -> {
                RenderSystem.setTextureMatrix((new Matrix4f()).translation(f, g, 0.0F));
            }, () -> {
                RenderSystem.resetTextureMatrix();
            });
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class MultiTextureStateShard extends EmptyTextureStateShard {
        private final Optional<ResourceLocation> cutoutTexture;

        MultiTextureStateShard(ImmutableList<Triple<ResourceLocation, Boolean, Boolean>> immutableList) {
            super(() -> {
                int i = 0;
                UnmodifiableIterator var2 = immutableList.iterator();

                while(var2.hasNext()) {
                    Triple<ResourceLocation, Boolean, Boolean> triple = (Triple)var2.next();
                    TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                    textureManager.getTexture((ResourceLocation)triple.getLeft()).setFilter((Boolean)triple.getMiddle(), (Boolean)triple.getRight());
                    RenderSystem.setShaderTexture(i++, (ResourceLocation)triple.getLeft());
                }

            }, () -> {
            });
            this.cutoutTexture = immutableList.stream().findFirst().map(Triple::getLeft);
        }

        protected Optional<ResourceLocation> cutoutTexture() {
            return this.cutoutTexture;
        }

        public static Builder builder() {
            return new Builder();
        }

        @Environment(EnvType.CLIENT)
        public static final class Builder {
            private final ImmutableList.Builder<Triple<ResourceLocation, Boolean, Boolean>> builder = new ImmutableList.Builder();

            public Builder add(ResourceLocation resourceLocation, boolean bl, boolean bl2) {
                this.builder.add((Object)Triple.of(resourceLocation, bl, bl2));
                return this;
            }

            public MultiTextureStateShard build() {
                return new MultiTextureStateShard(this.builder.build());
            }
        }
    }
}

