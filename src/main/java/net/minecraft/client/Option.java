package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

@Environment(EnvType.CLIENT)
public abstract class Option {
    protected static final int OPTIONS_TOOLTIP_WIDTH = 200;
    public static final ProgressOption BIOME_BLEND_RADIUS = new ProgressOption(
        "options.biomeBlendRadius", 0.0, 7.0, 1.0F, options -> (double)options.biomeBlendRadius, (options, value) -> {
            options.biomeBlendRadius = Mth.clamp((int)value.doubleValue(), 0, 7);
            Minecraft.getInstance().levelRenderer.allChanged();
        }, (options, val) -> {
            double d = val.get(options);
            int i = (int)d * 2 + 1;
            return val.genericValueLabel(new TranslatableComponent("options.biomeBlendRadius." + i));
        }
    );
    public static final ProgressOption CHAT_HEIGHT_FOCUSED = new ProgressOption(
        "options.chat.height.focused", 0.0, 1.0, 0.0F, options -> options.chatHeightFocused, (options, value) -> {
            options.chatHeightFocused = value;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> {
            double d = value.toPct(value.get(options));
            return value.pixelValueLabel(ChatComponent.getHeight(d));
        }
    );
    public static final ProgressOption CHAT_HEIGHT_UNFOCUSED = new ProgressOption(
        "options.chat.height.unfocused", 0.0, 1.0, 0.0F, options -> options.chatHeightUnfocused, (options, value) -> {
            options.chatHeightUnfocused = value;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> {
            double d = value.toPct(value.get(options));
            return value.pixelValueLabel(ChatComponent.getHeight(d));
        }
    );
    public static final ProgressOption CHAT_OPACITY = new ProgressOption(
        "options.chat.opacity", 0.0, 1.0, 0.0F, options -> options.chatOpacity, (options, value) -> {
            options.chatOpacity = value;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> {
            double d = value.toPct(value.get(options));
            return value.percentValueLabel(d * 0.9 + 0.1);
        }
    );
    public static final ProgressOption CHAT_SCALE = new ProgressOption(
        "options.chat.scale", 0.0, 1.0, 0.0F, options -> options.chatScale, (options, value) -> {
            options.chatScale = value;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> {
            double d = value.toPct(value.get(options));
            return d == 0.0 ? CommonComponents.optionStatus(value.getCaption(), false) : value.percentValueLabel(d);
        }
    );
    public static final ProgressOption CHAT_WIDTH = new ProgressOption(
        "options.chat.width", 0.0, 1.0, 0.0F, options -> options.chatWidth, (options, value) -> {
            options.chatWidth = value;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> {
            double d = value.toPct(value.get(options));
            return value.pixelValueLabel(ChatComponent.getWidth(d));
        }
    );
    public static final ProgressOption CHAT_LINE_SPACING = new ProgressOption(
        "options.chat.line_spacing",
        0.0,
        1.0,
        0.0F,
        options -> options.chatLineSpacing,
        (options, value) -> options.chatLineSpacing = value,
        (options, value) -> value.percentValueLabel(value.toPct(value.get(options)))
    );
    public static final ProgressOption CHAT_DELAY = new ProgressOption(
        "options.chat.delay_instant", 0.0, 6.0, 0.1F, options -> options.chatDelay, (options, value) -> options.chatDelay = value, (options, value) -> {
            double d = value.get(options);
            return d <= 0.0 ? new TranslatableComponent("options.chat.delay_none") : new TranslatableComponent("options.chat.delay", String.format("%.1f", d));
        }
    );
    public static final ProgressOption FOV = new ProgressOption("options.fov", 30.0, 110.0, 1.0F, options -> options.fov, (options, value) -> {
        options.fov = value;
        Minecraft.getInstance().levelRenderer.needsUpdate();
    }, (options, value) -> {
        double d = value.get(options);
        if (d == 70.0) {
            return value.genericValueLabel(new TranslatableComponent("options.fov.min"));
        } else {
            return d == value.getMaxValue() ? value.genericValueLabel(new TranslatableComponent("options.fov.max")) : value.genericValueLabel((int)d);
        }
    });
    private static final Component ACCESSIBILITY_TOOLTIP_FOV_EFFECT = new TranslatableComponent("options.fovEffectScale.tooltip");
    public static final ProgressOption FOV_EFFECTS_SCALE = new ProgressOption(
        "options.fovEffectScale",
        0.0,
        1.0,
        0.0F,
        options -> Math.pow(options.fovEffectScale, 2.0),
        (options, value) -> options.fovEffectScale = (float)Math.sqrt(value),
        (options, value) -> {
            double d = value.toPct(value.get(options));
            return d == 0.0 ? value.genericValueLabel(CommonComponents.OPTION_OFF) : value.percentValueLabel(d);
        },
        options -> options.font.split(ACCESSIBILITY_TOOLTIP_FOV_EFFECT, 200)
    );
    private static final Component ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT = new TranslatableComponent("options.screenEffectScale.tooltip");
    public static final ProgressOption SCREEN_EFFECTS_SCALE = new ProgressOption(
        "options.screenEffectScale",
        0.0,
        1.0,
        0.0F,
        options -> (double)options.screenEffectScale,
        (options, value) -> options.screenEffectScale = value.floatValue(),
        (options, value) -> {
            double d = value.toPct(value.get(options));
            return d == 0.0 ? value.genericValueLabel(CommonComponents.OPTION_OFF) : value.percentValueLabel(d);
        },
        options -> options.font.split(ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT, 200)
    );
    public static final ProgressOption FRAMERATE_LIMIT = new ProgressOption(
        "options.framerateLimit",
        10.0,
        260.0,
        10.0F,
        options -> (double)options.framerateLimit,
        (options, value) -> {
            options.framerateLimit = (int)value.doubleValue();
            Minecraft.getInstance().getWindow().setFramerateLimit(options.framerateLimit);
        },
        (options, value) -> {
            double d = value.get(options);
            return d == value.getMaxValue()
                ? value.genericValueLabel(new TranslatableComponent("options.framerateLimit.max"))
                : value.genericValueLabel(new TranslatableComponent("options.framerate", (int)d));
        }
    );
    public static final ProgressOption GAMMA = new ProgressOption(
        "options.gamma", 0.0, 1.0, 0.0F, options -> options.gamma, (options, value) -> options.gamma = value, (options, value) -> {
            double d = value.toPct(value.get(options));
            int i = (int)(d * 100.0);
            if (i == 0) {
                return value.genericValueLabel(new TranslatableComponent("options.gamma.min"));
            } else if (i == 50) {
                return value.genericValueLabel(new TranslatableComponent("options.gamma.default"));
            } else {
                return i == 100 ? value.genericValueLabel(new TranslatableComponent("options.gamma.max")) : value.genericValueLabel(i);
            }
        }
    );
    public static final ProgressOption MIPMAP_LEVELS = new ProgressOption(
        "options.mipmapLevels",
        0.0,
        4.0,
        1.0F,
        options -> (double)options.mipmapLevels,
        (options, value) -> options.mipmapLevels = (int)value.doubleValue(),
        (options, value) -> {
            double d = value.get(options);
            return d == 0.0 ? CommonComponents.optionStatus(value.getCaption(), false) : value.genericValueLabel((int)d);
        }
    );
    public static final ProgressOption MOUSE_WHEEL_SENSITIVITY = new LogaritmicProgressOption(
        "options.mouseWheelSensitivity",
        0.01,
        10.0,
        0.01F,
        options -> options.mouseWheelSensitivity,
        (options, value) -> options.mouseWheelSensitivity = value,
        (options, value) -> {
            double d = value.toPct(value.get(options));
            return value.genericValueLabel(new TextComponent(String.format("%.2f", value.toValue(d))));
        }
    );
    public static final CycleOption<Boolean> RAW_MOUSE_INPUT = CycleOption.createOnOff(
        "options.rawMouseInput", options -> options.rawMouseInput, (options, option, value) -> {
            options.rawMouseInput = value;
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.updateRawMouseInput(value);
            }
        }
    );
    public static final ProgressOption RENDER_DISTANCE = new ProgressOption(
        "options.renderDistance", 2.0, 16.0, 1.0F, options -> (double)options.renderDistance, (options, value) -> {
            options.renderDistance = value.intValue();
            Minecraft.getInstance().levelRenderer.needsUpdate();
        }, (options, value) -> {
            double d = value.get(options);
            return value.genericValueLabel(new TranslatableComponent("options.chunks", (int)d));
        }
    );
    public static final ProgressOption SIMULATION_DISTANCE = new ProgressOption(
        "options.simulationDistance",
        5.0,
        16.0,
        1.0F,
        options -> (double)options.simulationDistance,
        (options, value) -> options.simulationDistance = value.intValue(),
        (options, value) -> {
            double d = value.get(options);
            return value.genericValueLabel(new TranslatableComponent("options.chunks", (int)d));
        }
    );
    public static final ProgressOption ENTITY_DISTANCE_SCALING = new ProgressOption(
        "options.entityDistanceScaling",
        0.5,
        5.0,
        0.25F,
        options -> (double)options.entityDistanceScaling,
        (options, value) -> options.entityDistanceScaling = (float)value.doubleValue(),
        (options, value) -> {
            double d = value.get(options);
            return value.percentValueLabel(d);
        }
    );
    public static final ProgressOption SENSITIVITY = new ProgressOption(
        "options.sensitivity", 0.0, 1.0, 0.0F, options -> options.sensitivity, (options, value) -> options.sensitivity = value, (options, value) -> {
            double d = value.toPct(value.get(options));
            if (d == 0.0) {
                return value.genericValueLabel(new TranslatableComponent("options.sensitivity.min"));
            } else {
                return d == 1.0 ? value.genericValueLabel(new TranslatableComponent("options.sensitivity.max")) : value.percentValueLabel(2.0 * d);
            }
        }
    );
    public static final ProgressOption TEXT_BACKGROUND_OPACITY = new ProgressOption(
        "options.accessibility.text_background_opacity", 0.0, 1.0, 0.0F, options -> options.textBackgroundOpacity, (options, textBackgroundOpacity) -> {
            options.textBackgroundOpacity = textBackgroundOpacity;
            Minecraft.getInstance().gui.getChat().rescaleChat();
        }, (options, value) -> value.percentValueLabel(value.toPct(value.get(options)))
    );
    public static final CycleOption<AmbientOcclusionStatus> AMBIENT_OCCLUSION = CycleOption.create(
        "options.ao",
        AmbientOcclusionStatus.values(),
        options -> new TranslatableComponent(options.getKey()),
        options -> options.ambientOcclusion,
        (options, option, ambientOcclusion) -> {
            options.ambientOcclusion = ambientOcclusion;
            Minecraft.getInstance().levelRenderer.allChanged();
        }
    );
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE = new TranslatableComponent("options.prioritizeChunkUpdates.none.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = new TranslatableComponent("options.prioritizeChunkUpdates.byPlayer.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY = new TranslatableComponent("options.prioritizeChunkUpdates.nearby.tooltip");
    public static final CycleOption<PrioritizeChunkUpdates> PRIORITIZE_CHUNK_UPDATES = CycleOption.<PrioritizeChunkUpdates>create(
            "options.prioritizeChunkUpdates",
            PrioritizeChunkUpdates.values(),
            value -> new TranslatableComponent(value.getKey()),
            options -> options.prioritizeChunkUpdates,
            (options, option, prioritizeChunkUpdates) -> options.prioritizeChunkUpdates = prioritizeChunkUpdates
        )
        .setTooltip(minecraft -> value -> {
            return switch (value) {
                case NONE -> minecraft.font.split(PRIORITIZE_CHUNK_TOOLTIP_NONE, 200);
                case PLAYER_AFFECTED -> minecraft.font.split(PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED, 200);
                case NEARBY -> minecraft.font.split(PRIORITIZE_CHUNK_TOOLTIP_NEARBY, 200);
                default -> ImmutableList.of();
            };
        });
    public static final CycleOption<AttackIndicatorStatus> ATTACK_INDICATOR = CycleOption.create(
        "options.attackIndicator",
        AttackIndicatorStatus.values(),
        valueStringifier -> new TranslatableComponent(valueStringifier.getKey()),
        options -> options.attackIndicator,
        (options, option, attackIndicator) -> options.attackIndicator = attackIndicator
    );
    public static final CycleOption<ChatVisiblity> CHAT_VISIBILITY = CycleOption.create(
        "options.chat.visibility",
        ChatVisiblity.values(),
        valueStringifier -> new TranslatableComponent(valueStringifier.getKey()),
        options -> options.chatVisibility,
        (options, option, chatVisibility) -> options.chatVisibility = chatVisibility
    );
    private static final Component GRAPHICS_TOOLTIP_FAST = new TranslatableComponent("options.graphics.fast.tooltip");
    private static final Component GRAPHICS_TOOLTIP_FABULOUS = new TranslatableComponent(
        "options.graphics.fabulous.tooltip", new TranslatableComponent("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC)
    );
    private static final Component GRAPHICS_TOOLTIP_FANCY = new TranslatableComponent("options.graphics.fancy.tooltip");
    public static final CycleOption<GraphicsStatus> GRAPHICS = CycleOption.<GraphicsStatus>create(
            "options.graphics",
            Arrays.asList(GraphicsStatus.values()),
            Stream.of(GraphicsStatus.values()).filter(graphicsMode -> graphicsMode != GraphicsStatus.FABULOUS).collect(Collectors.toList()),
            () -> Minecraft.getInstance().getGpuWarnlistManager().isSkippingFabulous(),
            graphicsMode -> {
                MutableComponent mutableComponent = new TranslatableComponent(graphicsMode.getKey());
                return graphicsMode == GraphicsStatus.FABULOUS ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent;
            },
            options -> options.graphicsMode,
            (options, option, graphicsMode) -> {
                Minecraft minecraft = Minecraft.getInstance();
                GpuWarnlistManager gpuWarnlistManager = minecraft.getGpuWarnlistManager();
                if (graphicsMode == GraphicsStatus.FABULOUS && gpuWarnlistManager.willShowWarning()) {
                    gpuWarnlistManager.showWarning();
                } else {
                    options.graphicsMode = graphicsMode;
                    minecraft.levelRenderer.allChanged();
                }
            }
        )
        .setTooltip(tooltipFunction -> {
            List<FormattedCharSequence> list = tooltipFunction.font.split(GRAPHICS_TOOLTIP_FAST, 200);
            List<FormattedCharSequence> list2 = tooltipFunction.font.split(GRAPHICS_TOOLTIP_FANCY, 200);
            List<FormattedCharSequence> list3 = tooltipFunction.font.split(GRAPHICS_TOOLTIP_FABULOUS, 200);
            return graphicsMode -> {
                switch (graphicsMode) {
                    case FANCY:
                        return list2;
                    case FAST:
                        return list;
                    case FABULOUS:
                        return list3;
                    default:
                        return ImmutableList.of();
                }
            };
        });
    public static final CycleOption GUI_SCALE = CycleOption.create(
        "options.guiScale",
        () -> IntStream.rangeClosed(0, Minecraft.getInstance().getWindow().calculateScale(0, Minecraft.getInstance().isEnforceUnicode()))
            .boxed()
            .collect(Collectors.toList()),
        value -> value == 0 ? new TranslatableComponent("options.guiScale.auto") : new TextComponent(Integer.toString(value)),
        options -> options.guiScale,
        (options, option, guiScale) -> options.guiScale = guiScale
    );
    public static final CycleOption<String> AUDIO_DEVICE = CycleOption.create(
        "options.audioDevice",
        () -> Stream.concat(Stream.of(""), Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().stream()).toList(),
        soundDeviceName -> {
            if ("".equals(soundDeviceName)) {
                return new TranslatableComponent("options.audioDevice.default");
            } else {
                return soundDeviceName.startsWith("OpenAL Soft on ")
                    ? new TextComponent(soundDeviceName.substring(SoundEngine.OPEN_AL_SOFT_PREFIX_LENGTH))
                    : new TextComponent(soundDeviceName);
            }
        },
        options -> options.soundDevice,
        (options, option, soundDevice) -> {
            options.soundDevice = soundDevice;
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.reload();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    );
    public static final CycleOption<HumanoidArm> MAIN_HAND = CycleOption.create(
        "options.mainHand", HumanoidArm.values(), HumanoidArm::getName, options -> options.mainHand, (options, option, mainHand) -> {
            options.mainHand = mainHand;
            options.broadcastOptions();
        }
    );
    public static final CycleOption<NarratorStatus> NARRATOR = CycleOption.create(
        "options.narrator",
        NarratorStatus.values(),
        narratorStatus -> NarratorChatListener.INSTANCE.isActive() ? narratorStatus.getName() : new TranslatableComponent("options.narrator.notavailable"),
        options -> options.narratorStatus,
        (options, option, narratorStatus) -> {
            options.narratorStatus = narratorStatus;
            NarratorChatListener.INSTANCE.updateNarratorStatus(narratorStatus);
        }
    );
    public static final CycleOption<ParticleStatus> PARTICLES = CycleOption.create(
        "options.particles",
        ParticleStatus.values(),
        value -> new TranslatableComponent(value.getKey()),
        options -> options.particles,
        (options, option, status) -> options.particles = status
    );
    public static final CycleOption<CloudStatus> RENDER_CLOUDS = CycleOption.create(
        "options.renderClouds",
        CloudStatus.values(),
        status -> new TranslatableComponent(status.getKey()),
        options -> options.renderClouds,
        (options, option, status) -> {
            options.renderClouds = status;
            if (Minecraft.useShaderTransparency()) {
                RenderTarget renderTarget = Minecraft.getInstance().levelRenderer.getCloudsTarget();
                if (renderTarget != null) {
                    renderTarget.clear(Minecraft.ON_OSX);
                }
            }
        }
    );
    public static final CycleOption<Boolean> TEXT_BACKGROUND = CycleOption.createBinaryOption(
        "options.accessibility.text_background",
        new TranslatableComponent("options.accessibility.text_background.chat"),
        new TranslatableComponent("options.accessibility.text_background.everywhere"),
        options -> options.backgroundForChatOnly,
        (options, option, backgroundForChatOnly) -> options.backgroundForChatOnly = backgroundForChatOnly
    );
    private static final Component CHAT_TOOLTIP_HIDE_MATCHED_NAMES = new TranslatableComponent("options.hideMatchedNames.tooltip");
    public static final CycleOption<Boolean> AUTO_JUMP = CycleOption.createOnOff(
        "options.autoJump", options -> options.autoJump, (options, option, autoJump) -> options.autoJump = autoJump
    );
    public static final CycleOption<Boolean> AUTO_SUGGESTIONS = CycleOption.createOnOff(
        "options.autoSuggestCommands", options -> options.autoSuggestions, (options, option, autoSuggestions) -> options.autoSuggestions = autoSuggestions
    );
    public static final CycleOption<Boolean> CHAT_COLOR = CycleOption.createOnOff(
        "options.chat.color", options -> options.chatColors, (options, option, chatColors) -> options.chatColors = chatColors
    );
    public static final CycleOption<Boolean> HIDE_MATCHED_NAMES = CycleOption.createOnOff(
        "options.hideMatchedNames",
        CHAT_TOOLTIP_HIDE_MATCHED_NAMES,
        options -> options.hideMatchedNames,
        (options, option, hideMatchedNames) -> options.hideMatchedNames = hideMatchedNames
    );
    public static final CycleOption<Boolean> CHAT_LINKS = CycleOption.createOnOff(
        "options.chat.links", options -> options.chatLinks, (options, option, chatLinks) -> options.chatLinks = chatLinks
    );
    public static final CycleOption<Boolean> CHAT_LINKS_PROMPT = CycleOption.createOnOff(
        "options.chat.links.prompt", options -> options.chatLinksPrompt, (options, option, chatLinksPrompt) -> options.chatLinksPrompt = chatLinksPrompt
    );
    public static final CycleOption<Boolean> DISCRETE_MOUSE_SCROLL = CycleOption.createOnOff(
        "options.discrete_mouse_scroll",
        options -> options.discreteMouseScroll,
        (options, option, discreteMouseScroll) -> options.discreteMouseScroll = discreteMouseScroll
    );
    public static final CycleOption<Boolean> ENABLE_VSYNC = CycleOption.createOnOff(
        "options.vsync", options -> options.enableVsync, (options, option, enableVsync) -> {
            options.enableVsync = enableVsync;
            if (Minecraft.getInstance().getWindow() != null) {
                Minecraft.getInstance().getWindow().updateVsync(options.enableVsync);
            }
        }
    );
    public static final CycleOption<Boolean> ENTITY_SHADOWS = CycleOption.createOnOff(
        "options.entityShadows", options -> options.entityShadows, (options, option, entityShadows) -> options.entityShadows = entityShadows
    );
    public static final CycleOption<Boolean> FORCE_UNICODE_FONT = CycleOption.createOnOff(
        "options.forceUnicodeFont", options -> options.forceUnicodeFont, (options, option, forceUnicodeFont) -> {
            options.forceUnicodeFont = forceUnicodeFont;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null) {
                minecraft.selectMainFont(forceUnicodeFont);
                minecraft.resizeDisplay();
            }
        }
    );
    public static final CycleOption<Boolean> INVERT_MOUSE = CycleOption.createOnOff(
        "options.invertMouse", options -> options.invertYMouse, (options, option, invertYMouse) -> options.invertYMouse = invertYMouse
    );
    public static final CycleOption<Boolean> REALMS_NOTIFICATIONS = CycleOption.createOnOff(
        "options.realmsNotifications",
        options -> options.realmsNotifications,
        (options, option, realmsNotifications) -> options.realmsNotifications = realmsNotifications
    );
    private static final Component ALLOW_SERVER_LISTING_TOOLTIP = new TranslatableComponent("options.allowServerListing.tooltip");
    public static final CycleOption<Boolean> ALLOW_SERVER_LISTING = CycleOption.createOnOff(
        "options.allowServerListing", ALLOW_SERVER_LISTING_TOOLTIP, options -> options.allowServerListing, (options, option, allowServerListing) -> {
            options.allowServerListing = allowServerListing;
            options.broadcastOptions();
        }
    );
    public static final CycleOption<Boolean> REDUCED_DEBUG_INFO = CycleOption.createOnOff(
        "options.reducedDebugInfo", options -> options.reducedDebugInfo, (options, option, reduceDebugInfo) -> options.reducedDebugInfo = reduceDebugInfo
    );
    public static final CycleOption<Boolean> SHOW_SUBTITLES = CycleOption.createOnOff(
        "options.showSubtitles", options -> options.showSubtitles, (options, option, showSubtitles) -> options.showSubtitles = showSubtitles
    );
    private static final Component MOVEMENT_TOGGLE = new TranslatableComponent("options.key.toggle");
    private static final Component MOVEMENT_HOLD = new TranslatableComponent("options.key.hold");
    public static final CycleOption<Boolean> TOGGLE_CROUCH = CycleOption.createBinaryOption(
        "key.sneak", MOVEMENT_TOGGLE, MOVEMENT_HOLD, options -> options.toggleCrouch, (options, option, toggleCrouch) -> options.toggleCrouch = toggleCrouch
    );
    public static final CycleOption<Boolean> TOGGLE_SPRINT = CycleOption.createBinaryOption(
        "key.sprint", MOVEMENT_TOGGLE, MOVEMENT_HOLD, options -> options.toggleSprint, (options, option, toggleSprint) -> options.toggleSprint = toggleSprint
    );
    public static final CycleOption<Boolean> TOUCHSCREEN = CycleOption.createOnOff(
        "options.touchscreen", options -> options.touchscreen, (options, option, touchScreen) -> options.touchscreen = touchScreen
    );
    public static final CycleOption<Boolean> USE_FULLSCREEN = CycleOption.createOnOff(
        "options.fullscreen", options -> options.fullscreen, (options, option, fullscreen) -> {
            options.fullscreen = fullscreen;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null && minecraft.getWindow().isFullscreen() != options.fullscreen) {
                minecraft.getWindow().toggleFullScreen();
                options.fullscreen = minecraft.getWindow().isFullscreen();
            }
        }
    );
    public static final CycleOption<Boolean> VIEW_BOBBING = CycleOption.createOnOff(
        "options.viewBobbing", options -> options.bobView, (options, option, bobView) -> options.bobView = bobView
    );
    private static final Component ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND = new TranslatableComponent("options.darkMojangStudiosBackgroundColor.tooltip");
    public static final CycleOption<Boolean> DARK_MOJANG_STUDIOS_BACKGROUND_COLOR = CycleOption.createOnOff(
        "options.darkMojangStudiosBackgroundColor",
        ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND,
        options -> options.darkMojangStudiosBackground,
        (options, option, darkMojangStudiosBackground) -> options.darkMojangStudiosBackground = darkMojangStudiosBackground
    );
    private static final Component ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES = new TranslatableComponent("options.hideLightningFlashes.tooltip");
    public static final CycleOption<Boolean> HIDE_LIGHTNING_FLASH = CycleOption.createOnOff(
        "options.hideLightningFlashes",
        ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES,
        options -> options.hideLightningFlashes,
        (options, option, hideLightningFlashes) -> options.hideLightningFlashes = hideLightningFlashes
    );
    public static final CycleOption<Boolean> AUTOSAVE_INDICATOR = CycleOption.createOnOff(
        "options.autosaveIndicator",
        options -> options.showAutosaveIndicator,
        (options, option, showAutosaveIndicator) -> options.showAutosaveIndicator = showAutosaveIndicator
    );
    private final Component caption;

    public Option(String captionKey) {
        this.caption = new TranslatableComponent(captionKey);
    }

    public abstract AbstractWidget createButton(Options options, int x, int y, int width);

    protected Component getCaption() {
        return this.caption;
    }

    protected Component pixelValueLabel(int value) {
        return new TranslatableComponent("options.pixel_value", this.getCaption(), value);
    }

    protected Component percentValueLabel(double percentage) {
        return new TranslatableComponent("options.percent_value", this.getCaption(), (int)(percentage * 100.0));
    }

    protected Component percentAddValueLabel(int doubleValue) {
        return new TranslatableComponent("options.percent_add_value", this.getCaption(), doubleValue);
    }

    protected Component genericValueLabel(Component valueMessage) {
        return new TranslatableComponent("options.generic_value", this.getCaption(), valueMessage);
    }

    protected Component genericValueLabel(int value) {
        return this.genericValueLabel(new TextComponent(Integer.toString(value)));
    }
}

