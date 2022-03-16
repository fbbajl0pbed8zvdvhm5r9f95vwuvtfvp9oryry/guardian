package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Options {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final TypeToken<List<String>> RESOURCE_PACK_TYPE = new TypeToken<List<String>>() {
    };
    public static final int RENDER_DISTANCE_TINY = 2;
    public static final int RENDER_DISTANCE_SHORT = 4;
    public static final int RENDER_DISTANCE_NORMAL = 8;
    public static final int RENDER_DISTANCE_FAR = 12;
    public static final int RENDER_DISTANCE_REALLY_FAR = 16;
    public static final int RENDER_DISTANCE_EXTREME = 32;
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
    public double sensitivity = 0.5;
    public int renderDistance;
    public int simulationDistance;
    private int serverRenderDistance = 0;
    public float entityDistanceScaling = 1.0F;
    public int framerateLimit = 120;
    public CloudStatus renderClouds;
    public GraphicsStatus graphicsMode;
    private final OptionInstance<AmbientOcclusionStatus> ambientOcclusion;
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE = new TranslatableComponent("options.prioritizeChunkUpdates.none.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = new TranslatableComponent("options.prioritizeChunkUpdates.byPlayer.tooltip");
    private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY = new TranslatableComponent("options.prioritizeChunkUpdates.nearby.tooltip");
    private final OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates;
    public List<String> resourcePacks;
    public List<String> incompatibleResourcePacks;
    public ChatVisiblity chatVisibility;
    public double chatOpacity;
    public double chatLineSpacing;
    public double textBackgroundOpacity;
    @Nullable
    public String fullscreenVideoModeString;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus;
    private final Set<PlayerModelPart> modelParts;
    public HumanoidArm mainHand;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips;
    public double chatScale;
    public double chatWidth;
    private final OptionInstance<Double> chatHeightUnfocused;
    private final OptionInstance<Double> chatHeightFocused;
    public double chatDelay;
    public int mipmapLevels;
    private final Object2FloatMap<SoundSource> sourceVolumes;
    public boolean useNativeTransport;
    public AttackIndicatorStatus attackIndicator;
    public TutorialSteps tutorialStep;
    public boolean joinedFirstServer;
    public boolean hideBundleTutorial;
    private final OptionInstance<Integer> biomeBlendRadius;
    private final OptionInstance<Double> mouseWheelSensitivity;
    private final OptionInstance<Boolean> rawMouseInput;
    public int glDebugVerbosity;
    public boolean autoJump;
    public boolean autoSuggestions;
    public boolean chatColors;
    public boolean chatLinks;
    public boolean chatLinksPrompt;
    public boolean enableVsync;
    public boolean entityShadows;
    public boolean forceUnicodeFont;
    public boolean invertYMouse;
    public boolean discreteMouseScroll;
    public boolean realmsNotifications;
    public boolean allowServerListing;
    public boolean reducedDebugInfo;
    public boolean showSubtitles;
    public boolean directionalAudio;
    public boolean backgroundForChatOnly;
    public boolean touchscreen;
    public boolean fullscreen;
    public boolean bobView;
    public boolean toggleCrouch;
    public boolean toggleSprint;
    public boolean skipMultiplayerWarning;
    public boolean skipRealms32bitWarning;
    public boolean hideMatchedNames;
    public boolean showAutosaveIndicator;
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
    public Difficulty difficulty;
    public boolean hideGui;
    private CameraType cameraType;
    public boolean renderDebug;
    public boolean renderDebugCharts;
    public boolean renderFpsChart;
    public String lastMpIp;
    public boolean smoothCamera;
    private final OptionInstance<Integer> fov;
    public float screenEffectScale;
    public float fovEffectScale;
    public double gamma;
    public int guiScale;
    public ParticleStatus particles;
    public NarratorStatus narratorStatus;
    public String languageCode;
    public String soundDevice;
    public boolean syncWrites;

    public OptionInstance<Boolean> darkMojangStudiosBackground() {
        return this.darkMojangStudiosBackground;
    }

    public OptionInstance<Boolean> hideLightningFlash() {
        return this.hideLightningFlash;
    }

    public OptionInstance<AmbientOcclusionStatus> ambientOcclusion() {
        return this.ambientOcclusion;
    }

    public OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates() {
        return this.prioritizeChunkUpdates;
    }

    public OptionInstance<Double> chatHeightUnfocused() {
        return this.chatHeightUnfocused;
    }

    public OptionInstance<Double> chatHeightFocused() {
        return this.chatHeightFocused;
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

    public OptionInstance<Integer> fov() {
        return this.fov;
    }

    public Options(Minecraft minecraft, File file) {
        this.renderClouds = CloudStatus.FANCY;
        this.graphicsMode = GraphicsStatus.FANCY;
        this.ambientOcclusion = new OptionInstance("options.ao", Option.noTooltip(), (ambientOcclusionStatus) -> {
            return new TranslatableComponent(ambientOcclusionStatus.getKey());
        }, new OptionInstance.Enum(Arrays.asList(AmbientOcclusionStatus.values())), AmbientOcclusionStatus.MAX, (ambientOcclusionStatus) -> {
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
        }, new OptionInstance.Enum(Arrays.asList(PrioritizeChunkUpdates.values())), PrioritizeChunkUpdates.NONE, (prioritizeChunkUpdates) -> {
        });
        this.resourcePacks = Lists.newArrayList();
        this.incompatibleResourcePacks = Lists.newArrayList();
        this.chatVisibility = ChatVisiblity.FULL;
        this.chatOpacity = 1.0;
        this.textBackgroundOpacity = 0.5;
        this.pauseOnLostFocus = true;
        this.modelParts = EnumSet.allOf(PlayerModelPart.class);
        this.mainHand = HumanoidArm.RIGHT;
        this.heldItemTooltips = true;
        this.chatScale = 1.0;
        this.chatWidth = 1.0;
        this.chatHeightUnfocused = new OptionInstance("options.chat.height.unfocused", Option.noTooltip(), (double_) -> {
            return pixelValueLabel(this.chatHeightUnfocused().getCaption(), ChatComponent.getHeight(double_));
        }, OptionInstance.UnitDouble.INSTANCE, ChatComponent.defaultUnfocusedPct(), (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.chatHeightFocused = new OptionInstance("options.chat.height.focused", Option.noTooltip(), (double_) -> {
            return pixelValueLabel(this.chatHeightFocused().getCaption(), ChatComponent.getHeight(double_));
        }, OptionInstance.UnitDouble.INSTANCE, 1.0, (double_) -> {
            Minecraft.getInstance().gui.getChat().rescaleChat();
        });
        this.mipmapLevels = 4;
        this.sourceVolumes = (Object2FloatMap)Util.make(new Object2FloatOpenHashMap(), (object2FloatOpenHashMap) -> {
            object2FloatOpenHashMap.defaultReturnValue(1.0F);
        });
        this.useNativeTransport = true;
        this.attackIndicator = AttackIndicatorStatus.CROSSHAIR;
        this.tutorialStep = TutorialSteps.MOVEMENT;
        this.joinedFirstServer = false;
        this.hideBundleTutorial = false;
        this.biomeBlendRadius = new OptionInstance("options.biomeBlendRadius", Option.noTooltip(), (integer) -> {
            int i = integer * 2 + 1;
            return genericValueLabel(this.biomeBlendRadius().getCaption(), new TranslatableComponent("options.biomeBlendRadius." + i));
        }, new OptionInstance.IntRange(0, 7), 2, (integer) -> {
            Minecraft.getInstance().levelRenderer.allChanged();
        });
        this.mouseWheelSensitivity = new OptionInstance("options.mouseWheelSensitivity", Option.noTooltip(), (double_) -> {
            return genericValueLabel(this.mouseWheelSensitivity().getCaption(), new TextComponent(String.format("%.2f", double_)));
        }, (new OptionInstance.IntRange(-200, 100)).xmap(Options::logMouse, Options::unlogMouse), logMouse(0), (double_) -> {
        });
        this.rawMouseInput = OptionInstance.createBoolean("options.rawMouseInput", true, (boolean_) -> {
            Window window = Minecraft.getInstance().getWindow();
            if (window != null) {
                window.updateRawMouseInput(boolean_);
            }

        });
        this.glDebugVerbosity = 1;
        this.autoJump = true;
        this.autoSuggestions = true;
        this.chatColors = true;
        this.chatLinks = true;
        this.chatLinksPrompt = true;
        this.enableVsync = true;
        this.entityShadows = true;
        this.realmsNotifications = true;
        this.allowServerListing = true;
        this.backgroundForChatOnly = true;
        this.bobView = true;
        this.hideMatchedNames = true;
        this.showAutosaveIndicator = true;
        this.keyUp = new KeyMapping("key.forward", 87, "key.categories.movement");
        this.keyLeft = new KeyMapping("key.left", 65, "key.categories.movement");
        this.keyDown = new KeyMapping("key.back", 83, "key.categories.movement");
        this.keyRight = new KeyMapping("key.right", 68, "key.categories.movement");
        this.keyJump = new KeyMapping("key.jump", 32, "key.categories.movement");
        this.keyShift = new ToggleKeyMapping("key.sneak", 340, "key.categories.movement", () -> {
            return this.toggleCrouch;
        });
        this.keySprint = new ToggleKeyMapping("key.sprint", 341, "key.categories.movement", () -> {
            return this.toggleSprint;
        });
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
        this.difficulty = Difficulty.NORMAL;
        this.cameraType = CameraType.FIRST_PERSON;
        this.lastMpIp = "";
        this.fov = new OptionInstance("options.fov", Option.noTooltip(), (integer) -> {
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
        }, new OptionInstance.IntRange(30, 110), 70, (integer) -> {
            Minecraft.getInstance().levelRenderer.needsUpdate();
        });
        this.screenEffectScale = 1.0F;
        this.fovEffectScale = 1.0F;
        this.particles = ParticleStatus.ALL;
        this.narratorStatus = NarratorStatus.OFF;
        this.languageCode = "en_us";
        this.soundDevice = "";
        this.minecraft = minecraft;
        this.optionsFile = new File(file, "options.txt");
        if (minecraft.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            Option.RENDER_DISTANCE.setMaxValue(32.0F);
            Option.SIMULATION_DISTANCE.setMaxValue(32.0F);
        } else {
            Option.RENDER_DISTANCE.setMaxValue(16.0F);
            Option.SIMULATION_DISTANCE.setMaxValue(16.0F);
        }

        this.renderDistance = minecraft.is64Bit() ? 12 : 8;
        this.simulationDistance = minecraft.is64Bit() ? 12 : 8;
        this.gamma = 0.5;
        this.syncWrites = Util.getPlatform() == Util.OS.WINDOWS;
        this.load();
    }

    public float getBackgroundOpacity(float f) {
        return this.backgroundForChatOnly ? f : (float)this.textBackgroundOpacity;
    }

    public int getBackgroundColor(float f) {
        return (int)(this.getBackgroundOpacity(f) * 255.0F) << 24 & -16777216;
    }

    public int getBackgroundColor(int i) {
        return this.backgroundForChatOnly ? i : (int)(this.textBackgroundOpacity * 255.0) << 24 & -16777216;
    }

    public void setKey(KeyMapping keyMapping, InputConstants.Key key) {
        keyMapping.setKey(key);
        this.save();
    }

    private void processOptions(FieldAccess fieldAccess) {
        this.autoJump = fieldAccess.process("autoJump", this.autoJump);
        this.autoSuggestions = fieldAccess.process("autoSuggestions", this.autoSuggestions);
        this.chatColors = fieldAccess.process("chatColors", this.chatColors);
        this.chatLinks = fieldAccess.process("chatLinks", this.chatLinks);
        this.chatLinksPrompt = fieldAccess.process("chatLinksPrompt", this.chatLinksPrompt);
        this.enableVsync = fieldAccess.process("enableVsync", this.enableVsync);
        this.entityShadows = fieldAccess.process("entityShadows", this.entityShadows);
        this.forceUnicodeFont = fieldAccess.process("forceUnicodeFont", this.forceUnicodeFont);
        this.discreteMouseScroll = fieldAccess.process("discrete_mouse_scroll", this.discreteMouseScroll);
        this.invertYMouse = fieldAccess.process("invertYMouse", this.invertYMouse);
        this.realmsNotifications = fieldAccess.process("realmsNotifications", this.realmsNotifications);
        this.reducedDebugInfo = fieldAccess.process("reducedDebugInfo", this.reducedDebugInfo);
        this.showSubtitles = fieldAccess.process("showSubtitles", this.showSubtitles);
        this.directionalAudio = fieldAccess.process("directionalAudio", this.directionalAudio);
        this.touchscreen = fieldAccess.process("touchscreen", this.touchscreen);
        this.fullscreen = fieldAccess.process("fullscreen", this.fullscreen);
        this.bobView = fieldAccess.process("bobView", this.bobView);
        this.toggleCrouch = fieldAccess.process("toggleCrouch", this.toggleCrouch);
        this.toggleSprint = fieldAccess.process("toggleSprint", this.toggleSprint);
        this.darkMojangStudiosBackground.set(fieldAccess.process("darkMojangStudiosBackground", (Boolean)this.darkMojangStudiosBackground.get()));
        this.hideLightningFlash.set(fieldAccess.process("hideLightningFlashes", (Boolean)this.hideLightningFlash.get()));
        this.sensitivity = fieldAccess.process("mouseSensitivity", this.sensitivity);
        this.fov.set((int)(fieldAccess.process("fov", (float)((Integer)this.fov.get() - 70) / 40.0F) * 40.0F + 70.0F));
        this.screenEffectScale = fieldAccess.process("screenEffectScale", this.screenEffectScale);
        this.fovEffectScale = fieldAccess.process("fovEffectScale", this.fovEffectScale);
        this.gamma = fieldAccess.process("gamma", this.gamma);
        this.renderDistance = (int)Mth.clamp((double)fieldAccess.process("renderDistance", this.renderDistance), Option.RENDER_DISTANCE.getMinValue(), Option.RENDER_DISTANCE.getMaxValue());
        this.simulationDistance = (int)Mth.clamp((double)fieldAccess.process("simulationDistance", this.simulationDistance), Option.SIMULATION_DISTANCE.getMinValue(), Option.SIMULATION_DISTANCE.getMaxValue());
        this.entityDistanceScaling = fieldAccess.process("entityDistanceScaling", this.entityDistanceScaling);
        this.guiScale = fieldAccess.process("guiScale", this.guiScale);
        this.particles = (ParticleStatus)fieldAccess.process("particles", this.particles, (IntFunction)(ParticleStatus::byId), (ToIntFunction)(ParticleStatus::getId));
        this.framerateLimit = fieldAccess.process("maxFps", this.framerateLimit);
        this.difficulty = (Difficulty)fieldAccess.process("difficulty", this.difficulty, (IntFunction)(Difficulty::byId), (ToIntFunction)(Difficulty::getId));
        this.graphicsMode = (GraphicsStatus)fieldAccess.process("graphicsMode", this.graphicsMode, (IntFunction)(GraphicsStatus::byId), (ToIntFunction)(GraphicsStatus::getId));
        this.ambientOcclusion.set((AmbientOcclusionStatus)fieldAccess.process("ao", (AmbientOcclusionStatus)this.ambientOcclusion.get(), (Function)(Options::readAmbientOcclusion), (Function)((ambientOcclusionStatus) -> {
            return Integer.toString(ambientOcclusionStatus.getId());
        })));
        this.prioritizeChunkUpdates.set((PrioritizeChunkUpdates)fieldAccess.process("prioritizeChunkUpdates", (PrioritizeChunkUpdates)this.prioritizeChunkUpdates.get(), (IntFunction)(PrioritizeChunkUpdates::byId), (ToIntFunction)(PrioritizeChunkUpdates::getId)));
        this.biomeBlendRadius.set(fieldAccess.process("biomeBlendRadius", (Integer)this.biomeBlendRadius.get()));
        this.renderClouds = (CloudStatus)fieldAccess.process("renderClouds", this.renderClouds, (Function)(Options::readCloudStatus), (Function)(Options::writeCloudStatus));
        List var10003 = this.resourcePacks;
        Function var10004 = Options::readPackList;
        Gson var10005 = GSON;
        Objects.requireNonNull(var10005);
        this.resourcePacks = (List)fieldAccess.process("resourcePacks", var10003, (Function)var10004, (Function)(var10005::toJson));
        var10003 = this.incompatibleResourcePacks;
        var10004 = Options::readPackList;
        var10005 = GSON;
        Objects.requireNonNull(var10005);
        this.incompatibleResourcePacks = (List)fieldAccess.process("incompatibleResourcePacks", var10003, (Function)var10004, (Function)(var10005::toJson));
        this.lastMpIp = fieldAccess.process("lastServer", this.lastMpIp);
        this.languageCode = fieldAccess.process("lang", this.languageCode);
        this.soundDevice = fieldAccess.process("soundDevice", this.soundDevice);
        this.chatVisibility = (ChatVisiblity)fieldAccess.process("chatVisibility", this.chatVisibility, (IntFunction)(ChatVisiblity::byId), (ToIntFunction)(ChatVisiblity::getId));
        this.chatOpacity = fieldAccess.process("chatOpacity", this.chatOpacity);
        this.chatLineSpacing = fieldAccess.process("chatLineSpacing", this.chatLineSpacing);
        this.textBackgroundOpacity = fieldAccess.process("textBackgroundOpacity", this.textBackgroundOpacity);
        this.backgroundForChatOnly = fieldAccess.process("backgroundForChatOnly", this.backgroundForChatOnly);
        this.hideServerAddress = fieldAccess.process("hideServerAddress", this.hideServerAddress);
        this.advancedItemTooltips = fieldAccess.process("advancedItemTooltips", this.advancedItemTooltips);
        this.pauseOnLostFocus = fieldAccess.process("pauseOnLostFocus", this.pauseOnLostFocus);
        this.overrideWidth = fieldAccess.process("overrideWidth", this.overrideWidth);
        this.overrideHeight = fieldAccess.process("overrideHeight", this.overrideHeight);
        this.heldItemTooltips = fieldAccess.process("heldItemTooltips", this.heldItemTooltips);
        this.chatHeightFocused.set(fieldAccess.process("chatHeightFocused", (Double)this.chatHeightFocused.get()));
        this.chatDelay = fieldAccess.process("chatDelay", this.chatDelay);
        this.chatHeightUnfocused.set(fieldAccess.process("chatHeightUnfocused", (Double)this.chatHeightUnfocused.get()));
        this.chatScale = fieldAccess.process("chatScale", this.chatScale);
        this.chatWidth = fieldAccess.process("chatWidth", this.chatWidth);
        this.mipmapLevels = fieldAccess.process("mipmapLevels", this.mipmapLevels);
        this.useNativeTransport = fieldAccess.process("useNativeTransport", this.useNativeTransport);
        this.mainHand = (HumanoidArm)fieldAccess.process("mainHand", this.mainHand, (Function)(Options::readMainHand), (Function)(Options::writeMainHand));
        this.attackIndicator = (AttackIndicatorStatus)fieldAccess.process("attackIndicator", this.attackIndicator, (IntFunction)(AttackIndicatorStatus::byId), (ToIntFunction)(AttackIndicatorStatus::getId));
        this.narratorStatus = (NarratorStatus)fieldAccess.process("narrator", this.narratorStatus, (IntFunction)(NarratorStatus::byId), (ToIntFunction)(NarratorStatus::getId));
        this.tutorialStep = (TutorialSteps)fieldAccess.process("tutorialStep", this.tutorialStep, (Function)(TutorialSteps::getByName), (Function)(TutorialSteps::getName));
        this.mouseWheelSensitivity.set(fieldAccess.process("mouseWheelSensitivity", (Double)this.mouseWheelSensitivity.get()));
        this.rawMouseInput.set(fieldAccess.process("rawMouseInput", (Boolean)this.rawMouseInput.get()));
        this.glDebugVerbosity = fieldAccess.process("glDebugVerbosity", this.glDebugVerbosity);
        this.skipMultiplayerWarning = fieldAccess.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
        this.skipRealms32bitWarning = fieldAccess.process("skipRealms32bitWarning", this.skipRealms32bitWarning);
        this.hideMatchedNames = fieldAccess.process("hideMatchedNames", this.hideMatchedNames);
        this.joinedFirstServer = fieldAccess.process("joinedFirstServer", this.joinedFirstServer);
        this.hideBundleTutorial = fieldAccess.process("hideBundleTutorial", this.hideBundleTutorial);
        this.syncWrites = fieldAccess.process("syncChunkWrites", this.syncWrites);
        this.showAutosaveIndicator = fieldAccess.process("showAutosaveIndicator", this.showAutosaveIndicator);
        this.allowServerListing = fieldAccess.process("allowServerListing", this.allowServerListing);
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
                    this.graphicsMode = GraphicsStatus.FANCY;
                } else {
                    this.graphicsMode = GraphicsStatus.FAST;
                }
            }

            this.processOptions(new FieldAccess() {
                @Nullable
                private String getValueOrNull(String string) {
                    return compoundTag2.contains(string) ? compoundTag2.getString(string) : null;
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

                public double process(String string, double d) {
                    String string2 = this.getValueOrNull(string);
                    if (string2 != null) {
                        if (Options.isTrue(string2)) {
                            return 1.0;
                        }

                        if (Options.isFalse(string2)) {
                            return 0.0;
                        }

                        try {
                            return Double.parseDouble(string2);
                        } catch (NumberFormatException var6) {
                            Options.LOGGER.warn("Invalid floating point value for option {} = {}", string, string2, var6);
                        }
                    }

                    return d;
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

                public <T> T process(String string, T object, IntFunction<T> intFunction, ToIntFunction<T> toIntFunction) {
                    String string2 = this.getValueOrNull(string);
                    if (string2 != null) {
                        try {
                            return intFunction.apply(Integer.parseInt(string2));
                        } catch (Exception var7) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", string, string2, var7);
                        }
                    }

                    return object;
                }
            });
            if (compoundTag2.contains("fullscreenResolution")) {
                this.fullscreenVideoModeString = compoundTag2.getString("fullscreenResolution");
            }

            if (this.minecraft.getWindow() != null) {
                this.minecraft.getWindow().setFramerateLimit(this.framerateLimit);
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

                    public double process(String string, double d) {
                        this.writePrefix(string);
                        printWriter.println(d);
                        return d;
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

                    public <T> T process(String string, T object, IntFunction<T> intFunction, ToIntFunction<T> toIntFunction) {
                        this.writePrefix(string);
                        printWriter.println(toIntFunction.applyAsInt(object));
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

            this.minecraft.player.connection.send((Packet)(new ServerboundClientInformationPacket(this.languageCode, this.renderDistance, this.chatVisibility, this.chatColors, i, this.mainHand, this.minecraft.isTextFilteringEnabled(), this.allowServerListing)));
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
        return this.getEffectiveRenderDistance() >= 4 ? this.renderClouds : CloudStatus.OFF;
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

    private static CloudStatus readCloudStatus(String string) {
        switch (string) {
            case "true":
                return CloudStatus.FANCY;
            case "fast":
                return CloudStatus.FAST;
            case "false":
            default:
                return CloudStatus.OFF;
        }
    }

    private static String writeCloudStatus(CloudStatus cloudStatus) {
        switch (cloudStatus) {
            case FANCY:
                return "true";
            case FAST:
                return "fast";
            case OFF:
            default:
                return "false";
        }
    }

    private static AmbientOcclusionStatus readAmbientOcclusion(String string) {
        if (isTrue(string)) {
            return AmbientOcclusionStatus.MAX;
        } else {
            return isFalse(string) ? AmbientOcclusionStatus.OFF : AmbientOcclusionStatus.byId(Integer.parseInt(string));
        }
    }

    private static HumanoidArm readMainHand(String string) {
        return "left".equals(string) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    private static String writeMainHand(HumanoidArm humanoidArm) {
        return humanoidArm == HumanoidArm.LEFT ? "left" : "right";
    }

    public File getFile() {
        return this.optionsFile;
    }

    public String dumpOptionsForReport() {
        ImmutableList<Pair<String, String>> immutableList = ImmutableList.builder().add((Object)Pair.of("ao", String.valueOf(this.ambientOcclusion))).add((Object)Pair.of("biomeBlendRadius", String.valueOf(this.biomeBlendRadius))).add((Object)Pair.of("enableVsync", String.valueOf(this.enableVsync))).add((Object)Pair.of("entityDistanceScaling", String.valueOf(this.entityDistanceScaling))).add((Object)Pair.of("entityShadows", String.valueOf(this.entityShadows))).add((Object)Pair.of("forceUnicodeFont", String.valueOf(this.forceUnicodeFont))).add((Object)Pair.of("fov", String.valueOf(this.fov))).add((Object)Pair.of("fovEffectScale", String.valueOf(this.fovEffectScale))).add((Object)Pair.of("prioritizeChunkUpdates", String.valueOf(this.prioritizeChunkUpdates))).add((Object)Pair.of("fullscreen", String.valueOf(this.fullscreen))).add((Object)Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString))).add((Object)Pair.of("gamma", String.valueOf(this.gamma))).add((Object)Pair.of("glDebugVerbosity", String.valueOf(this.glDebugVerbosity))).add((Object)Pair.of("graphicsMode", String.valueOf(this.graphicsMode))).add((Object)Pair.of("guiScale", String.valueOf(this.guiScale))).add((Object)Pair.of("maxFps", String.valueOf(this.framerateLimit))).add((Object)Pair.of("mipmapLevels", String.valueOf(this.mipmapLevels))).add((Object)Pair.of("narrator", String.valueOf(this.narratorStatus))).add((Object)Pair.of("overrideHeight", String.valueOf(this.overrideHeight))).add((Object)Pair.of("overrideWidth", String.valueOf(this.overrideWidth))).add((Object)Pair.of("particles", String.valueOf(this.particles))).add((Object)Pair.of("reducedDebugInfo", String.valueOf(this.reducedDebugInfo))).add((Object)Pair.of("renderClouds", String.valueOf(this.renderClouds))).add((Object)Pair.of("renderDistance", String.valueOf(this.renderDistance))).add((Object)Pair.of("simulationDistance", String.valueOf(this.simulationDistance))).add((Object)Pair.of("resourcePacks", String.valueOf(this.resourcePacks))).add((Object)Pair.of("screenEffectScale", String.valueOf(this.screenEffectScale))).add((Object)Pair.of("syncChunkWrites", String.valueOf(this.syncWrites))).add((Object)Pair.of("useNativeTransport", String.valueOf(this.useNativeTransport))).add((Object)Pair.of("soundDevice", this.soundDevice)).build();
        return (String)immutableList.stream().map((pair) -> {
            String var10000 = (String)pair.getFirst();
            return var10000 + ": " + (String)pair.getSecond();
        }).collect(Collectors.joining(System.lineSeparator()));
    }

    public void setServerRenderDistance(int i) {
        this.serverRenderDistance = i;
    }

    public int getEffectiveRenderDistance() {
        return this.serverRenderDistance > 0 ? Math.min(this.renderDistance, this.serverRenderDistance) : this.renderDistance;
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

    @Environment(EnvType.CLIENT)
    private interface FieldAccess {
        int process(String var1, int var2);

        boolean process(String var1, boolean var2);

        String process(String var1, String var2);

        double process(String var1, double var2);

        float process(String var1, float var2);

        <T> T process(String var1, T var2, Function<String, T> var3, Function<T, String> var4);

        <T> T process(String var1, T var2, IntFunction<T> var3, ToIntFunction<T> var4);
    }
}

