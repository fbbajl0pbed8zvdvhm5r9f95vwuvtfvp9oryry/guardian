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
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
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
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundSource;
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
    private static final TypeToken<List<String>> RESOURCE_PACK_TYPE = new TypeToken<List<String>>() {};
    public static final int RENDER_DISTANCE_TINY = 2;
    public static final int RENDER_DISTANCE_SHORT = 4;
    public static final int RENDER_DISTANCE_NORMAL = 8;
    public static final int RENDER_DISTANCE_FAR = 12;
    public static final int RENDER_DISTANCE_REALLY_FAR = 16;
    public static final int RENDER_DISTANCE_EXTREME = 32;
    private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
    private static final float DEFAULT_VOLUME = 1.0F;
    public static final String DEFAULT_SOUND_DEVICE = "";
    public boolean darkMojangStudiosBackground;
    public boolean hideLightningFlashes;
    public double sensitivity = 0.5;
    public int renderDistance;
    public int simulationDistance;
    private int serverRenderDistance = 0;
    public float entityDistanceScaling = 1.0F;
    public int framerateLimit = 120;
    public CloudStatus renderClouds = CloudStatus.FANCY;
    public GraphicsStatus graphicsMode = GraphicsStatus.FANCY;
    public AmbientOcclusionStatus ambientOcclusion = AmbientOcclusionStatus.MAX;
    public PrioritizeChunkUpdates prioritizeChunkUpdates = PrioritizeChunkUpdates.NONE;
    public List<String> resourcePacks = Lists.newArrayList();
    public List<String> incompatibleResourcePacks = Lists.newArrayList();
    public ChatVisiblity chatVisibility = ChatVisiblity.FULL;
    public double chatOpacity = 1.0;
    public double chatLineSpacing;
    public double textBackgroundOpacity = 0.5;
    @Nullable
    public String fullscreenVideoModeString;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus = true;
    private final Set<PlayerModelPart> modelParts = EnumSet.allOf(PlayerModelPart.class);
    public HumanoidArm mainHand = HumanoidArm.RIGHT;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips = true;
    public double chatScale = 1.0;
    public double chatWidth = 1.0;
    public double chatHeightUnfocused = 0.44366196F;
    public double chatHeightFocused = 1.0;
    public double chatDelay;
    public int mipmapLevels = 4;
    private final Object2FloatMap<SoundSource> sourceVolumes = Util.make(
        new Object2FloatOpenHashMap<>(), object2FloatOpenHashMap -> object2FloatOpenHashMap.defaultReturnValue(1.0F)
    );
    public boolean useNativeTransport = true;
    public AttackIndicatorStatus attackIndicator = AttackIndicatorStatus.CROSSHAIR;
    public TutorialSteps tutorialStep = TutorialSteps.MOVEMENT;
    public boolean joinedFirstServer = false;
    public boolean hideBundleTutorial = false;
    public int biomeBlendRadius = 2;
    public double mouseWheelSensitivity = 1.0;
    public boolean rawMouseInput = true;
    public int glDebugVerbosity = 1;
    public boolean autoJump = true;
    public boolean autoSuggestions = true;
    public boolean chatColors = true;
    public boolean chatLinks = true;
    public boolean chatLinksPrompt = true;
    public boolean enableVsync = true;
    public boolean entityShadows = true;
    public boolean forceUnicodeFont;
    public boolean invertYMouse;
    public boolean discreteMouseScroll;
    public boolean realmsNotifications = true;
    public boolean allowServerListing = true;
    public boolean reducedDebugInfo;
    public boolean showSubtitles;
    public boolean backgroundForChatOnly = true;
    public boolean touchscreen;
    public boolean fullscreen;
    public boolean bobView = true;
    public boolean toggleCrouch;
    public boolean toggleSprint;
    public boolean skipMultiplayerWarning;
    public boolean skipRealms32bitWarning;
    public boolean hideMatchedNames = true;
    public boolean showAutosaveIndicator = true;
    public final KeyMapping keyUp = new KeyMapping("key.forward", 87, "key.categories.movement");
    public final KeyMapping keyLeft = new KeyMapping("key.left", 65, "key.categories.movement");
    public final KeyMapping keyDown = new KeyMapping("key.back", 83, "key.categories.movement");
    public final KeyMapping keyRight = new KeyMapping("key.right", 68, "key.categories.movement");
    public final KeyMapping keyJump = new KeyMapping("key.jump", 32, "key.categories.movement");
    public final KeyMapping keyShift = new ToggleKeyMapping("key.sneak", 340, "key.categories.movement", () -> this.toggleCrouch);
    public final KeyMapping keySprint = new ToggleKeyMapping("key.sprint", 341, "key.categories.movement", () -> this.toggleSprint);
    public final KeyMapping keyInventory = new KeyMapping("key.inventory", 69, "key.categories.inventory");
    public final KeyMapping keySwapOffhand = new KeyMapping("key.swapOffhand", 70, "key.categories.inventory");
    public final KeyMapping keyDrop = new KeyMapping("key.drop", 81, "key.categories.inventory");
    public final KeyMapping keyUse = new KeyMapping("key.use", InputConstants.Type.MOUSE, 1, "key.categories.gameplay");
    public final KeyMapping keyAttack = new KeyMapping("key.attack", InputConstants.Type.MOUSE, 0, "key.categories.gameplay");
    public final KeyMapping keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
    public final KeyMapping keyChat = new KeyMapping("key.chat", 84, "key.categories.multiplayer");
    public final KeyMapping keyPlayerList = new KeyMapping("key.playerlist", 258, "key.categories.multiplayer");
    public final KeyMapping keyCommand = new KeyMapping("key.command", 47, "key.categories.multiplayer");
    public final KeyMapping keySocialInteractions = new KeyMapping("key.socialInteractions", 80, "key.categories.multiplayer");
    public final KeyMapping keyScreenshot = new KeyMapping("key.screenshot", 291, "key.categories.misc");
    public final KeyMapping keyTogglePerspective = new KeyMapping("key.togglePerspective", 294, "key.categories.misc");
    public final KeyMapping keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
    public final KeyMapping keyFullscreen = new KeyMapping("key.fullscreen", 300, "key.categories.misc");
    public final KeyMapping keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
    public final KeyMapping keyAdvancements = new KeyMapping("key.advancements", 76, "key.categories.misc");
    public final KeyMapping[] keyHotbarSlots = new KeyMapping[]{
        new KeyMapping("key.hotbar.1", 49, "key.categories.inventory"),
        new KeyMapping("key.hotbar.2", 50, "key.categories.inventory"),
        new KeyMapping("key.hotbar.3", 51, "key.categories.inventory"),
        new KeyMapping("key.hotbar.4", 52, "key.categories.inventory"),
        new KeyMapping("key.hotbar.5", 53, "key.categories.inventory"),
        new KeyMapping("key.hotbar.6", 54, "key.categories.inventory"),
        new KeyMapping("key.hotbar.7", 55, "key.categories.inventory"),
        new KeyMapping("key.hotbar.8", 56, "key.categories.inventory"),
        new KeyMapping("key.hotbar.9", 57, "key.categories.inventory")
    };
    public final KeyMapping keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", 67, "key.categories.creative");
    public final KeyMapping keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", 88, "key.categories.creative");
    public final KeyMapping[] keyMappings = ArrayUtils.addAll(
        new KeyMapping[]{
            this.keyAttack,
            this.keyUse,
            this.keyUp,
            this.keyLeft,
            this.keyDown,
            this.keyRight,
            this.keyJump,
            this.keyShift,
            this.keySprint,
            this.keyDrop,
            this.keyInventory,
            this.keyChat,
            this.keyPlayerList,
            this.keyPickItem,
            this.keyCommand,
            this.keySocialInteractions,
            this.keyScreenshot,
            this.keyTogglePerspective,
            this.keySmoothCamera,
            this.keyFullscreen,
            this.keySpectatorOutlines,
            this.keySwapOffhand,
            this.keySaveHotbarActivator,
            this.keyLoadHotbarActivator,
            this.keyAdvancements
        },
        this.keyHotbarSlots
    );
    protected Minecraft minecraft;
    private final File optionsFile;
    public Difficulty difficulty = Difficulty.NORMAL;
    public boolean hideGui;
    private CameraType cameraType = CameraType.FIRST_PERSON;
    public boolean renderDebug;
    public boolean renderDebugCharts;
    public boolean renderFpsChart;
    public String lastMpIp = "";
    public boolean smoothCamera;
    public double fov = 70.0;
    public float screenEffectScale = 1.0F;
    public float fovEffectScale = 1.0F;
    public double gamma;
    public int guiScale;
    public ParticleStatus particles = ParticleStatus.ALL;
    public NarratorStatus narratorStatus = NarratorStatus.OFF;
    public String languageCode = "en_us";
    public String soundDevice = "";
    public boolean syncWrites;

    public Options(Minecraft minecraft, File gameDirectory) {
        this.minecraft = minecraft;
        this.optionsFile = new File(gameDirectory, "options.txt");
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

    public float getBackgroundOpacity(float opacity) {
        return this.backgroundForChatOnly ? opacity : (float)this.textBackgroundOpacity;
    }

    public int getBackgroundColor(float opacity) {
        return (int)(this.getBackgroundOpacity(opacity) * 255.0F) << 24 & 0xFF000000;
    }

    public int getBackgroundColor(int chatColor) {
        return this.backgroundForChatOnly ? chatColor : (int)(this.textBackgroundOpacity * 255.0) << 24 & 0xFF000000;
    }

    public void setKey(KeyMapping keyBinding, InputConstants.Key input) {
        keyBinding.setKey(input);
        this.save();
    }

    private void processOptions(Options.FieldAccess accessor) {
        this.autoJump = accessor.process("autoJump", this.autoJump);
        this.autoSuggestions = accessor.process("autoSuggestions", this.autoSuggestions);
        this.chatColors = accessor.process("chatColors", this.chatColors);
        this.chatLinks = accessor.process("chatLinks", this.chatLinks);
        this.chatLinksPrompt = accessor.process("chatLinksPrompt", this.chatLinksPrompt);
        this.enableVsync = accessor.process("enableVsync", this.enableVsync);
        this.entityShadows = accessor.process("entityShadows", this.entityShadows);
        this.forceUnicodeFont = accessor.process("forceUnicodeFont", this.forceUnicodeFont);
        this.discreteMouseScroll = accessor.process("discrete_mouse_scroll", this.discreteMouseScroll);
        this.invertYMouse = accessor.process("invertYMouse", this.invertYMouse);
        this.realmsNotifications = accessor.process("realmsNotifications", this.realmsNotifications);
        this.reducedDebugInfo = accessor.process("reducedDebugInfo", this.reducedDebugInfo);
        this.showSubtitles = accessor.process("showSubtitles", this.showSubtitles);
        this.touchscreen = accessor.process("touchscreen", this.touchscreen);
        this.fullscreen = accessor.process("fullscreen", this.fullscreen);
        this.bobView = accessor.process("bobView", this.bobView);
        this.toggleCrouch = accessor.process("toggleCrouch", this.toggleCrouch);
        this.toggleSprint = accessor.process("toggleSprint", this.toggleSprint);
        this.darkMojangStudiosBackground = accessor.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
        this.hideLightningFlashes = accessor.process("hideLightningFlashes", this.hideLightningFlashes);
        this.sensitivity = accessor.process("mouseSensitivity", this.sensitivity);
        this.fov = accessor.process("fov", (this.fov - 70.0) / 40.0) * 40.0 + 70.0;
        this.screenEffectScale = accessor.process("screenEffectScale", this.screenEffectScale);
        this.fovEffectScale = accessor.process("fovEffectScale", this.fovEffectScale);
        this.gamma = accessor.process("gamma", this.gamma);
        this.renderDistance = (int)Mth.clamp(
            accessor.process("renderDistance", this.renderDistance), Option.RENDER_DISTANCE.getMinValue(), Option.RENDER_DISTANCE.getMaxValue()
        );
        this.simulationDistance = (int)Mth.clamp(
            accessor.process("simulationDistance", this.simulationDistance), Option.SIMULATION_DISTANCE.getMinValue(), Option.SIMULATION_DISTANCE.getMaxValue()
        );
        this.entityDistanceScaling = accessor.process("entityDistanceScaling", this.entityDistanceScaling);
        this.guiScale = accessor.process("guiScale", this.guiScale);
        this.particles = accessor.process("particles", this.particles, ParticleStatus::byId, ParticleStatus::getId);
        this.framerateLimit = accessor.process("maxFps", this.framerateLimit);
        this.difficulty = accessor.process("difficulty", this.difficulty, Difficulty::byId, Difficulty::getId);
        this.graphicsMode = accessor.process("graphicsMode", this.graphicsMode, GraphicsStatus::byId, GraphicsStatus::getId);
        this.ambientOcclusion = accessor.process(
            "ao", this.ambientOcclusion, Options::readAmbientOcclusion, ambientOcclusionStatus -> Integer.toString(ambientOcclusionStatus.getId())
        );
        this.prioritizeChunkUpdates = accessor.process(
            "prioritizeChunkUpdates", this.prioritizeChunkUpdates, PrioritizeChunkUpdates::byId, PrioritizeChunkUpdates::getId
        );
        this.biomeBlendRadius = accessor.process("biomeBlendRadius", this.biomeBlendRadius);
        this.renderClouds = accessor.process("renderClouds", this.renderClouds, Options::readCloudStatus, Options::writeCloudStatus);
        this.resourcePacks = accessor.process("resourcePacks", this.resourcePacks, Options::readPackList, GSON::toJson);
        this.incompatibleResourcePacks = accessor.process("incompatibleResourcePacks", this.incompatibleResourcePacks, Options::readPackList, GSON::toJson);
        this.lastMpIp = accessor.process("lastServer", this.lastMpIp);
        this.languageCode = accessor.process("lang", this.languageCode);
        this.soundDevice = accessor.process("soundDevice", this.soundDevice);
        this.chatVisibility = accessor.process("chatVisibility", this.chatVisibility, ChatVisiblity::byId, ChatVisiblity::getId);
        this.chatOpacity = accessor.process("chatOpacity", this.chatOpacity);
        this.chatLineSpacing = accessor.process("chatLineSpacing", this.chatLineSpacing);
        this.textBackgroundOpacity = accessor.process("textBackgroundOpacity", this.textBackgroundOpacity);
        this.backgroundForChatOnly = accessor.process("backgroundForChatOnly", this.backgroundForChatOnly);
        this.hideServerAddress = accessor.process("hideServerAddress", this.hideServerAddress);
        this.advancedItemTooltips = accessor.process("advancedItemTooltips", this.advancedItemTooltips);
        this.pauseOnLostFocus = accessor.process("pauseOnLostFocus", this.pauseOnLostFocus);
        this.overrideWidth = accessor.process("overrideWidth", this.overrideWidth);
        this.overrideHeight = accessor.process("overrideHeight", this.overrideHeight);
        this.heldItemTooltips = accessor.process("heldItemTooltips", this.heldItemTooltips);
        this.chatHeightFocused = accessor.process("chatHeightFocused", this.chatHeightFocused);
        this.chatDelay = accessor.process("chatDelay", this.chatDelay);
        this.chatHeightUnfocused = accessor.process("chatHeightUnfocused", this.chatHeightUnfocused);
        this.chatScale = accessor.process("chatScale", this.chatScale);
        this.chatWidth = accessor.process("chatWidth", this.chatWidth);
        this.mipmapLevels = accessor.process("mipmapLevels", this.mipmapLevels);
        this.useNativeTransport = accessor.process("useNativeTransport", this.useNativeTransport);
        this.mainHand = accessor.process("mainHand", this.mainHand, Options::readMainHand, Options::writeMainHand);
        this.attackIndicator = accessor.process("attackIndicator", this.attackIndicator, AttackIndicatorStatus::byId, AttackIndicatorStatus::getId);
        this.narratorStatus = accessor.process("narrator", this.narratorStatus, NarratorStatus::byId, NarratorStatus::getId);
        this.tutorialStep = accessor.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, TutorialSteps::getName);
        this.mouseWheelSensitivity = accessor.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
        this.rawMouseInput = accessor.process("rawMouseInput", this.rawMouseInput);
        this.glDebugVerbosity = accessor.process("glDebugVerbosity", this.glDebugVerbosity);
        this.skipMultiplayerWarning = accessor.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
        this.skipRealms32bitWarning = accessor.process("skipRealms32bitWarning", this.skipRealms32bitWarning);
        this.hideMatchedNames = accessor.process("hideMatchedNames", this.hideMatchedNames);
        this.joinedFirstServer = accessor.process("joinedFirstServer", this.joinedFirstServer);
        this.hideBundleTutorial = accessor.process("hideBundleTutorial", this.hideBundleTutorial);
        this.syncWrites = accessor.process("syncChunkWrites", this.syncWrites);
        this.showAutosaveIndicator = accessor.process("showAutosaveIndicator", this.showAutosaveIndicator);
        this.allowServerListing = accessor.process("allowServerListing", this.allowServerListing);

        for (KeyMapping keyMapping : this.keyMappings) {
            String string = keyMapping.saveString();
            String string2 = accessor.process("key_" + keyMapping.getName(), string);
            if (!string.equals(string2)) {
                keyMapping.setKey(InputConstants.getKey(string2));
            }
        }

        for (SoundSource soundSource : SoundSource.values()) {
            this.sourceVolumes
                .computeFloat(soundSource, (source, volume) -> accessor.process("soundCategory_" + source.getName(), volume != null ? volume : 1.0F));
        }

        for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
            boolean bl = this.modelParts.contains(playerModelPart);
            boolean bl2 = accessor.process("modelPart_" + playerModelPart.getId(), bl);
            if (bl2 != bl) {
                this.setModelPart(playerModelPart, bl2);
            }
        }
    }

    /**
     * Loads the options from the options file. It appears that this has replaced the previous 'loadOptions'
     */
    public void load() {
        try {
            if (!this.optionsFile.exists()) {
                return;
            }

            this.sourceVolumes.clear();
            CompoundTag compoundTag = new CompoundTag();

            try (BufferedReader bufferedReader = Files.newReader(this.optionsFile, Charsets.UTF_8)) {
                bufferedReader.lines().forEach(option -> {
                    try {
                        Iterator<String> iterator = OPTION_SPLITTER.split(option).iterator();
                        compoundTag.putString(iterator.next(), iterator.next());
                    } catch (Exception exceptionx) {
                        LOGGER.warn("Skipping bad option: {}", option);
                    }
                });
            }

            final CompoundTag compoundTag2 = this.dataFix(compoundTag);
            if (!compoundTag2.contains("graphicsMode") && compoundTag2.contains("fancyGraphics")) {
                if (isTrue(compoundTag2.getString("fancyGraphics"))) {
                    this.graphicsMode = GraphicsStatus.FANCY;
                } else {
                    this.graphicsMode = GraphicsStatus.FAST;
                }
            }

            this.processOptions(new Options.FieldAccess() {
                @Nullable
                private String getValueOrNull(String key) {
                    return compoundTag2.contains(key) ? compoundTag2.getString(key) : null;
                }

                @Override
                public int process(String name, int value) {
                    String string = this.getValueOrNull(name);
                    if (string != null) {
                        try {
                            return Integer.parseInt(string);
                        } catch (NumberFormatException numberFormatException) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", name, string, numberFormatException);
                        }
                    }

                    return value;
                }

                @Override
                public boolean process(String name, boolean value) {
                    String string = this.getValueOrNull(name);
                    return string != null ? Options.isTrue(string) : value;
                }

                @Override
                public String process(String name, String value) {
                    return MoreObjects.firstNonNull(this.getValueOrNull(name), value);
                }

                @Override
                public double process(String name, double value) {
                    String string = this.getValueOrNull(name);
                    if (string == null) {
                        return value;
                    }

                    if (Options.isTrue(string)) {
                        return 1.0;
                    }

                    if (Options.isFalse(string)) {
                        return 0.0;
                    }

                    try {
                        return Double.parseDouble(string);
                    } catch (NumberFormatException numberFormatException) {
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", name, string, numberFormatException);
                        return value;
                    }
                }

                @Override
                public float process(String name, float value) {
                    String string = this.getValueOrNull(name);
                    if (string == null) {
                        return value;
                    }

                    if (Options.isTrue(string)) {
                        return 1.0F;
                    }

                    if (Options.isFalse(string)) {
                        return 0.0F;
                    }

                    try {
                        return Float.parseFloat(string);
                    } catch (NumberFormatException numberFormatException) {
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", name, string, numberFormatException);
                        return value;
                    }
                }

                @Override
                public <T> T process(String name, T value, Function<String, T> stringValuefier, Function<T, String> valueStringifier) {
                    String string = this.getValueOrNull(name);
                    return string == null ? value : stringValuefier.apply(string);
                }

                @Override
                public <T> T process(String name, T value, IntFunction<T> intValuefier, ToIntFunction<T> valueIntifier) {
                    String string = this.getValueOrNull(name);
                    if (string != null) {
                        try {
                            return intValuefier.apply(Integer.parseInt(string));
                        } catch (Exception exception) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", name, string, exception);
                        }
                    }

                    return value;
                }
            });
            if (compoundTag2.contains("fullscreenResolution")) {
                this.fullscreenVideoModeString = compoundTag2.getString("fullscreenResolution");
            }

            if (this.minecraft.getWindow() != null) {
                this.minecraft.getWindow().setFramerateLimit(this.framerateLimit);
            }

            KeyMapping.resetMapping();
        } catch (Exception exception) {
            LOGGER.error("Failed to load options", exception);
        }
    }

    static boolean isTrue(String value) {
        return "true".equals(value);
    }

    static boolean isFalse(String value) {
        return "false".equals(value);
    }

    private CompoundTag dataFix(CompoundTag nbt) {
        int i = 0;

        try {
            i = Integer.parseInt(nbt.getString("version"));
        } catch (RuntimeException var4) {
        }

        return NbtUtils.update(this.minecraft.getFixerUpper(), DataFixTypes.OPTIONS, nbt, i);
    }

    /**
     * Saves the options to the options file.
     */
    public void save() {
        try (final PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8))) {
            printWriter.println("version:" + SharedConstants.getCurrentVersion().getWorldVersion());
            this.processOptions(new Options.FieldAccess() {
                public void writePrefix(String name) {
                    printWriter.print(name);
                    printWriter.print(':');
                }

                @Override
                public int process(String name, int value) {
                    this.writePrefix(name);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public boolean process(String name, boolean value) {
                    this.writePrefix(name);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public String process(String name, String value) {
                    this.writePrefix(name);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public double process(String name, double value) {
                    this.writePrefix(name);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public float process(String name, float value) {
                    this.writePrefix(name);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public <T> T process(String name, T value, Function<String, T> stringValuefier, Function<T, String> valueStringifier) {
                    this.writePrefix(name);
                    printWriter.println(valueStringifier.apply(value));
                    return value;
                }

                @Override
                public <T> T process(String name, T value, IntFunction<T> intValuefier, ToIntFunction<T> valueIntifier) {
                    this.writePrefix(name);
                    printWriter.println(valueIntifier.applyAsInt(value));
                    return value;
                }
            });
            if (this.minecraft.getWindow().getPreferredFullscreenVideoMode().isPresent()) {
                printWriter.println("fullscreenResolution:" + this.minecraft.getWindow().getPreferredFullscreenVideoMode().get().write());
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to save options", exception);
        }

        this.broadcastOptions();
    }

    public float getSoundSourceVolume(SoundSource category) {
        return this.sourceVolumes.getFloat(category);
    }

    public void setSoundCategoryVolume(SoundSource category, float volume) {
        this.sourceVolumes.put(category, volume);
        this.minecraft.getSoundManager().updateSourceVolume(category, volume);
    }

    /**
     * Send a client info packet with settings information to the server
     */
    public void broadcastOptions() {
        if (this.minecraft.player != null) {
            int i = 0;

            for (PlayerModelPart playerModelPart : this.modelParts) {
                i |= playerModelPart.getMask();
            }

            this.minecraft
                .player
                .connection
                .send(
                    new ServerboundClientInformationPacket(
                        this.languageCode,
                        this.renderDistance,
                        this.chatVisibility,
                        this.chatColors,
                        i,
                        this.mainHand,
                        this.minecraft.isTextFilteringEnabled(),
                        this.allowServerListing
                    )
                );
        }
    }

    private void setModelPart(PlayerModelPart modelPart, boolean enable) {
        if (enable) {
            this.modelParts.add(modelPart);
        } else {
            this.modelParts.remove(modelPart);
        }
    }

    public boolean isModelPartEnabled(PlayerModelPart playerModelPart) {
        return this.modelParts.contains(playerModelPart);
    }

    public void toggleModelPart(PlayerModelPart playerModelPart, boolean enable) {
        this.setModelPart(playerModelPart, enable);
        this.broadcastOptions();
    }

    public CloudStatus getCloudsType() {
        return this.getEffectiveRenderDistance() >= 4 ? this.renderClouds : CloudStatus.OFF;
    }

    /**
     * Return true if the client connect to a server using the native transport system
     */
    public boolean useNativeTransport() {
        return this.useNativeTransport;
    }

    public void loadSelectedResourcePacks(PackRepository resourcePackList) {
        Set<String> set = Sets.newLinkedHashSet();
        Iterator<String> iterator = this.resourcePacks.iterator();

        while (iterator.hasNext()) {
            String string = iterator.next();
            Pack pack = resourcePackList.getPack(string);
            if (pack == null && !string.startsWith("file/")) {
                pack = resourcePackList.getPack("file/" + string);
            }

            if (pack == null) {
                LOGGER.warn("Removed resource pack {} from options because it doesn't seem to exist anymore", string);
                iterator.remove();
            } else if (!pack.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(string)) {
                LOGGER.warn("Removed resource pack {} from options because it is no longer compatible", string);
                iterator.remove();
            } else if (pack.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains(string)) {
                LOGGER.info("Removed resource pack {} from incompatibility list because it's now compatible", string);
                this.incompatibleResourcePacks.remove(string);
            } else {
                set.add(pack.getId());
            }
        }

        resourcePackList.setSelected(set);
    }

    public CameraType getCameraType() {
        return this.cameraType;
    }

    public void setCameraType(CameraType pointOfView) {
        this.cameraType = pointOfView;
    }

    private static List<String> readPackList(String compressedPackList) {
        List<String> list = GsonHelper.fromJson(GSON, compressedPackList, RESOURCE_PACK_TYPE);
        return list != null ? list : Lists.newArrayList();
    }

    private static CloudStatus readCloudStatus(String status) {
        switch (status) {
            case "true":
                return CloudStatus.FANCY;
            case "fast":
                return CloudStatus.FAST;
            case "false":
            default:
                return CloudStatus.OFF;
        }
    }

    private static String writeCloudStatus(CloudStatus status) {
        switch (status) {
            case FANCY:
                return "true";
            case FAST:
                return "fast";
            case OFF:
            default:
                return "false";
        }
    }

    private static AmbientOcclusionStatus readAmbientOcclusion(String status) {
        if (isTrue(status)) {
            return AmbientOcclusionStatus.MAX;
        } else {
            return isFalse(status) ? AmbientOcclusionStatus.OFF : AmbientOcclusionStatus.byId(Integer.parseInt(status));
        }
    }

    private static HumanoidArm readMainHand(String arm) {
        return "left".equals(arm) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    private static String writeMainHand(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? "left" : "right";
    }

    public File getFile() {
        return this.optionsFile;
    }

    public String dumpOptionsForReport() {
        ImmutableList<Pair<String, String>> immutableList = ImmutableList.<Pair<String, String>>builder()
            .add(Pair.of("ao", String.valueOf(this.ambientOcclusion)))
            .add(Pair.of("biomeBlendRadius", String.valueOf(this.biomeBlendRadius)))
            .add(Pair.of("enableVsync", String.valueOf(this.enableVsync)))
            .add(Pair.of("entityDistanceScaling", String.valueOf(this.entityDistanceScaling)))
            .add(Pair.of("entityShadows", String.valueOf(this.entityShadows)))
            .add(Pair.of("forceUnicodeFont", String.valueOf(this.forceUnicodeFont)))
            .add(Pair.of("fov", String.valueOf(this.fov)))
            .add(Pair.of("fovEffectScale", String.valueOf(this.fovEffectScale)))
            .add(Pair.of("prioritizeChunkUpdates", String.valueOf(this.prioritizeChunkUpdates)))
            .add(Pair.of("fullscreen", String.valueOf(this.fullscreen)))
            .add(Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString)))
            .add(Pair.of("gamma", String.valueOf(this.gamma)))
            .add(Pair.of("glDebugVerbosity", String.valueOf(this.glDebugVerbosity)))
            .add(Pair.of("graphicsMode", String.valueOf(this.graphicsMode)))
            .add(Pair.of("guiScale", String.valueOf(this.guiScale)))
            .add(Pair.of("maxFps", String.valueOf(this.framerateLimit)))
            .add(Pair.of("mipmapLevels", String.valueOf(this.mipmapLevels)))
            .add(Pair.of("narrator", String.valueOf(this.narratorStatus)))
            .add(Pair.of("overrideHeight", String.valueOf(this.overrideHeight)))
            .add(Pair.of("overrideWidth", String.valueOf(this.overrideWidth)))
            .add(Pair.of("particles", String.valueOf(this.particles)))
            .add(Pair.of("reducedDebugInfo", String.valueOf(this.reducedDebugInfo)))
            .add(Pair.of("renderClouds", String.valueOf(this.renderClouds)))
            .add(Pair.of("renderDistance", String.valueOf(this.renderDistance)))
            .add(Pair.of("simulationDistance", String.valueOf(this.simulationDistance)))
            .add(Pair.of("resourcePacks", String.valueOf(this.resourcePacks)))
            .add(Pair.of("screenEffectScale", String.valueOf(this.screenEffectScale)))
            .add(Pair.of("syncChunkWrites", String.valueOf(this.syncWrites)))
            .add(Pair.of("useNativeTransport", String.valueOf(this.useNativeTransport)))
            .add(Pair.of("soundDevice", String.valueOf(this.soundDevice)))
            .build();
        return immutableList.stream().map(entry -> entry.getFirst() + ": " + entry.getSecond()).collect(Collectors.joining(System.lineSeparator()));
    }

    public void setServerRenderDistance(int serverRenderDistance) {
        this.serverRenderDistance = serverRenderDistance;
    }

    public int getEffectiveRenderDistance() {
        return this.serverRenderDistance > 0 ? Math.min(this.renderDistance, this.serverRenderDistance) : this.renderDistance;
    }

    @Environment(EnvType.CLIENT)
    interface FieldAccess {
        int process(String name, int value);

        boolean process(String name, boolean value);

        String process(String name, String value);

        double process(String name, double value);

        float process(String name, float value);

        <T> T process(String name, T value, Function<String, T> stringValuefier, Function<T, String> valueStringifier);

        <T> T process(String name, T value, IntFunction<T> intValuefier, ToIntFunction<T> valueIntifier);
    }
}

