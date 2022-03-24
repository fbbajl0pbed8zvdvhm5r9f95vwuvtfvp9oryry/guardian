package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Options {
    static final Logger LOGGER = LogUtils.getLogger();
    static final Gson GSON = new Gson();
    private static final TypeToken<List<String>> RESOURCE_PACK_TYPE = new TypeToken<List<String>>() {
    };
    public static final int RENDER_DISTANCE_TINY = 2;
    public static final int RENDER_DISTANCE_SHORT = 4;
    public static final int RENDER_DISTANCE_NORMAL = 8;
    public static final int RENDER_DISTANCE_FAR = 12;
    public static final int RENDER_DISTANCE_REALLY_FAR = 16;
    public static final int RENDER_DISTANCE_EXTREME = 32;
    private static final int TOOLTIP_WIDTH = 200;
    private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
    private static final float DEFAULT_VOLUME = 1.0F;
    public static final String DEFAULT_SOUND_DEVICE = "";
    private static final Component ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND = new TranslatableComponent("options.darkMojangStudiosBackgroundColor.tooltip");
    private final OptionInstance<Boolean> darkMojangStudiosBackground = OptionInstance.createBoolean("options.darkMojangStudiosBackgroundColor", (minecraftx) -> {
        List<FormattedCharSequence> list = minecraftx.font.split(ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND, 200);
        return (boolean_) -> {
            return list;
        };
    }, false);
    private static final Component ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES = new TranslatableComponent("options.hideLightningFlashes.tooltip");
    private final OptionInstance<Boolean> hideLightningFlash = OptionInstance.createBoolean("options.hideLightningFlashes", (minecraftx) -> {
        List<FormattedCharSequence> list = minecraftx.font.split(ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES, 200);
        return (boolean_) -> {
            return list;
        };
    }, false);
    private final OptionInstance<Double> sensitivity;
    private final OptionInstance<Integer> renderDistance;
    private final OptionInstance<Integer> simulationDistance;
    private int serverRenderDistance;
    private final OptionInstance<Double> entityDistanceScaling;
    public static final int UNLIMITED_FRAMERATE_CUTOFF = 260;
    private final OptionInstance<Integer> framerateLimit;
    private final OptionInstance<CloudStatus> cloudStatus;
    private static final Component GRAPHICS_TOOLTIP_FAST = new TranslatableComponent("options.graphics.fast.tooltip");
    private static final Component GRAPHICS_TOOLTIP_FABULOUS;
    private static final Component GRAPHICS_TOOLTIP_FANCY;
    private final OptionInstance<GraphicsStatus> graphicsMode;
    private final OptionInstance<AmbientOcclusionStatus> ambientOcclusion;
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE;
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED;
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY;
    private final OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates;
    public List<String> resourcePacks;
    public List<String> incompatibleResourcePacks;
    private final OptionInstance<ChatVisiblity> chatVisibility;
    private final OptionInstance<Double> chatOpacity;
    private final OptionInstance<Double> chatLineSpacing;
    private final OptionInstance<Double> textBackgroundOpacity;
    @Nullable
    public String fullscreenVideoModeString;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus;
    private final Set<PlayerModelPart> modelParts;
    private final OptionInstance<HumanoidArm> mainHand;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips;
    private final OptionInstance<Double> chatScale;
    private final OptionInstance<Double> chatWidth;
    private final OptionInstance<Double> chatHeightUnfocused;
    private final OptionInstance<Double> chatHeightFocused;
    private final OptionInstance<Double> chatDelay;
    private final OptionInstance<Integer> mipmapLevels;
    private final Object2FloatMap<SoundSource> sourceVolumes;
    public boolean useNativeTransport;
    private final OptionInstance<AttackIndicatorStatus> attackIndicator;
    public TutorialSteps tutorialStep;
    public boolean joinedFirstServer;
    public boolean hideBundleTutorial;
    private final OptionInstance<Integer> biomeBlendRadius;
    private final OptionInstance<Double> mouseWheelSensitivity;
    private final OptionInstance<Boolean> rawMouseInput;
    public int glDebugVerbosity;
    private final OptionInstance<Boolean> autoJump;
    private final OptionInstance<Boolean> autoSuggestions;
    private final OptionInstance<Boolean> chatColors;
    private final OptionInstance<Boolean> chatLinks;
    private final OptionInstance<Boolean> chatLinksPrompt;
    private final OptionInstance<Boolean> enableVsync;
    private final OptionInstance<Boolean> entityShadows;
    private final OptionInstance<Boolean> forceUnicodeFont;
    private final OptionInstance<Boolean> invertYMouse;
    private final OptionInstance<Boolean> discreteMouseScroll;
    private final OptionInstance<Boolean> realmsNotifications;
    private static final Component ALLOW_SERVER_LISTING_TOOLTIP;
    private final OptionInstance<Boolean> allowServerListing;
    private final OptionInstance<Boolean> reducedDebugInfo;
    private final OptionInstance<Boolean> showSubtitles;
    private static final Component DIRECTIONAL_AUDIO_TOOLTIP_ON;
    private static final Component DIRECTIONAL_AUDIO_TOOLTIP_OFF;
    private final OptionInstance<Boolean> directionalAudio;
    private final OptionInstance<Boolean> backgroundForChatOnly;
    private final OptionInstance<Boolean> touchscreen;
    private final OptionInstance<Boolean> fullscreen;
    private final OptionInstance<Boolean> bobView;
    private static final Component MOVEMENT_TOGGLE;
    private static final Component MOVEMENT_HOLD;
    private final OptionInstance<Boolean> toggleCrouch;
    private final OptionInstance<Boolean> toggleSprint;
    public boolean skipMultiplayerWarning;
    public boolean skipRealms32bitWarning;
    private static final Component CHAT_TOOLTIP_HIDE_MATCHED_NAMES;
    private final OptionInstance<Boolean> hideMatchedNames;
    private final OptionInstance<Boolean> showAutosaveIndicator;
    public final KeyMapping keyUp;
    public final KeyMapping keyLeft;
    public final KeyMapping keyDown;
    public final KeyMapping keyRight;
    public final KeyMapping keyJump;
    public final KeyMapping keyShift;
    public final KeyMapping keySprint;
    public final KeyMapping keyInventory;
    public final KeyMapping keySwapOffhand;
    public final KeyMapping keyDrop;
    public final KeyMapping keyUse;
    public final KeyMapping keyAttack;
    public final KeyMapping keyPickItem;
    public final KeyMapping keyChat;
    public final KeyMapping keyPlayerList;
    public final KeyMapping keyCommand;
    public final KeyMapping keySocialInteractions;
    public final KeyMapping keyScreenshot;
    public final KeyMapping keyTogglePerspective;
    public final KeyMapping keySmoothCamera;
    public final KeyMapping keyFullscreen;
    public final KeyMapping keySpectatorOutlines;
    public final KeyMapping keyAdvancements;
    public final KeyMapping[] keyHotbarSlots;
    public final KeyMapping keySaveHotbarActivator;
    public final KeyMapping keyLoadHotbarActivator;
    public final KeyMapping[] keyMappings;
    protected Minecraft minecraft;
    private final File optionsFile;
    public boolean hideGui;
    private CameraType cameraType;
    public boolean renderDebug;
    public boolean renderDebugCharts;
    public boolean renderFpsChart;
    public String lastMpIp;
    public boolean smoothCamera;
    private final OptionInstance<Integer> fov;
    private static final Component ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT;
    private final OptionInstance<Double> screenEffectScale;
    private static final Component ACCESSIBILITY_TOOLTIP_FOV_EFFECT;
    private final OptionInstance<Double> fovEffectScale;
    private static final Component ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT;
    private final OptionInstance<Double> darknessEffectScale;
    private final OptionInstance<Double> gamma;
    private final OptionInstance<Integer> guiScale;
    private final OptionInstance<ParticleStatus> particles;
    private final OptionInstance<NarratorStatus> narrator;
    public String languageCode;
    private final OptionInstance<String> soundDevice;
    public boolean syncWrites;

    public OptionInstance<Boolean> darkMojangStudiosBackground() {
        return this.darkMojangStudiosBackground;
    }

    public OptionInstance<Boolean> hideLightningFlash() {
        return this.hideLightningFlash;
    }

    public OptionInstance<Double> sensitivity() {
        return this.sensitivity;
    }

    public OptionInstance<Integer> renderDistance() {
        return this.renderDistance;
    }

    public OptionInstance<Integer> simulationDistance() {
        return this.simulationDistance;
    }

    public OptionInstance<Double> entityDistanceScaling() {
        return this.entityDistanceScaling;
    }

    public OptionInstance<Integer> framerateLimit() {
        return this.framerateLimit;
    }

    public OptionInstance<CloudStatus> cloudStatus() {
        return this.cloudStatus;
    }

    public OptionInstance<GraphicsStatus> graphicsMode() {
        return this.graphicsMode;
    }

    public OptionInstance<AmbientOcclusionStatus> ambientOcclusion() {
        return this.ambientOcclusion;
    }

    public OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates() {
        return this.prioritizeChunkUpdates;
    }

    public OptionInstance<ChatVisiblity> chatVisibility() {
        return this.chatVisibility;
    }

    public OptionInstance<Double> chatOpacity() {
        return this.chatOpacity;
    }

    public OptionInstance<Double> chatLineSpacing() {
        return this.chatLineSpacing;
    }

    public OptionInstance<Double> textBackgroundOpacity() {
        return this.textBackgroundOpacity;
    }

    public OptionInstance<HumanoidArm> mainHand() {
        return this.mainHand;
    }

    public OptionInstance<Double> chatScale() {
        return this.chatScale;
    }

    public OptionInstance<Double> chatWidth() {
        return this.chatWidth;
    }

    public OptionInstance<Double> chatHeightUnfocused() {
        return this.chatHeightUnfocused;
    }

    public OptionInstance<Double> chatHeightFocused() {
        return this.chatHeightFocused;
    }

    public OptionInstance<Double> chatDelay() {
        return this.chatDelay;
    }

    public OptionInstance<Integer> mipmapLevels() {
        return this.mipmapLevels;
    }

    public OptionInstance<AttackIndicatorStatus> attackIndicator() {
        return this.attackIndicator;
    }

    public OptionInstance<Integer> biomeBlendRadius() {
        return this.biomeBlendRadius;
    }

    private static double logMouse(int i) {
        return Math.pow(10.0, (double)i / 100.0);
    }

    private static int unlogMouse(double d) {
        return Mth.floor(Math.log10(d) * 100.0);
    }

    public OptionInstance<Double> mouseWheelSensitivity() {
        return this.mouseWheelSensitivity;
    }

    public OptionInstance<Boolean> rawMouseInput() {
        return this.rawMouseInput;
    }

    public OptionInstance<Boolean> autoJump() {
        return this.autoJump;
    }

    public OptionInstance<Boolean> autoSuggestions() {
        return this.autoSuggestions;
    }

    public OptionInstance<Boolean> chatColors() {
        return this.chatColors;
    }

    public OptionInstance<Boolean> chatLinks() {
        return this.chatLinks;
    }

    public OptionInstance<Boolean> chatLinksPrompt() {
        return this.chatLinksPrompt;
    }

    public OptionInstance<Boolean> enableVsync() {
        return this.enableVsync;
    }

    public OptionInstance<Boolean> entityShadows() {
        return this.entityShadows;
    }

    public OptionInstance<Boolean> forceUnicodeFont() {
        return this.forceUnicodeFont;
    }

    public OptionInstance<Boolean> invertYMouse() {
        return this.invertYMouse;
    }

    public OptionInstance<Boolean> discreteMouseScroll() {
        return this.discreteMouseScroll;
    }

    public OptionInstance<Boolean> realmsNotifications() {
        return this.realmsNotifications;
    }

    public OptionInstance<Boolean> allowServerListing() {
        return this.allowServerListing;
    }

    public OptionInstance<Boolean> reducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    public OptionInstance<Boolean> showSubtitles() {
        return this.showSubtitles;
    }

    public OptionInstance<Boolean> directionalAudio() {
        return this.directionalAudio;
    }

    public OptionInstance<Boolean> backgroundForChatOnly() {
        return this.backgroundForChatOnly;
    }

    public OptionInstance<Boolean> touchscreen() {
        return this.touchscreen;
    }

    public OptionInstance<Boolean> fullscreen() {
        return this.fullscreen;
    }

    public OptionInstance<Boolean> bobView() {
        return this.bobView;
    }

    public OptionInstance<Boolean> toggleCrouch() {
        return this.toggleCrouch;
    }

    public OptionInstance<Boolean> toggleSprint() {
        return this.toggleSprint;
    }

    public OptionInstance<Boolean> hideMatchedNames() {
        return this.hideMatchedNames;
    }

    public OptionInstance<Boolean> showAutosaveIndicator() {
        return this.showAutosaveIndicator;
    }

    public OptionInstance<Integer> fov() {
        return this.fov;
    }

    public OptionInstance<Double> screenEffectScale() {
        return this.screenEffectScale;
    }

    public OptionInstance<Double> fovEffectScale() {
        return this.fovEffectScale;
    }

    public OptionInstance<Double> darknessEffectScale() {
        return this.darknessEffectScale;
    }

    public OptionInstance<Double> gamma() {
        return this.gamma;
    }

    public OptionInstance<Integer> guiScale() {
        return this.guiScale;
    }

    public OptionInstance<ParticleStatus> particles() {
        return this.particles;
    }

    public OptionInstance<NarratorStatus> narrator() {
        return this.narrator;
    }

    public OptionInstance<String> soundDevice() {
        return this.soundDevice;
    }

    public Options(Minecraft minecraft, File file) {
        this.sensitivity = new OptionInstance("options.sensitivity", OptionInstance.noTooltip(), (double_) -> {
            Component component = this.sensitivity().getCaption();
            if (double_ == 0.0) {
                return genericValueLabel(component, new TranslatableComponent("options.sensitivity.min"));
            } else {
                return double_ == 1.0 ? genericValueLabel(component, new TranslatableComponent("options.sensitivity.max")) : percentValueLabel(component, 2.0 * double_);
            }
        }, OptionInstance.UnitDouble.INSTANCE, 0.5, (double_) -> {
        });
        this.serverRenderDistance = 0;
        this.entityDistanceScaling = new OptionInstance("options.entityDistanceScaling", OptionInstance.noTooltip(), (double_) -> {
            return percentValueLabel(this.entityDistanceScaling().getCaption(), double_);
        }, (new OptionInstance.IntRange(2, 20)).xmap((i) -> {
            return (double)i / 4.0;
        }, (double_) -> {
            return (int)(double_ * 4.0);
        }), Codec.doubleRange(0.5, 5.0), 1.0, (double_) -> {
        });
        this.framerateLimit = new OptionInstance("options.framerateLimit", OptionInstance.noTooltip(), (integer) -> {
            Component component = this.framerateLimit().getCaption();
            return integer == 260 ? genericValueLabel(component, new TranslatableComponent("options.framerateLimit.max")) : genericValueLabel(component, new TranslatableComponent("options.framerate", new Object[]{integer}));
        }, (new OptionInstance.IntRange(1, 26)).xmap((i) -> {
            return i * 10;
        }, (integer) -> {
            return integer / 10;
        }), Codec.intRange(10, 260), 120, (integer) -> {
            Minecraft.getInstance().getWindow().setFramerateLimit(integer);
        });
        this.cloudStatus = new OptionInstance("options.renderClouds", OptionInstance.noTooltip(), (cloudStatus) -> {
            return new TranslatableComponent(cloudStatus.getKey());
        }, new OptionInstance.Enum(Arrays.asList(CloudStatus.values()), Codec.either(Codec.BOOL, Codec.STRING).xmap((either) -> {
            return (CloudStatus)either.map((boolean_) -> {
                return boolean_ ? CloudStatus.FANCY : CloudStatus.OFF;
            }, (string) -> {
                CloudStatus var10000;
                switch (string) {
                    case "true":
                        var10000 = CloudStatus.FANCY;
                        break;
                    case "fast":
                        var10000 = CloudStatus.FAST;
                        break;
                    default:
                        var10000 = CloudStatus.OFF;
                }

                return var10000;
            });
        }, (cloudStatus) -> {
            String var10000;
            switch (cloudStatus) {
                case FANCY:
                    var10000 = "true";
                    break;
                case FAST:
                    var10000 = "fast";
                    break;
                case OFF:
                    var10000 = "false";
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return Either.right(var10000);
        })), CloudStatus.FANCY, (cloudStatus) -> {
            if (Minecraft.useShaderTransparency()) {
                RenderTarget renderTarget = Minecraft.getInstance().levelRenderer.getCloudsTarget();
                if (renderTarget != null) {
                    renderTarget.clear(Minecraft.ON_OSX);
                }
            }

        });
        this.graphicsMode = new OptionInstance("options.graphics", (minecraftx) -> {
            List<FormattedCharSequence> list = minecraftx.font.split(GRAPHICS_TOOLTIP_FAST, 200);
            List<FormattedCharSequence> list2 = minecraftx.font.split(GRAPHICS_TOOLTIP_FANCY, 200);
            List<FormattedCharSequence> list3 = minecraftx.font.split(GRAPHICS_TOOLTIP_FABULOUS, 200);
            return (graphicsStatus) -> {
                List var10000;
                switch (graphicsStatus) {
                    case FANCY:
                        var10000 = list2;
                        break;
                    case FAST:
                        var10000 = list;
                        break;
                    case FABULOUS:
                        var10000 = list3;
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                return var10000;
            };
        }, (graphicsStatus) -> {
            MutableComponent mutableComponent = new TranslatableComponent(graphicsStatus.getKey());
            return (Component)(graphicsStatus == GraphicsStatus.FABULOUS ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent);
        }, new OptionInstance.AltEnum(Arrays.asList(GraphicsStatus.values()), (List)Stream.of(GraphicsStatus.values()).filter((graphicsStatus) -> {
            return graphicsStatus != GraphicsStatus.FABULOUS;
        }).collect(Collectors.toList()), () -> {
            return Minecraft.getInstance().isRunning() && Minecraft.getInstance().getGpuWarnlistManager().isSkippingFabulous();
        }, (optionInstance, graphicsStatus) -> {
            Minecraft minecraft = Minecraft.getInstance();
            GpuWarnlistManager gpuWarnlistManager = minecraft.getGpuWarnlistManager();
            if (graphicsStatus == GraphicsStatus.FABULOUS && gpuWarnlistManager.willShowWarning()) {
                gpuWarnlistManager.showWarning();
            } else {
                optionInstance.set(graphicsStatus);
                minecraft.levelRenderer.allChanged();
            }
        }, Codec.INT.xmap(GraphicsStatus::byId, GraphicsStatus::getId)), GraphicsStatus.FANCY, (graphicsStatus) -> {
        });
        this.ambientOcclusion = new OptionInstance("options.ao", OptionInstance.noTooltip(), (ambientOcclusionStatus) -> {
            return new TranslatableComponent(ambientOcclusionStatus.getKey());
        }, new OptionInstance.Enum(Arrays.asList(AmbientOcclusionStatus.values()), Codec.either(Codec.BOOL.xmap((boolean_) -> {
            return boolean_ ? AmbientOcclusionStatus.MAX.getId() : AmbientOcclusionStatus.OFF.getId();
        }, (integer) -> {
            return integer == AmbientOcclusionStatus.MAX.getId();
        }), Codec.INT).xmap((either) -> {
            return (Integer)either.map((integer) -> {
                return integer;
            }, (integer) -> {
                return integer;
            });
        }, Either::right).xmap(AmbientOcclusionStatus::byId, AmbientOcclusionStatus::getId)), AmbientOcclusionStatus.MAX, (ambientOcclusionStatus) -> {
            Minecraft.getInstance().levelRenderer.allChanged();
        });
        this.prioritizeChunkUpdates = new OptionInstance("options.prioritizeChunkUpdates", (minecraftx) -> {
            return (prioritizeChunkUpdates) -> {
                List var10000;
                switch (prioritizeChunkUpdates) {
                    case NONE:
                        var10000 = minecraftx.font.split(PRIORITIZE_CHUNK_TOOLTIP_NONE, 200);
                        break;
                    case PLAYER_AFFECTED:
                        var10000 = minecraftx.font.split(PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED, 200);
                        break;
                    case NEARBY:
                        var10000 = minecraftx.font.split(PRIORITIZE_CHUNK_TOOLTIP_NEARBY, 200);
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                return var10000;
            };
        }, (prioritizeChunkUpdates) -> {
            return new TranslatableComponent(prioritizeChunkUpdates.getKey());
        }, new OptionInstance.Enum(Arrays.asList(PrioritizeChunkUpdates.values()), Codec.INT.xmap(PrioritizeChunkUpdates::byId, PrioritizeChunkUpdates::getId)), PrioritizeChunkUpdates.NONE, (prioritizeChunkUpdates) -> {
        });
        this.resourcePacks = Lists.newArrayList();
        this.incompatibleResourcePacks = Lists.newArrayList();
        this.chatVisibility = new OptionInstance("options.chat.visibility", OptionInstance.noTooltip(), (chatVisiblity) -> {
            return new TranslatableComponent(chatVisiblity.getKey());
        }, new OptionInstance.Enum(Arrays.asList(ChatVisiblity.values()), Codec.INT.xmap(ChatVisiblity::byId, ChatVisiblity::getId)), ChatVisiblity.FULL, (chatVisiblity) -> {
        });
        this.chatOpacity = new OptionInstance("options.chat.opacity", OptionInstance.noTooltip(), (double_) -> {
            return percentValueLabel(this.chatOpacity().getCaption(), double_ * 0.9 + 0.1);
        }, OptionInstance.UnitDouble.INSTANCE, 1.0, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatLineSpacing = new OptionInstance("options.chat.line_spacing", OptionInstance.noTooltip(), (double_) -> {
            return percentValueLabel(this.chatLineSpacing().getCaption(), double_);
        }, OptionInstance.UnitDouble.INSTANCE, 0.0, (double_) -> {
        });
        this.textBackgroundOpacity = new OptionInstance("options.accessibility.text_background_opacity", OptionInstance.noTooltip(), (double_) -> {
            return percentValueLabel(this.textBackgroundOpacity().getCaption(), double_);
        }, OptionInstance.UnitDouble.INSTANCE, 0.5, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.pauseOnLostFocus = true;
        this.modelParts = EnumSet.allOf(PlayerModelPart.class);
        this.mainHand = new OptionInstance("options.mainHand", OptionInstance.noTooltip(), HumanoidArm::getName, new OptionInstance.Enum(Arrays.asList(HumanoidArm.values()), Codec.STRING.xmap((string) -> {
            return "left".equals(string) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        }, (humanoidArm) -> {
            return humanoidArm == HumanoidArm.LEFT ? "left" : "right";
        })), HumanoidArm.RIGHT, (humanoidArm) -> {
            this.broadcastOptions();
        });
        this.heldItemTooltips = true;
        this.chatScale = new OptionInstance("options.chat.scale", OptionInstance.noTooltip(), (double_) -> {
            return (Component)(double_ == 0.0 ? CommonComponents.optionStatus(this.chatScale().getCaption(), false) : percentValueLabel(this.chatScale().getCaption(), double_));
        }, OptionInstance.UnitDouble.INSTANCE, 0.0, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatWidth = new OptionInstance("options.chat.width", OptionInstance.noTooltip(), (double_) -> {
            return pixelValueLabel(this.chatWidth().getCaption(), ChatComponent.getWidth(double_));
        }, OptionInstance.UnitDouble.INSTANCE, 1.0, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatHeightUnfocused = new OptionInstance("options.chat.height.unfocused", OptionInstance.noTooltip(), (double_) -> {
            return pixelValueLabel(this.chatHeightUnfocused().getCaption(), ChatComponent.getHeight(double_));
        }, OptionInstance.UnitDouble.INSTANCE, ChatComponent.defaultUnfocusedPct(), (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatHeightFocused = new OptionInstance("options.chat.height.focused", OptionInstance.noTooltip(), (double_) -> {
            return pixelValueLabel(this.chatHeightFocused().getCaption(), ChatComponent.getHeight(double_));
        }, OptionInstance.UnitDouble.INSTANCE, 1.0, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatDelay = new OptionInstance("options.chat.delay_instant", OptionInstance.noTooltip(), (double_) -> {
            return double_ <= 0.0 ? new TranslatableComponent("options.chat.delay_none") : new TranslatableComponent("options.chat.delay", new Object[]{String.format("%.1f", double_)});
        }, (new OptionInstance.IntRange(0, 60)).xmap((i) -> {
            return (double)i / 10.0;
        }, (double_) -> {
            return (int)(double_ * 10.0);
        }), Codec.doubleRange(0.0, 6.0), 0.0, (double_) -> {
        });
        this.mipmapLevels = new OptionInstance("options.mipmapLevels", OptionInstance.noTooltip(), (integer) -> {
            Component component = this.mipmapLevels().getCaption();
            return (Component)(integer == 0 ? CommonComponents.optionStatus(component, false) : genericValueLabel(component, integer));
        }, new OptionInstance.IntRange(0, 4), 4, (integer) -> {
        });
        this.sourceVolumes = (Object2FloatMap)Util.make(new Object2FloatOpenHashMap(), (object2FloatOpenHashMap) -> {
            object2FloatOpenHashMap.defaultReturnValue(1.0F);
        });
        this.useNativeTransport = true;
        this.attackIndicator = new OptionInstance("options.attackIndicator", OptionInstance.noTooltip(), (attackIndicatorStatus) -> {
            return new TranslatableComponent(attackIndicatorStatus.getKey());
        }, new OptionInstance.Enum(Arrays.asList(AttackIndicatorStatus.values()), Codec.INT.xmap(AttackIndicatorStatus::byId, AttackIndicatorStatus::getId)), AttackIndicatorStatus.CROSSHAIR, (attackIndicatorStatus) -> {
        });
        this.tutorialStep = TutorialSteps.MOVEMENT;
        this.joinedFirstServer = false;
        this.hideBundleTutorial = false;
        this.biomeBlendRadius = new OptionInstance("options.biomeBlendRadius", OptionInstance.noTooltip(), (integer) -> {
            int i = integer * 2 + 1;
            return genericValueLabel(this.biomeBlendRadius().getCaption(), new TranslatableComponent("options.biomeBlendRadius." + i));
        }, new OptionInstance.IntRange(0, 7), 2, (integer) -> {
            Minecraft.getInstance().levelRenderer.allChanged();
        });
        this.mouseWheelSensitivity = new OptionInstance("options.mouseWheelSensitivity", OptionInstance.noTooltip(), (double_) -> {
            return genericValueLabel(this.mouseWheelSensitivity().getCaption(), new TextComponent(String.format("%.2f", double_)));
        }, (new OptionInstance.IntRange(-200, 100)).xmap(Options::logMouse, Options::unlogMouse), Codec.doubleRange(logMouse(-200), logMouse(100)), logMouse(0), (double_) -> {
        });
        this.rawMouseInput = OptionInstance.createBoolean("options.rawMouseInput", true, (boolean_) -> {
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.updateRawMouseInput(boolean_);
            }

        });
        this.glDebugVerbosity = 1;
        this.autoJump = OptionInstance.createBoolean("options.autoJump", true);
        this.autoSuggestions = OptionInstance.createBoolean("options.autoSuggestCommand", true);
        this.chatColors = OptionInstance.createBoolean("options.chat.color", true);
        this.chatLinks = OptionInstance.createBoolean("options.chat.links", true);
        this.chatLinksPrompt = OptionInstance.createBoolean("options.chat.links.prompt", true);
        this.enableVsync = OptionInstance.createBoolean("options.vsync", true, (boolean_) -> {
            if (Minecraft.getInstance().getWindow() != null) {
                Minecraft.getInstance().getWindow().updateVsync(boolean_);
            }

        });
        this.entityShadows = OptionInstance.createBoolean("options.entityShadows", true);
        this.forceUnicodeFont = OptionInstance.createBoolean("options.forceUnicodeFont", false, (boolean_) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null) {
                minecraft.selectMainFont(boolean_);
                minecraft.resizeDisplay();
            }

        });
        this.invertYMouse = OptionInstance.createBoolean("options.invertMouse", false);
        this.discreteMouseScroll = OptionInstance.createBoolean("options.discrete_mouse_scroll", false);
        this.realmsNotifications = OptionInstance.createBoolean("optionss.realmsNotifications", true);
        this.allowServerListing = OptionInstance.createBoolean("options.allowServerListing", (minecraftx) -> {
            List<FormattedCharSequence> list = minecraftx.font.split(ALLOW_SERVER_LISTING_TOOLTIP, 200);
            return (boolean_) -> {
                return list;
            };
        }, true, (boolean_) -> {
            this.broadcastOptions();
        });
        this.reducedDebugInfo = OptionInstance.createBoolean("options.reducedDebugInfo", false);
        this.showSubtitles = OptionInstance.createBoolean("options.showSubtitles", false);
        this.directionalAudio = OptionInstance.createBoolean("options.directionalAudio", (minecraftx) -> {
            List<FormattedCharSequence> list = minecraftx.font.split(DIRECTIONAL_AUDIO_TOOLTIP_ON, 200);
            List<FormattedCharSequence> list2 = minecraftx.font.split(DIRECTIONAL_AUDIO_TOOLTIP_OFF, 200);
            return (boolean_) -> {
                return boolean_ ? list : list2;
            };
        }, false, (boolean_) -> {
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.reload();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        });
        this.backgroundForChatOnly = new OptionInstance("options.accessibility.text_background", OptionInstance.noTooltip(), (boolean_) -> {
            return boolean_ ? new TranslatableComponent("options.accessibility.text_background.chat") : new TranslatableComponent("options.accessibility.text_background.everywhere");
        }, OptionInstance.BOOLEAN_VALUES, true, (boolean_) -> {
        });
        this.touchscreen = OptionInstance.createBoolean("options.touchscreen", false);
        this.fullscreen = OptionInstance.createBoolean("options.fullscreen", false, (boolean_) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getWindow() != null && minecraft.getWindow().isFullscreen() != boolean_) {
                minecraft.getWindow().toggleFullScreen();
                this.fullscreen().set(minecraft.getWindow().isFullscreen());
            }

        });
        this.bobView = OptionInstance.createBoolean("options.viewBobbing", true);
        this.toggleCrouch = new OptionInstance("key.sneak", OptionInstance.noTooltip(), (boolean_) -> {
            return boolean_ ? MOVEMENT_TOGGLE : MOVEMENT_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, (boolean_) -> {
        });
        this.toggleSprint = new OptionInstance("key.sprint", OptionInstance.noTooltip(), (boolean_) -> {
            return boolean_ ? MOVEMENT_TOGGLE : MOVEMENT_HOLD;
        }, OptionInstance.BOOLEAN_VALUES, false, (boolean_) -> {
        });
        this.hideMatchedNames = OptionInstance.createBoolean("options.hideMatchedNames", (minecraftx) -> {
            List<FormattedCharSequence> list = minecraftx.font.split(CHAT_TOOLTIP_HIDE_MATCHED_NAMES, 200);
            return (boolean_) -> {
                return list;
            };
        }, true);
        this.showAutosaveIndicator = OptionInstance.createBoolean("options.autosaveIndicator", true);
        this.keyUp = new KeyMapping("key.forward", 87, "key.categories.movement");
        this.keyLeft = new KeyMapping("key.left", 65, "key.categories.movement");
        this.keyDown = new KeyMapping("key.back", 83, "key.categories.movement");
        this.keyRight = new KeyMapping("key.right", 68, "key.categories.movement");
        this.keyJump = new KeyMapping("key.jump", 32, "key.categories.movement");
        OptionInstance var10006 = this.toggleCrouch;
        Objects.requireNonNull(var10006);
        this.keyShift = new ToggleKeyMapping("key.sneak", 340, "key.categories.movement", var10006::get);
        var10006 = this.toggleSprint;
        Objects.requireNonNull(var10006);
        this.keySprint = new ToggleKeyMapping("key.sprint", 341, "key.categories.movement", var10006::get);
        this.keyInventory = new KeyMapping("key.inventory", 69, "key.categories.inventory");
        this.keySwapOffhand = new KeyMapping("key.swapOffhand", 70, "key.categories.inventory");
        this.keyDrop = new KeyMapping("key.drop", 81, "key.categories.inventory");
        this.keyUse = new KeyMapping("key.use", InputConstants.Type.MOUSE, 1, "key.categories.gameplay");
        this.keyAttack = new KeyMapping("key.attack", InputConstants.Type.MOUSE, 0, "key.categories.gameplay");
        this.keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
        this.keyChat = new KeyMapping("key.chat", 84, "key.categories.multiplayer");
        this.keyPlayerList = new KeyMapping("key.playerlist", 258, "key.categories.multiplayer");
        this.keyCommand = new KeyMapping("key.command", 47, "key.categories.multiplayer");
        this.keySocialInteractions = new KeyMapping("key.socialInteractions", 80, "key.categories.multiplayer");
        this.keyScreenshot = new KeyMapping("key.screenshot", 291, "key.categories.misc");
        this.keyTogglePerspective = new KeyMapping("key.togglePerspective", 294, "key.categories.misc");
        this.keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keyFullscreen = new KeyMapping("key.fullscreen", 300, "key.categories.misc");
        this.keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
        this.keyAdvancements = new KeyMapping("key.advancements", 76, "key.categories.misc");
        this.keyHotbarSlots = new KeyMapping[]{new KeyMapping("key.hotbar.1", 49, "key.categories.inventory"), new KeyMapping("key.hotbar.2", 50, "key.categories.inventory"), new KeyMapping("key.hotbar.3", 51, "key.categories.inventory"), new KeyMapping("key.hotbar.4", 52, "key.categories.inventory"), new KeyMapping("key.hotbar.5", 53, "key.categories.inventory"), new KeyMapping("key.hotbar.6", 54, "key.categories.inventory"), new KeyMapping("key.hotbar.7", 55, "key.categories.inventory"), new KeyMapping("key.hotbar.8", 56, "key.categories.inventory"), new KeyMapping("key.hotbar.9", 57, "key.categories.inventory")};
        this.keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", 67, "key.categories.creative");
        this.keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", 88, "key.categories.creative");
        this.keyMappings = (KeyMapping[])ArrayUtils.addAll((Object[])(new KeyMapping[]{this.keyAttack, this.keyUse, this.keyUp, this.keyLeft, this.keyDown, this.keyRight, this.keyJump, this.keyShift, this.keySprint, this.keyDrop, this.keyInventory, this.keyChat, this.keyPlayerList, this.keyPickItem, this.keyCommand, this.keySocialInteractions, this.keyScreenshot, this.keyTogglePerspective, this.keySmoothCamera, this.keyFullscreen, this.keySpectatorOutlines, this.keySwapOffhand, this.keySaveHotbarActivator, this.keyLoadHotbarActivator, this.keyAdvancements}), (Object[])this.keyHotbarSlots);
        this.cameraType = CameraType.FIRST_PERSON;
        this.lastMpIp = "";
        this.fov = new OptionInstance("options.fov", OptionInstance.noTooltip(), (integer) -> {
            Component component = this.fov().getCaption();
            Component var10000;
            switch (integer) {
                case 70:
                    var10000 = genericValueLabel(component, new TranslatableComponent("options.fov.min"));
                    break;
                case 110:
                    var10000 = genericValueLabel(component, new TranslatableComponent("options.fov.max"));
                    break;
                default:
                    var10000 = genericValueLabel(component, integer);
            }

            return var10000;
        }, new OptionInstance.IntRange(30, 110), Codec.DOUBLE.xmap((double_) -> {
            return (int)(double_ * 40.0 + 70.0);
        }, (integer) -> {
            return ((double)integer - 70.0) / 40.0;
        }), 70, (integer) -> {
            Minecraft.getInstance().levelRenderer.needsUpdate();
        });
        this.screenEffectScale = new OptionInstance("options.screenEffectScale", (minecraftx) -> {
            return (double_) -> {
                return minecraftx.font.split(ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT, 200);
            };
        }, (double_) -> {
            Component component = this.screenEffectScale().getCaption();
            return double_ == 0.0 ? genericValueLabel(component, CommonComponents.OPTION_OFF) : percentValueLabel(component, double_);
        }, OptionInstance.UnitDouble.INSTANCE, 1.0, (double_) -> {
        });
        this.fovEffectScale = new OptionInstance("options.fovEffectScale", (minecraftx) -> {
            return (double_) -> {
                return minecraftx.font.split(ACCESSIBILITY_TOOLTIP_FOV_EFFECT, 200);
            };
        }, (double_) -> {
            Component component = this.fovEffectScale().getCaption();
            return double_ == 0.0 ? genericValueLabel(component, CommonComponents.OPTION_OFF) : percentValueLabel(component, double_);
        }, OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt), Codec.doubleRange(0.0, 1.0), 1.0, (double_) -> {
        });
        this.darknessEffectScale = new OptionInstance("options.darknessEffectScale", (minecraftx) -> {
            return (double_) -> {
                return minecraftx.font.split(ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT, 200);
            };
        }, (double_) -> {
            Component component = this.darknessEffectScale().getCaption();
            return double_ == 0.0 ? genericValueLabel(component, CommonComponents.OPTION_OFF) : percentValueLabel(component, double_);
        }, OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt), 1.0, (double_) -> {
        });
        this.gamma = new OptionInstance("options.gamma", OptionInstance.noTooltip(), (double_) -> {
            Component component = this.gamma().getCaption();
            int i = (int)(double_ * 100.0);
            if (i == 0) {
                return genericValueLabel(component, new TranslatableComponent("options.gamma.min"));
            } else if (i == 50) {
                return genericValueLabel(component, new TranslatableComponent("options.gamma.default"));
            } else {
                return i == 100 ? genericValueLabel(component, new TranslatableComponent("options.gamma.max")) : genericValueLabel(component, i);
            }
        }, OptionInstance.UnitDouble.INSTANCE, 0.5, (double_) -> {
        });
        this.guiScale = new OptionInstance("options.guiScale", OptionInstance.noTooltip(), (integer) -> {
            return (Component)(integer == 0 ? new TranslatableComponent("options.guiScale.auto") : new TextComponent(Integer.toString(integer)));
        }, OptionInstance.clampingLazyMax(0, () -> {
            Minecraft minecraft = Minecraft.getInstance();
            return !minecraft.isRunning() ? 2147483646 : minecraft.getWindow().calculateScale(0, minecraft.isEnforceUnicode());
        }), 0, (integer) -> {
        });
        this.particles = new OptionInstance("options.particles", OptionInstance.noTooltip(), (particleStatus) -> {
            return new TranslatableComponent(particleStatus.getKey());
        }, new OptionInstance.Enum(Arrays.asList(ParticleStatus.values()), Codec.INT.xmap(ParticleStatus::byId, ParticleStatus::getId)), ParticleStatus.ALL, (particleStatus) -> {
        });
        this.narrator = new OptionInstance("options.narrator", OptionInstance.noTooltip(), (narratorStatus) -> {
            return (Component)(NarratorChatListener.INSTANCE.isActive() ? narratorStatus.getName() : new TranslatableComponent("options.narrator.notavailable"));
        }, new OptionInstance.Enum(Arrays.asList(NarratorStatus.values()), Codec.INT.xmap(NarratorStatus::byId, NarratorStatus::getId)), NarratorStatus.OFF, (narratorStatus) -> {
            NarratorChatListener.INSTANCE.updateNarratorStatus(narratorStatus);
        });
        this.languageCode = "en_us";
        this.soundDevice = new OptionInstance("options.audioDevice", OptionInstance.noTooltip(), (string) -> {
            if ("".equals(string)) {
                return new TranslatableComponent("options.audioDevice.default");
            } else {
                return string.startsWith("OpenAL Soft on ") ? new TextComponent(string.substring(SoundEngine.OPEN_AL_SOFT_PREFIX_LENGTH)) : new TextComponent(string);
            }
        }, new OptionInstance.LazyEnum(() -> {
            return Stream.concat(Stream.of(""), Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().stream()).toList();
        }, (string) -> {
            return Minecraft.getInstance().isRunning() && string != "" && !Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().contains(string) ? Optional.empty() : Optional.of(string);
        }, Codec.STRING), "", (string) -> {
            SoundManager soundManager = Minecraft.getInstance().getSoundManager();
            soundManager.reload();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        });
        this.minecraft = minecraft;
        this.optionsFile = new File(file, "options.txt");
        boolean bl = minecraft.is64Bit();
        boolean bl2 = bl && Runtime.getRuntime().maxMemory() >= 1000000000L;
        this.renderDistance = new OptionInstance("options.renderDistance", OptionInstance.noTooltip(), (integer) -> {
            return genericValueLabel(this.renderDistance().getCaption(), new TranslatableComponent("options.chunks", new Object[]{integer}));
        }, new OptionInstance.IntRange(2, bl2 ? 32 : 16), bl ? 12 : 8, (integer) -> {
            Minecraft.getInstance().levelRenderer.needsUpdate();
        });
        this.simulationDistance = new OptionInstance("options.simulationDistance", OptionInstance.noTooltip(), (integer) -> {
            return genericValueLabel(this.simulationDistance().getCaption(), new TranslatableComponent("options.chunks", new Object[]{integer}));
        }, new OptionInstance.IntRange(5, bl2 ? 32 : 16), bl ? 12 : 8, (integer) -> {
        });
        this.syncWrites = Util.getPlatform() == Util.OS.WINDOWS;
        this.load();
    }

    public float getBackgroundOpacity(float f) {
        return (Boolean)this.backgroundForChatOnly.get() ? f : ((Double)this.textBackgroundOpacity().get()).floatValue();
    }

    public int getBackgroundColor(float f) {
        return (int)(this.getBackgroundOpacity(f) * 255.0F) << 24 & -16777216;
    }

    public int getBackgroundColor(int i) {
        return (Boolean)this.backgroundForChatOnly.get() ? i : (int)((Double)this.textBackgroundOpacity.get() * 255.0) << 24 & -16777216;
    }

    public void setKey(KeyMapping keyMapping, InputConstants.Key key) {
        keyMapping.setKey(key);
        this.save();
    }

    private void processOptions(FieldAccess fieldAccess) {
        fieldAccess.process("autoJump", this.autoJump);
        fieldAccess.process("autoSuggestions", this.autoSuggestions);
        fieldAccess.process("chatColors", this.chatColors);
        fieldAccess.process("chatLinks", this.chatLinks);
        fieldAccess.process("chatLinksPrompt", this.chatLinksPrompt);
        fieldAccess.process("enableVsync", this.enableVsync);
        fieldAccess.process("entityShadows", this.entityShadows);
        fieldAccess.process("forceUnicodeFont", this.forceUnicodeFont);
        fieldAccess.process("discrete_mouse_scroll", this.discreteMouseScroll);
        fieldAccess.process("invertYMouse", this.invertYMouse);
        fieldAccess.process("realmsNotifications", this.realmsNotifications);
        fieldAccess.process("reducedDebugInfo", this.reducedDebugInfo);
        fieldAccess.process("showSubtitles", this.showSubtitles);
        fieldAccess.process("directionalAudio", this.directionalAudio);
        fieldAccess.process("touchscreen", this.touchscreen);
        fieldAccess.process("fullscreen", this.fullscreen);
        fieldAccess.process("bobView", this.bobView);
        fieldAccess.process("toggleCrouch", this.toggleCrouch);
        fieldAccess.process("toggleSprint", this.toggleSprint);
        fieldAccess.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
        fieldAccess.process("hideLightningFlashes", this.hideLightningFlash);
        fieldAccess.process("mouseSensitivity", this.sensitivity);
        fieldAccess.process("fov", this.fov);
        fieldAccess.process("screenEffectScale", this.screenEffectScale);
        fieldAccess.process("fovEffectScale", this.fovEffectScale);
        fieldAccess.process("gamma", this.gamma);
        fieldAccess.process("renderDistance", this.renderDistance);
        fieldAccess.process("simulationDistance", this.simulationDistance);
        fieldAccess.process("entityDistanceScaling", this.entityDistanceScaling);
        fieldAccess.process("guiScale", this.guiScale);
        fieldAccess.process("particles", this.particles);
        fieldAccess.process("maxFps", this.framerateLimit);
        fieldAccess.process("graphicsMode", this.graphicsMode);
        fieldAccess.process("ao", this.ambientOcclusion);
        fieldAccess.process("prioritizeChunkUpdates", this.prioritizeChunkUpdates);
        fieldAccess.process("biomeBlendRadius", this.biomeBlendRadius);
        fieldAccess.process("renderClouds", this.cloudStatus);
        List var10003 = this.resourcePacks;
        Function var10004 = Options::readPackList;
        Gson var10005 = GSON;
        Objects.requireNonNull(var10005);
        this.resourcePacks = (List)fieldAccess.process("resourcePacks", var10003, var10004, var10005::toJson);
        var10003 = this.incompatibleResourcePacks;
        var10004 = Options::readPackList;
        var10005 = GSON;
        Objects.requireNonNull(var10005);
        this.incompatibleResourcePacks = (List)fieldAccess.process("incompatibleResourcePacks", var10003, var10004, var10005::toJson);
        this.lastMpIp = fieldAccess.process("lastServer", this.lastMpIp);
        this.languageCode = fieldAccess.process("lang", this.languageCode);
        fieldAccess.process("soundDevice", this.soundDevice);
        fieldAccess.process("chatVisibility", this.chatVisibility);
        fieldAccess.process("chatOpacity", this.chatOpacity);
        fieldAccess.process("chatLineSpacing", this.chatLineSpacing);
        fieldAccess.process("textBackgroundOpacity", this.textBackgroundOpacity);
        fieldAccess.process("backgroundForChatOnly", this.backgroundForChatOnly);
        this.hideServerAddress = fieldAccess.process("hideServerAddress", this.hideServerAddress);
        this.advancedItemTooltips = fieldAccess.process("advancedItemTooltips", this.advancedItemTooltips);
        this.pauseOnLostFocus = fieldAccess.process("pauseOnLostFocus", this.pauseOnLostFocus);
        this.overrideWidth = fieldAccess.process("overrideWidth", this.overrideWidth);
        this.overrideHeight = fieldAccess.process("overrideHeight", this.overrideHeight);
        this.heldItemTooltips = fieldAccess.process("heldItemTooltips", this.heldItemTooltips);
        fieldAccess.process("chatHeightFocused", this.chatHeightFocused);
        fieldAccess.process("chatDelay", this.chatDelay);
        fieldAccess.process("chatHeightUnfocused", this.chatHeightUnfocused);
        fieldAccess.process("chatScale", this.chatScale);
        fieldAccess.process("chatWidth", this.chatWidth);
        fieldAccess.process("mipmapLevels", this.mipmapLevels);
        this.useNativeTransport = fieldAccess.process("useNativeTransport", this.useNativeTransport);
        fieldAccess.process("mainHand", this.mainHand);
        fieldAccess.process("attackIndicator", this.attackIndicator);
        fieldAccess.process("narrator", this.narrator);
        this.tutorialStep = (TutorialSteps)fieldAccess.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, TutorialSteps::getName);
        fieldAccess.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
        fieldAccess.process("rawMouseInput", this.rawMouseInput);
        this.glDebugVerbosity = fieldAccess.process("glDebugVerbosity", this.glDebugVerbosity);
        this.skipMultiplayerWarning = fieldAccess.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
        this.skipRealms32bitWarning = fieldAccess.process("skipRealms32bitWarning", this.skipRealms32bitWarning);
        fieldAccess.process("hideMatchedNames", this.hideMatchedNames);
        this.joinedFirstServer = fieldAccess.process("joinedFirstServer", this.joinedFirstServer);
        this.hideBundleTutorial = fieldAccess.process("hideBundleTutorial", this.hideBundleTutorial);
        this.syncWrites = fieldAccess.process("syncChunkWrites", this.syncWrites);
        fieldAccess.process("showAutosaveIndicator", this.showAutosaveIndicator);
        fieldAccess.process("allowServerListing", this.allowServerListing);
        KeyMapping[] var2 = this.keyMappings;
        int var3 = var2.length;

        int var4;
        for(var4 = 0; var4 < var3; ++var4) {
            KeyMapping keyMapping = var2[var4];
            String string = keyMapping.saveString();
            String string2 = fieldAccess.process("key_" + keyMapping.getName(), string);
            if (!string.equals(string2)) {
                keyMapping.setKey(InputConstants.getKey(string2));
            }
        }

        SoundSource[] var8 = SoundSource.values();
        var3 = var8.length;

        for(var4 = 0; var4 < var3; ++var4) {
            SoundSource soundSource = var8[var4];
            this.sourceVolumes.computeFloat(soundSource, (soundSourcex, float_) -> {
                return fieldAccess.process("soundCategory_" + soundSourcex.getName(), float_ != null ? float_ : 1.0F);
            });
        }

        PlayerModelPart[] var9 = PlayerModelPart.values();
        var3 = var9.length;

        for(var4 = 0; var4 < var3; ++var4) {
            PlayerModelPart playerModelPart = var9[var4];
            boolean bl = this.modelParts.contains(playerModelPart);
            boolean bl2 = fieldAccess.process("modelPart_" + playerModelPart.getId(), bl);
            if (bl2 != bl) {
                this.setModelPart(playerModelPart, bl2);
            }
        }

    }

    public void load() {
        try {
            if (!this.optionsFile.exists()) {
                return;
            }

            this.sourceVolumes.clear();
            CompoundTag compoundTag = new CompoundTag();
            BufferedReader bufferedReader = Files.newReader(this.optionsFile, Charsets.UTF_8);

            try {
                bufferedReader.lines().forEach((string) -> {
                    try {
                        Iterator<String> iterator = OPTION_SPLITTER.split(string).iterator();
                        compoundTag.putString((String)iterator.next(), (String)iterator.next());
                    } catch (Exception var3) {
                        LOGGER.warn((String)"Skipping bad option: {}", (Object)string);
                    }

                });
            } catch (Throwable var6) {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                    }
                }

                throw var6;
            }

            if (bufferedReader != null) {
                bufferedReader.close();
            }

            final CompoundTag compoundTag2 = this.dataFix(compoundTag);
            if (!compoundTag2.contains("graphicsMode") && compoundTag2.contains("fancyGraphics")) {
                if (isTrue(compoundTag2.getString("fancyGraphics"))) {
                    this.graphicsMode.set(GraphicsStatus.FANCY);
                } else {
                    this.graphicsMode.set(GraphicsStatus.FAST);
                }
            }

            this.processOptions(new FieldAccess() {
                @Nullable
                private String getValueOrNull(String string) {
                    return compoundTag2.contains(string) ? compoundTag2.getString(string) : null;
                }

                public <T> void process(String string, OptionInstance<T> optionInstance) {
                    String string2 = this.getValueOrNull(string);
                    if (string2 != null) {
                        JsonReader jsonReader = new JsonReader(new StringReader(string2.isEmpty() ? "\"\"" : string2));
                        JsonElement jsonElement = JsonParser.parseReader(jsonReader);
                        DataResult<T> dataResult = optionInstance.codec().parse(JsonOps.INSTANCE, jsonElement);
                        dataResult.error().ifPresent((partialResult) -> {
                            Options.LOGGER.error("Error parsing option value " + string2 + " for option " + optionInstance + ": " + partialResult.message());
                        });
                        Optional var10000 = dataResult.result();
                        Objects.requireNonNull(optionInstance);
                        var10000.ifPresent(optionInstance::set);
                    }

                }

                public int process(String string, int i) {
                    String string2 = this.getValueOrNull(string);
                    if (string2 != null) {
                        try {
                            return Integer.parseInt(string2);
                        } catch (NumberFormatException var5) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", string, string2, var5);
                        }
                    }

                    return i;
                }

                public boolean process(String string, boolean bl) {
                    String string2 = this.getValueOrNull(string);
                    return string2 != null ? Options.isTrue(string2) : bl;
                }

                public String process(String string, String string2) {
                    return (String)MoreObjects.firstNonNull(this.getValueOrNull(string), string2);
                }

                public float process(String string, float f) {
                    String string2 = this.getValueOrNull(string);
                    if (string2 != null) {
                        if (Options.isTrue(string2)) {
                            return 1.0F;
                        }

                        if (Options.isFalse(string2)) {
                            return 0.0F;
                        }

                        try {
                            return Float.parseFloat(string2);
                        } catch (NumberFormatException var5) {
                            Options.LOGGER.warn("Invalid floating point value for option {} = {}", string, string2, var5);
                        }
                    }

                    return f;
                }

                public <T> T process(String string, T object, Function<String, T> function, Function<T, String> function2) {
                    String string2 = this.getValueOrNull(string);
                    return string2 == null ? object : function.apply(string2);
                }
            });
            if (compoundTag2.contains("fullscreenResolution")) {
                this.fullscreenVideoModeString = compoundTag2.getString("fullscreenResolution");
            }

            if (this.minecraft.getWindow() != null) {
                this.minecraft.getWindow().setFramerateLimit((Integer)this.framerateLimit.get());
            }

            KeyMapping.resetMapping();
        } catch (Exception var7) {
            LOGGER.error((String)"Failed to load options", (Throwable)var7);
        }

    }

    static boolean isTrue(String string) {
        return "true".equals(string);
    }

    static boolean isFalse(String string) {
        return "false".equals(string);
    }

    private CompoundTag dataFix(CompoundTag compoundTag) {
        int i = 0;

        try {
            i = Integer.parseInt(compoundTag.getString("version"));
        } catch (RuntimeException var4) {
        }

        return NbtUtils.update(this.minecraft.getFixerUpper(), DataFixTypes.OPTIONS, compoundTag, i);
    }

    public void save() {
        try {
            final PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8));

            try {
                printWriter.println("version:" + SharedConstants.getCurrentVersion().getWorldVersion());
                this.processOptions(new FieldAccess() {
                    public void writePrefix(String string) {
                        printWriter.print(string);
                        printWriter.print(':');
                    }

                    public <T> void process(String string, OptionInstance<T> optionInstance) {
                        DataResult<JsonElement> dataResult = optionInstance.codec().encodeStart(JsonOps.INSTANCE, optionInstance.get());
                        dataResult.error().ifPresent((partialResult) -> {
                            Options.LOGGER.error("Error saving option " + optionInstance + ": " + partialResult);
                        });
                        dataResult.result().ifPresent((jsonElement) -> {
                            this.writePrefix(string);
                            printWriter.println(Options.GSON.toJson(jsonElement));
                        });
                    }

                    public int process(String string, int i) {
                        this.writePrefix(string);
                        printWriter.println(i);
                        return i;
                    }

                    public boolean process(String string, boolean bl) {
                        this.writePrefix(string);
                        printWriter.println(bl);
                        return bl;
                    }

                    public String process(String string, String string2) {
                        this.writePrefix(string);
                        printWriter.println(string2);
                        return string2;
                    }

                    public float process(String string, float f) {
                        this.writePrefix(string);
                        printWriter.println(f);
                        return f;
                    }

                    public <T> T process(String string, T object, Function<String, T> function, Function<T, String> function2) {
                        this.writePrefix(string);
                        printWriter.println((String)function2.apply(object));
                        return object;
                    }
                });
                if (this.minecraft.getWindow().getPreferredFullscreenVideoMode().isPresent()) {
                    printWriter.println("fullscreenResolution:" + ((VideoMode)this.minecraft.getWindow().getPreferredFullscreenVideoMode().get()).write());
                }
            } catch (Throwable var5) {
                try {
                    printWriter.close();
                } catch (Throwable var4) {
                    var5.addSuppressed(var4);
                }

                throw var5;
            }

            printWriter.close();
        } catch (Exception var6) {
            LOGGER.error((String)"Failed to save options", (Throwable)var6);
        }

        this.broadcastOptions();
    }

    public float getSoundSourceVolume(SoundSource soundSource) {
        return this.sourceVolumes.getFloat(soundSource);
    }

    public void setSoundCategoryVolume(SoundSource soundSource, float f) {
        this.sourceVolumes.put(soundSource, f);
        this.minecraft.getSoundManager().updateSourceVolume(soundSource, f);
    }

    public void broadcastOptions() {
        if (this.minecraft.player != null) {
            int i = 0;

            PlayerModelPart playerModelPart;
            for(Iterator var2 = this.modelParts.iterator(); var2.hasNext(); i |= playerModelPart.getMask()) {
                playerModelPart = (PlayerModelPart)var2.next();
            }

            this.minecraft.player.connection.send((Packet)(new ServerboundClientInformationPacket(this.languageCode, (Integer)this.renderDistance.get(), (ChatVisiblity)this.chatVisibility.get(), (Boolean)this.chatColors.get(), i, (HumanoidArm)this.mainHand.get(), this.minecraft.isTextFilteringEnabled(), (Boolean)this.allowServerListing.get())));
        }

    }

    private void setModelPart(PlayerModelPart playerModelPart, boolean bl) {
        if (bl) {
            this.modelParts.add(playerModelPart);
        } else {
            this.modelParts.remove(playerModelPart);
        }

    }

    public boolean isModelPartEnabled(PlayerModelPart playerModelPart) {
        return this.modelParts.contains(playerModelPart);
    }

    public void toggleModelPart(PlayerModelPart playerModelPart, boolean bl) {
        this.setModelPart(playerModelPart, bl);
        this.broadcastOptions();
    }

    public CloudStatus getCloudsType() {
        return this.getEffectiveRenderDistance() >= 4 ? (CloudStatus)this.cloudStatus.get() : CloudStatus.OFF;
    }

    public boolean useNativeTransport() {
        return this.useNativeTransport;
    }

    public void loadSelectedResourcePacks(PackRepository packRepository) {
        Set<String> set = Sets.newLinkedHashSet();
        Iterator<String> iterator = this.resourcePacks.iterator();

        while(true) {
            while(iterator.hasNext()) {
                String string = (String)iterator.next();
                Pack pack = packRepository.getPack(string);
                if (pack == null && !string.startsWith("file/")) {
                    pack = packRepository.getPack("file/" + string);
                }

                if (pack == null) {
                    LOGGER.warn((String)"Removed resource pack {} from options because it doesn't seem to exist anymore", (Object)string);
                    iterator.remove();
                } else if (!pack.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(string)) {
                    LOGGER.warn((String)"Removed resource pack {} from options because it is no longer compatible", (Object)string);
                    iterator.remove();
                } else if (pack.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains(string)) {
                    LOGGER.info((String)"Removed resource pack {} from incompatibility list because it's now compatible", (Object)string);
                    this.incompatibleResourcePacks.remove(string);
                } else {
                    set.add(pack.getId());
                }
            }

            packRepository.setSelected(set);
            return;
        }
    }

    public CameraType getCameraType() {
        return this.cameraType;
    }

    public void setCameraType(CameraType cameraType) {
        this.cameraType = cameraType;
    }

    private static List<String> readPackList(String string) {
        List<String> list = (List)GsonHelper.fromJson(GSON, string, RESOURCE_PACK_TYPE);
        return (List)(list != null ? list : Lists.newArrayList());
    }

    public File getFile() {
        return this.optionsFile;
    }

    public String dumpOptionsForReport() {
        Stream<Pair<String, Object>> stream = Stream.builder().add(Pair.of("ao", this.ambientOcclusion.get())).add(Pair.of("biomeBlendRadius", this.biomeBlendRadius.get())).add(Pair.of("enableVsync", this.enableVsync.get())).add(Pair.of("entityDistanceScaling", this.entityDistanceScaling.get())).add(Pair.of("entityShadows", this.entityShadows.get())).add(Pair.of("forceUnicodeFont", this.forceUnicodeFont.get())).add(Pair.of("fov", this.fov.get())).add(Pair.of("fovEffectScale", this.fovEffectScale.get())).add(Pair.of("prioritizeChunkUpdates", this.prioritizeChunkUpdates.get())).add(Pair.of("fullscreen", this.fullscreen.get())).add(Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString))).add(Pair.of("gamma", this.gamma.get())).add(Pair.of("glDebugVerbosity", this.glDebugVerbosity)).add(Pair.of("graphicsMode", this.graphicsMode.get())).add(Pair.of("guiScale", this.guiScale.get())).add(Pair.of("maxFps", this.framerateLimit.get())).add(Pair.of("mipmapLevels", this.mipmapLevels.get())).add(Pair.of("narrator", this.narrator.get())).add(Pair.of("overrideHeight", this.overrideHeight)).add(Pair.of("overrideWidth", this.overrideWidth)).add(Pair.of("particles", this.particles.get())).add(Pair.of("reducedDebugInfo", this.reducedDebugInfo.get())).add(Pair.of("renderClouds", this.cloudStatus.get())).add(Pair.of("renderDistance", this.renderDistance.get())).add(Pair.of("simulationDistance", this.simulationDistance.get())).add(Pair.of("resourcePacks", this.resourcePacks)).add(Pair.of("screenEffectScale", this.screenEffectScale.get())).add(Pair.of("syncChunkWrites", this.syncWrites)).add(Pair.of("useNativeTransport", this.useNativeTransport)).add(Pair.of("soundDevice", this.soundDevice.get())).build();
        return (String)stream.map((pair) -> {
            String var10000 = (String)pair.getFirst();
            return var10000 + ": " + pair.getSecond();
        }).collect(Collectors.joining(System.lineSeparator()));
    }

    public void setServerRenderDistance(int i) {
        this.serverRenderDistance = i;
    }

    public int getEffectiveRenderDistance() {
        return this.serverRenderDistance > 0 ? Math.min((Integer)this.renderDistance.get(), this.serverRenderDistance) : (Integer)this.renderDistance.get();
    }

    private static Component pixelValueLabel(Component component, int i) {
        return new TranslatableComponent("options.pixel_value", new Object[]{component, i});
    }

    private static Component percentValueLabel(Component component, double d) {
        return new TranslatableComponent("options.percent_value", new Object[]{component, (int)(d * 100.0)});
    }

    public static Component genericValueLabel(Component component, Component component2) {
        return new TranslatableComponent("options.generic_value", new Object[]{component, component2});
    }

    public static Component genericValueLabel(Component component, int i) {
        return genericValueLabel(component, new TextComponent(Integer.toString(i)));
    }

    static {
        GRAPHICS_TOOLTIP_FABULOUS = new TranslatableComponent("options.graphics.fabulous.tooltip", new Object[]{(new TranslatableComponent("options.graphics.fabulous")).withStyle(ChatFormatting.ITALIC)});
        GRAPHICS_TOOLTIP_FANCY = new TranslatableComponent("options.graphics.fancy.tooltip");
        PRIORITIZE_CHUNK_TOOLTIP_NONE = new TranslatableComponent("options.prioritizeChunkUpdates.none.tooltip");
        PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = new TranslatableComponent("options.prioritizeChunkUpdates.byPlayer.tooltip");
        PRIORITIZE_CHUNK_TOOLTIP_NEARBY = new TranslatableComponent("options.prioritizeChunkUpdates.nearby.tooltip");
        ALLOW_SERVER_LISTING_TOOLTIP = new TranslatableComponent("options.allowServerListing.tooltip");
        DIRECTIONAL_AUDIO_TOOLTIP_ON = new TranslatableComponent("options.directionalAudio.on.tooltip");
        DIRECTIONAL_AUDIO_TOOLTIP_OFF = new TranslatableComponent("options.directionalAudio.off.tooltip");
        MOVEMENT_TOGGLE = new TranslatableComponent("options.key.toggle");
        MOVEMENT_HOLD = new TranslatableComponent("options.key.hold");
        CHAT_TOOLTIP_HIDE_MATCHED_NAMES = new TranslatableComponent("options.hideMatchedNames.tooltip");
        ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT = new TranslatableComponent("options.screenEffectScale.tooltip");
        ACCESSIBILITY_TOOLTIP_FOV_EFFECT = new TranslatableComponent("options.fovEffectScale.tooltip");
        ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT = new TranslatableComponent("options.darknessEffectScale.tooltip");
    }

    @Environment(EnvType.CLIENT)
    private interface FieldAccess {
        <T> void process(String var1, OptionInstance<T> var2);

        int process(String var1, int var2);

        boolean process(String var1, boolean var2);

        String process(String var1, String var2);

        float process(String var1, float var2);

        <T> T process(String var1, T var2, Function<String, T> var3, Function<T, String> var4);
    }
}

