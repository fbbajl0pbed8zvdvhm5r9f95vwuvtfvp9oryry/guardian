package net.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.ChatVisiblity;

@Environment(EnvType.CLIENT)
public abstract class Option {
    public static final ProgressOption BIOME_BLEND_RADIUS = new ProgressOption("options.biomeBlendRadius", 0.0, 7.0, 1.0F, (options) -> {
        return (double)options.biomeBlendRadius;
    }, (options, double_) -> {
        options.biomeBlendRadius = Mth.clamp((int)double_, 0, 7);
        Minecraft.getInstance().levelRenderer.allChanged();
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        MutableComponent mutableComponent = progressOption.createCaption();
        int i = (int)d * 2 + 1;
        return mutableComponent.append((Component)(new TranslatableComponent("options.biomeBlendRadius." + i)));
    });
    public static final ProgressOption CHAT_HEIGHT_FOCUSED = new ProgressOption("options.chat.height.focused", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatHeightFocused;
    }, (options, double_) -> {
        options.chatHeightFocused = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        return progressOption.createCaption().append(ChatComponent.getHeight(d) + "px");
    });
    public static final ProgressOption CHAT_HEIGHT_UNFOCUSED = new ProgressOption("options.chat.height.unfocused", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatHeightUnfocused;
    }, (options, double_) -> {
        options.chatHeightUnfocused = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        return progressOption.createCaption().append(ChatComponent.getHeight(d) + "px");
    });
    public static final ProgressOption CHAT_OPACITY = new ProgressOption("options.chat.opacity", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatOpacity;
    }, (options, double_) -> {
        options.chatOpacity = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        return progressOption.createCaption().append((int)(d * 90.0 + 10.0) + "%");
    });
    public static final ProgressOption CHAT_SCALE = new ProgressOption("options.chat.scale", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatScale;
    }, (options, double_) -> {
        options.chatScale = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        MutableComponent mutableComponent = progressOption.createCaption();
        return d == 0.0 ? mutableComponent.append(CommonComponents.OPTION_OFF) : mutableComponent.append((int)(d * 100.0) + "%");
    });
    public static final ProgressOption CHAT_WIDTH = new ProgressOption("options.chat.width", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatWidth;
    }, (options, double_) -> {
        options.chatWidth = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        return progressOption.createCaption().append(ChatComponent.getWidth(d) + "px");
    });
    public static final ProgressOption CHAT_LINE_SPACING = new ProgressOption("options.chat.line_spacing", 0.0, 1.0, 0.0F, (options) -> {
        return options.chatLineSpacing;
    }, (options, double_) -> {
        options.chatLineSpacing = double_;
    }, (options, progressOption) -> {
        return progressOption.createCaption().append((int)(progressOption.toPct(progressOption.get(options)) * 100.0) + "%");
    });
    public static final ProgressOption CHAT_DELAY = new ProgressOption("options.chat.delay_instant", 0.0, 6.0, 0.1F, (options) -> {
        return options.chatDelay;
    }, (options, double_) -> {
        options.chatDelay = double_;
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        return d <= 0.0 ? new TranslatableComponent("options.chat.delay_none") : new TranslatableComponent("options.chat.delay", new Object[]{String.format("%.1f", d)});
    });
    public static final ProgressOption FOV = new ProgressOption("options.fov", 30.0, 110.0, 1.0F, (options) -> {
        return options.fov;
    }, (options, double_) -> {
        options.fov = double_;
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        MutableComponent mutableComponent = progressOption.createCaption();
        if (d == 70.0) {
            return mutableComponent.append((Component)(new TranslatableComponent("options.fov.min")));
        } else {
            return d == progressOption.getMaxValue() ? mutableComponent.append((Component)(new TranslatableComponent("options.fov.max"))) : mutableComponent.append(Integer.toString((int)d));
        }
    });
    public static final ProgressOption FRAMERATE_LIMIT = new ProgressOption("options.framerateLimit", 10.0, 260.0, 10.0F, (options) -> {
        return (double)options.framerateLimit;
    }, (options, double_) -> {
        options.framerateLimit = (int)double_;
        Minecraft.getInstance().getWindow().setFramerateLimit(options.framerateLimit);
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        MutableComponent mutableComponent = progressOption.createCaption();
        return d == progressOption.getMaxValue() ? mutableComponent.append((Component)(new TranslatableComponent("options.framerateLimit.max"))) : mutableComponent.append((Component)(new TranslatableComponent("options.framerate", new Object[]{(int)d})));
    });
    public static final ProgressOption GAMMA = new ProgressOption("options.gamma", 0.0, 1.0, 0.0F, (options) -> {
        return options.gamma;
    }, (options, double_) -> {
        options.gamma = double_;
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        MutableComponent mutableComponent = progressOption.createCaption();
        if (d == 0.0) {
            return mutableComponent.append((Component)(new TranslatableComponent("options.gamma.min")));
        } else {
            return d == 1.0 ? mutableComponent.append((Component)(new TranslatableComponent("options.gamma.max"))) : mutableComponent.append("+" + (int)(d * 100.0) + "%");
        }
    });
    public static final ProgressOption MIPMAP_LEVELS = new ProgressOption("options.mipmapLevels", 0.0, 4.0, 1.0F, (options) -> {
        return (double)options.mipmapLevels;
    }, (options, double_) -> {
        options.mipmapLevels = (int)double_;
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        MutableComponent mutableComponent = progressOption.createCaption();
        return d == 0.0 ? mutableComponent.append(CommonComponents.OPTION_OFF) : mutableComponent.append(Integer.toString((int)d));
    });
    public static final ProgressOption MOUSE_WHEEL_SENSITIVITY = new LogaritmicProgressOption("options.mouseWheelSensitivity", 0.01, 10.0, 0.01F, (options) -> {
        return options.mouseWheelSensitivity;
    }, (options, double_) -> {
        options.mouseWheelSensitivity = double_;
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        return progressOption.createCaption().append(String.format("%.2f", progressOption.toValue(d)));
    });
    public static final BooleanOption RAW_MOUSE_INPUT = new BooleanOption("options.rawMouseInput", (options) -> {
        return options.rawMouseInput;
    }, (options, boolean_) -> {
        options.rawMouseInput = boolean_;
        Window window = Minecraft.getInstance().getWindow();
        if (window != null) {
            window.updateRawMouseInput(boolean_);
        }

    });
    public static final ProgressOption RENDER_DISTANCE = new ProgressOption("options.renderDistance", 2.0, 16.0, 1.0F, (options) -> {
        return (double)options.renderDistance;
    }, (options, double_) -> {
        options.renderDistance = (int)double_;
        Minecraft.getInstance().levelRenderer.needsUpdate();
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        return progressOption.createCaption().append((Component)(new TranslatableComponent("options.chunks", new Object[]{(int)d})));
    });
    public static final ProgressOption ENTITY_DISTANCE_SCALING = new ProgressOption("options.entityDistanceScaling", 0.5, 5.0, 0.25F, (options) -> {
        return (double)options.entityDistanceScaling;
    }, (options, double_) -> {
        options.entityDistanceScaling = (float)double_;
    }, (options, progressOption) -> {
        double d = progressOption.get(options);
        return progressOption.createCaption().append((Component)(new TranslatableComponent("options.entityDistancePercent", new Object[]{(int)(d * 100.0)})));
    });
    public static final ProgressOption SENSITIVITY = new ProgressOption("options.sensitivity", 0.0, 1.0, 0.0F, (options) -> {
        return options.sensitivity;
    }, (options, double_) -> {
        options.sensitivity = double_;
    }, (options, progressOption) -> {
        double d = progressOption.toPct(progressOption.get(options));
        MutableComponent mutableComponent = progressOption.createCaption();
        if (d == 0.0) {
            return mutableComponent.append((Component)(new TranslatableComponent("options.sensitivity.min")));
        } else {
            return d == 1.0 ? mutableComponent.append((Component)(new TranslatableComponent("options.sensitivity.max"))) : mutableComponent.append((int)(d * 200.0) + "%");
        }
    });
    public static final ProgressOption TEXT_BACKGROUND_OPACITY = new ProgressOption("options.accessibility.text_background_opacity", 0.0, 1.0, 0.0F, (options) -> {
        return options.textBackgroundOpacity;
    }, (options, double_) -> {
        options.textBackgroundOpacity = double_;
        Minecraft.getInstance().gui.getChat().rescaleChat();
    }, (options, progressOption) -> {
        return progressOption.createCaption().append((int)(progressOption.toPct(progressOption.get(options)) * 100.0) + "%");
    });
    public static final CycleOption AMBIENT_OCCLUSION = new CycleOption("options.ao", (options, integer) -> {
        options.ambientOcclusion = AmbientOcclusionStatus.byId(options.ambientOcclusion.getId() + integer);
        Minecraft.getInstance().levelRenderer.allChanged();
    }, (options, cycleOption) -> {
        return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.ambientOcclusion.getKey())));
    });
    public static final CycleOption ATTACK_INDICATOR = new CycleOption("options.attackIndicator", (options, integer) -> {
        options.attackIndicator = AttackIndicatorStatus.byId(options.attackIndicator.getId() + integer);
    }, (options, cycleOption) -> {
        return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.attackIndicator.getKey())));
    });
    public static final CycleOption CHAT_VISIBILITY = new CycleOption("options.chat.visibility", (options, integer) -> {
        options.chatVisibility = ChatVisiblity.byId((options.chatVisibility.getId() + integer) % 3);
    }, (options, cycleOption) -> {
        return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.chatVisibility.getKey())));
    });
    private static final Component GRAPHICS_TOOLTIP_FAST = new TranslatableComponent("options.graphics.fast.tooltip");
    private static final Component GRAPHICS_TOOLTIP_FABULOUS;
    private static final Component GRAPHICS_TOOLTIP_FANCY;
    public static final CycleOption GRAPHICS;
    public static final CycleOption GUI_SCALE;
    public static final CycleOption MAIN_HAND;
    public static final CycleOption NARRATOR;
    public static final CycleOption PARTICLES;
    public static final CycleOption RENDER_CLOUDS;
    public static final CycleOption TEXT_BACKGROUND;
    public static final BooleanOption AUTO_JUMP;
    public static final BooleanOption AUTO_SUGGESTIONS;
    public static final BooleanOption CHAT_COLOR;
    public static final BooleanOption CHAT_LINKS;
    public static final BooleanOption CHAT_LINKS_PROMPT;
    public static final BooleanOption DISCRETE_MOUSE_SCROLL;
    public static final BooleanOption ENABLE_VSYNC;
    public static final BooleanOption ENTITY_SHADOWS;
    public static final BooleanOption FORCE_UNICODE_FONT;
    public static final BooleanOption INVERT_MOUSE;
    public static final BooleanOption REALMS_NOTIFICATIONS;
    public static final BooleanOption REDUCED_DEBUG_INFO;
    public static final BooleanOption SHOW_SUBTITLES;
    public static final BooleanOption SNOOPER_ENABLED;
    public static final CycleOption TOGGLE_CROUCH;
    public static final CycleOption TOGGLE_SPRINT;
    public static final BooleanOption TOUCHSCREEN;
    public static final BooleanOption USE_FULLSCREEN;
    public static final BooleanOption VIEW_BOBBING;
    private final String captionId;
    private Optional<List<FormattedText>> toolTip;

    public Option(String string) {
        this.captionId = string;
        this.toolTip = Optional.empty();
    }

    public abstract AbstractWidget createButton(Options var1, int var2, int var3, int var4);

    public MutableComponent createCaption() {
        return (new TranslatableComponent(this.captionId)).append(": ");
    }

    public void setTooltip(List<FormattedText> list) {
        this.toolTip = Optional.of(list);
    }

    public Optional<List<FormattedText>> getTooltip() {
        return this.toolTip;
    }

    static {
        GRAPHICS_TOOLTIP_FABULOUS = new TranslatableComponent("options.graphics.fabulous.tooltip", new Object[]{(new TranslatableComponent("options.graphics.fabulous")).withStyle(ChatFormatting.ITALIC)});
        GRAPHICS_TOOLTIP_FANCY = new TranslatableComponent("options.graphics.fancy.tooltip");
        GRAPHICS = new CycleOption("options.graphics", (options, integer) -> {
            Minecraft minecraft = Minecraft.getInstance();
            GpuWarnlistManager gpuWarnlistManager = minecraft.getGpuWarnlistManager();
            if (options.graphicsMode == GraphicsStatus.FANCY && gpuWarnlistManager.willShowWarning()) {
                gpuWarnlistManager.showWarning();
            } else {
                options.graphicsMode = options.graphicsMode.cycleNext();
                if (options.graphicsMode == GraphicsStatus.FABULOUS && (!GlStateManager.supportsFramebufferBlit() || gpuWarnlistManager.isSkippingFabulous())) {
                    options.graphicsMode = GraphicsStatus.FAST;
                }

                minecraft.levelRenderer.allChanged();
            }
        }, (options, cycleOption) -> {
            switch (options.graphicsMode) {
                case FAST:
                    cycleOption.setTooltip(Minecraft.getInstance().font.split(GRAPHICS_TOOLTIP_FAST, 200));
                    break;
                case FANCY:
                    cycleOption.setTooltip(Minecraft.getInstance().font.split(GRAPHICS_TOOLTIP_FANCY, 200));
                    break;
                case FABULOUS:
                    cycleOption.setTooltip(Minecraft.getInstance().font.split(GRAPHICS_TOOLTIP_FABULOUS, 200));
            }

            TranslatableComponent translatableComponent = new TranslatableComponent(options.graphicsMode.getKey());
            return options.graphicsMode == GraphicsStatus.FABULOUS ? cycleOption.createCaption().append((Component)(new TextComponent("")).append(translatableComponent).withStyle(ChatFormatting.ITALIC)) : cycleOption.createCaption().append((Component)translatableComponent);
        });
        GUI_SCALE = new CycleOption("options.guiScale", (options, integer) -> {
            options.guiScale = Integer.remainderUnsigned(options.guiScale + integer, Minecraft.getInstance().getWindow().calculateScale(0, Minecraft.getInstance().isEnforceUnicode()) + 1);
        }, (options, cycleOption) -> {
            MutableComponent mutableComponent = cycleOption.createCaption();
            return options.guiScale == 0 ? mutableComponent.append((Component)(new TranslatableComponent("options.guiScale.auto"))) : mutableComponent.append(Integer.toString(options.guiScale));
        });
        MAIN_HAND = new CycleOption("options.mainHand", (options, integer) -> {
            options.mainHand = options.mainHand.getOpposite();
        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append(options.mainHand.getName());
        });
        NARRATOR = new CycleOption("options.narrator", (options, integer) -> {
            if (NarratorChatListener.INSTANCE.isActive()) {
                options.narratorStatus = NarratorStatus.byId(options.narratorStatus.getId() + integer);
            } else {
                options.narratorStatus = NarratorStatus.OFF;
            }

            NarratorChatListener.INSTANCE.updateNarratorStatus(options.narratorStatus);
        }, (options, cycleOption) -> {
            return NarratorChatListener.INSTANCE.isActive() ? cycleOption.createCaption().append(options.narratorStatus.getName()) : cycleOption.createCaption().append((Component)(new TranslatableComponent("options.narrator.notavailable")));
        });
        PARTICLES = new CycleOption("options.particles", (options, integer) -> {
            options.particles = ParticleStatus.byId(options.particles.getId() + integer);
        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.particles.getKey())));
        });
        RENDER_CLOUDS = new CycleOption("options.renderClouds", (options, integer) -> {
            options.renderClouds = CloudStatus.byId(options.renderClouds.getId() + integer);
            if (Minecraft.useShaderTransparency()) {
                RenderTarget renderTarget = Minecraft.getInstance().levelRenderer.getCloudsTarget();
                if (renderTarget != null) {
                    renderTarget.clear(Minecraft.ON_OSX);
                }
            }

        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.renderClouds.getKey())));
        });
        TEXT_BACKGROUND = new CycleOption("options.accessibility.text_background", (options, integer) -> {
            options.backgroundForChatOnly = !options.backgroundForChatOnly;
        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.backgroundForChatOnly ? "options.accessibility.text_background.chat" : "options.accessibility.text_background.everywhere")));
        });
        AUTO_JUMP = new BooleanOption("options.autoJump", (options) -> {
            return options.autoJump;
        }, (options, boolean_) -> {
            options.autoJump = boolean_;
        });
        AUTO_SUGGESTIONS = new BooleanOption("options.autoSuggestCommands", (options) -> {
            return options.autoSuggestions;
        }, (options, boolean_) -> {
            options.autoSuggestions = boolean_;
        });
        CHAT_COLOR = new BooleanOption("options.chat.color", (options) -> {
            return options.chatColors;
        }, (options, boolean_) -> {
            options.chatColors = boolean_;
        });
        CHAT_LINKS = new BooleanOption("options.chat.links", (options) -> {
            return options.chatLinks;
        }, (options, boolean_) -> {
            options.chatLinks = boolean_;
        });
        CHAT_LINKS_PROMPT = new BooleanOption("options.chat.links.prompt", (options) -> {
            return options.chatLinksPrompt;
        }, (options, boolean_) -> {
            options.chatLinksPrompt = boolean_;
        });
        DISCRETE_MOUSE_SCROLL = new BooleanOption("options.discrete_mouse_scroll", (options) -> {
            return options.discreteMouseScroll;
        }, (options, boolean_) -> {
            options.discreteMouseScroll = boolean_;
        });
        ENABLE_VSYNC = new BooleanOption("options.vsync", (options) -> {
            return options.enableVsync;
        }, (options, boolean_) -> {
            options.enableVsync = boolean_;
            if (Minecraft.getInstance().getWindow() != null) {
                Minecraft.getInstance().getWindow().updateVsync(options.enableVsync);
            }

        });
        ENTITY_SHADOWS = new BooleanOption("options.entityShadows", (options) -> {
            return options.entityShadows;
        }, (options, boolean_) -> {
            options.entityShadows = boolean_;
        });
        FORCE_UNICODE_FONT = new BooleanOption("options.forceUnicodeFont", (options) -> {
            return options.forceUnicodeFont;
        }, (options, boolean_) -> {
            options.forceUnicodeFont = boolean_;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null) {
                minecraft.selectMainFont(boolean_);
            }

        });
        INVERT_MOUSE = new BooleanOption("options.invertMouse", (options) -> {
            return options.invertYMouse;
        }, (options, boolean_) -> {
            options.invertYMouse = boolean_;
        });
        REALMS_NOTIFICATIONS = new BooleanOption("options.realmsNotifications", (options) -> {
            return options.realmsNotifications;
        }, (options, boolean_) -> {
            options.realmsNotifications = boolean_;
        });
        REDUCED_DEBUG_INFO = new BooleanOption("options.reducedDebugInfo", (options) -> {
            return options.reducedDebugInfo;
        }, (options, boolean_) -> {
            options.reducedDebugInfo = boolean_;
        });
        SHOW_SUBTITLES = new BooleanOption("options.showSubtitles", (options) -> {
            return options.showSubtitles;
        }, (options, boolean_) -> {
            options.showSubtitles = boolean_;
        });
        SNOOPER_ENABLED = new BooleanOption("options.snooper", (options) -> {
            if (options.snooperEnabled) {
            }

            return false;
        }, (options, boolean_) -> {
            options.snooperEnabled = boolean_;
        });
        TOGGLE_CROUCH = new CycleOption("key.sneak", (options, integer) -> {
            options.toggleCrouch = !options.toggleCrouch;
        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.toggleCrouch ? "options.key.toggle" : "options.key.hold")));
        });
        TOGGLE_SPRINT = new CycleOption("key.sprint", (options, integer) -> {
            options.toggleSprint = !options.toggleSprint;
        }, (options, cycleOption) -> {
            return cycleOption.createCaption().append((Component)(new TranslatableComponent(options.toggleSprint ? "options.key.toggle" : "options.key.hold")));
        });
        TOUCHSCREEN = new BooleanOption("options.touchscreen", (options) -> {
            return options.touchscreen;
        }, (options, boolean_) -> {
            options.touchscreen = boolean_;
        });
        USE_FULLSCREEN = new BooleanOption("options.fullscreen", (options) -> {
            return options.fullscreen;
        }, (options, boolean_) -> {
            options.fullscreen = boolean_;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null && minecraft.getWindow().isFullscreen() != options.fullscreen) {
                minecraft.getWindow().toggleFullScreen();
                options.fullscreen = minecraft.getWindow().isFullscreen();
            }

        });
        VIEW_BOBBING = new BooleanOption("options.viewBobbing", (options) -> {
            return options.bobView;
        }, (options, boolean_) -> {
            options.bobView = boolean_;
        });
    }
}

