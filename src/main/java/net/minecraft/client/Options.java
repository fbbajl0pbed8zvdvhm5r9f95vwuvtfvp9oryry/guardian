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
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Options {
    static final Logger LOGGER = LogManager.getLogger();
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
    public boolean darkMojangStudiosBackground;
    public double sensitivity = 0.5;
    public int renderDistance;
    public float entityDistanceScaling = 1.0F;
    public int framerateLimit = 120;
    public CloudStatus renderClouds = CloudStatus.FANCY;
    public GraphicsStatus graphicsMode = GraphicsStatus.FANCY;
    public AmbientOcclusionStatus ambientOcclusion = AmbientOcclusionStatus.MAX;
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
    public boolean reducedDebugInfo;
    public boolean snooperEnabled = true;
    public boolean showSubtitles;
    public boolean backgroundForChatOnly = true;
    public boolean touchscreen;
    public boolean fullscreen;
    public boolean bobView = true;
    public boolean toggleCrouch;
    public boolean toggleSprint;
    public boolean skipMultiplayerWarning;
    public boolean hideMatchedNames = true;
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
    public boolean syncWrites;

    public Options(Minecraft minecraft, File gameDirectory) {
        this.minecraft = minecraft;
        this.optionsFile = new File(gameDirectory, "options.txt");
        if (minecraft.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            Option.RENDER_DISTANCE.setMaxValue(32.0F);
        } else {
            Option.RENDER_DISTANCE.setMaxValue(16.0F);
        }

        this.renderDistance = minecraft.is64Bit() ? 12 : 8;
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

    private void processOptions(Options.FieldAccess fieldAccess) {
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
        this.snooperEnabled = fieldAccess.process("snooperEnabled", this.snooperEnabled);
        this.showSubtitles = fieldAccess.process("showSubtitles", this.showSubtitles);
        this.touchscreen = fieldAccess.process("touchscreen", this.touchscreen);
        this.fullscreen = fieldAccess.process("fullscreen", this.fullscreen);
        this.bobView = fieldAccess.process("bobView", this.bobView);
        this.toggleCrouch = fieldAccess.process("toggleCrouch", this.toggleCrouch);
        this.toggleSprint = fieldAccess.process("toggleSprint", this.toggleSprint);
        this.darkMojangStudiosBackground = fieldAccess.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
        this.sensitivity = fieldAccess.process("mouseSensitivity", this.sensitivity);
        this.fov = fieldAccess.process("fov", (this.fov - 70.0) / 40.0) * 40.0 + 70.0;
        this.screenEffectScale = fieldAccess.process("screenEffectScale", this.screenEffectScale);
        this.fovEffectScale = fieldAccess.process("fovEffectScale", this.fovEffectScale);
        this.gamma = fieldAccess.process("gamma", this.gamma);
        this.renderDistance = fieldAccess.process("renderDistance", this.renderDistance);
        this.entityDistanceScaling = fieldAccess.process("entityDistanceScaling", this.entityDistanceScaling);
        this.guiScale = fieldAccess.process("guiScale", this.guiScale);
        this.particles = fieldAccess.process("particles", this.particles, ParticleStatus::byId, ParticleStatus::getId);
        this.framerateLimit = fieldAccess.process("maxFps", this.framerateLimit);
        this.difficulty = fieldAccess.process("difficulty", this.difficulty, Difficulty::byId, Difficulty::getId);
        this.graphicsMode = fieldAccess.process("graphicsMode", this.graphicsMode, GraphicsStatus::byId, GraphicsStatus::getId);
        this.ambientOcclusion = fieldAccess.process(
            "ao", this.ambientOcclusion, Options::readAmbientOcclusion, ambientOcclusionStatus -> Integer.toString(ambientOcclusionStatus.getId())
        );
        this.biomeBlendRadius = fieldAccess.process("biomeBlendRadius", this.biomeBlendRadius);
        this.renderClouds = fieldAccess.process("renderClouds", this.renderClouds, Options::readCloudStatus, Options::writeCloudStatus);
        this.resourcePacks = fieldAccess.process("resourcePacks", this.resourcePacks, Options::readPackList, GSON::toJson);
        this.incompatibleResourcePacks = fieldAccess.process("incompatibleResourcePacks", this.incompatibleResourcePacks, Options::readPackList, GSON::toJson);
        this.lastMpIp = fieldAccess.process("lastServer", this.lastMpIp);
        this.languageCode = fieldAccess.process("lang", this.languageCode);
        this.chatVisibility = fieldAccess.process("chatVisibility", this.chatVisibility, ChatVisiblity::byId, ChatVisiblity::getId);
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
        this.chatHeightFocused = fieldAccess.process("chatHeightFocused", this.chatHeightFocused);
        this.chatDelay = fieldAccess.process("chatDelay", this.chatDelay);
        this.chatHeightUnfocused = fieldAccess.process("chatHeightUnfocused", this.chatHeightUnfocused);
        this.chatScale = fieldAccess.process("chatScale", this.chatScale);
        this.chatWidth = fieldAccess.process("chatWidth", this.chatWidth);
        this.mipmapLevels = fieldAccess.process("mipmapLevels", this.mipmapLevels);
        this.useNativeTransport = fieldAccess.process("useNativeTransport", this.useNativeTransport);
        this.mainHand = fieldAccess.process("mainHand", this.mainHand, Options::readMainHand, Options::writeMainHand);
        this.attackIndicator = fieldAccess.process("attackIndicator", this.attackIndicator, AttackIndicatorStatus::byId, AttackIndicatorStatus::getId);
        this.narratorStatus = fieldAccess.process("narrator", this.narratorStatus, NarratorStatus::byId, NarratorStatus::getId);
        this.tutorialStep = fieldAccess.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, TutorialSteps::getName);
        this.mouseWheelSensitivity = fieldAccess.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
        this.rawMouseInput = fieldAccess.process("rawMouseInput", this.rawMouseInput);
        this.glDebugVerbosity = fieldAccess.process("glDebugVerbosity", this.glDebugVerbosity);
        this.skipMultiplayerWarning = fieldAccess.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
        this.hideMatchedNames = fieldAccess.process("hideMatchedNames", this.hideMatchedNames);
        this.joinedFirstServer = fieldAccess.process("joinedFirstServer", this.joinedFirstServer);
        this.hideBundleTutorial = fieldAccess.process("hideBundleTutorial", this.hideBundleTutorial);
        this.syncWrites = fieldAccess.process("syncChunkWrites", this.syncWrites);

        for (KeyMapping keyMapping : this.keyMappings) {
            String string = keyMapping.saveString();
            String string2 = fieldAccess.process("key_" + keyMapping.getName(), string);
            if (!string.equals(string2)) {
                keyMapping.setKey(InputConstants.getKey(string2));
            }
        }

        for (SoundSource soundSource : SoundSource.values()) {
            this.sourceVolumes
                .computeFloat(
                    soundSource, (soundSourcex, float_) -> fieldAccess.process("soundCategory_" + soundSourcex.getName(), float_ != null ? float_ : 1.0F)
                );
        }

        for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
            boolean bl = this.modelParts.contains(playerModelPart);
            boolean bl2 = fieldAccess.process("modelPart_" + playerModelPart.getId(), bl);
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
                private String getValueOrNull(String string) {
                    return compoundTag2.contains(string) ? compoundTag2.getString(string) : null;
                }

                @Override
                public int process(String prefix, int value) {
                    String string = this.getValueOrNull(prefix);
                    if (string != null) {
                        try {
                            return Integer.parseInt(string);
                        } catch (NumberFormatException numberFormatException) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", prefix, string, numberFormatException);
                        }
                    }

                    return value;
                }

                @Override
                public boolean process(String prefix, boolean value) {
                    String string = this.getValueOrNull(prefix);
                    return string != null ? Options.isTrue(string) : value;
                }

                @Override
                public String process(String prefix, String value) {
                    return MoreObjects.firstNonNull(this.getValueOrNull(prefix), value);
                }

                @Override
                public double process(String prefix, double value) {
                    String string = this.getValueOrNull(prefix);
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
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", prefix, string, numberFormatException);
                        return value;
                    }
                }

                @Override
                public float process(String prefix, float value) {
                    String string = this.getValueOrNull(prefix);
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
                        Options.LOGGER.warn("Invalid floating point value for option {} = {}", prefix, string, numberFormatException);
                        return value;
                    }
                }

                @Override
                public <T> T process(String prefix, T object, Function<String, T> function, Function<T, String> function2) {
                    String string = this.getValueOrNull(prefix);
                    return string == null ? object : function.apply(string);
                }

                @Override
                public <T> T process(String prefix, T object, IntFunction<T> intFunction, ToIntFunction<T> toIntFunction) {
                    String string = this.getValueOrNull(prefix);
                    if (string != null) {
                        try {
                            return intFunction.apply(Integer.parseInt(string));
                        } catch (Exception exception) {
                            Options.LOGGER.warn("Invalid integer value for option {} = {}", prefix, string, exception);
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
                public void writePrefix(String prefix) {
                    printWriter.print(prefix);
                    printWriter.print(':');
                }

                @Override
                public int process(String prefix, int value) {
                    this.writePrefix(prefix);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public boolean process(String prefix, boolean value) {
                    this.writePrefix(prefix);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public String process(String prefix, String value) {
                    this.writePrefix(prefix);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public double process(String prefix, double value) {
                    this.writePrefix(prefix);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public float process(String prefix, float value) {
                    this.writePrefix(prefix);
                    printWriter.println(value);
                    return value;
                }

                @Override
                public <T> T process(String prefix, T object, Function<String, T> function, Function<T, String> function2) {
                    this.writePrefix(prefix);
                    printWriter.println(function2.apply(object));
                    return object;
                }

                @Override
                public <T> T process(String prefix, T object, IntFunction<T> intFunction, ToIntFunction<T> toIntFunction) {
                    this.writePrefix(prefix);
                    printWriter.println(toIntFunction.applyAsInt(object));
                    return object;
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
                        this.languageCode, this.renderDistance, this.chatVisibility, this.chatColors, i, this.mainHand, this.minecraft.isTextFilteringEnabled()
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
        return this.renderDistance >= 4 ? this.renderClouds : CloudStatus.OFF;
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

    private static List<String> readPackList(String string) {
        List<String> list = GsonHelper.fromJson(GSON, string, RESOURCE_PACK_TYPE);
        return list != null ? list : Lists.newArrayList();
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

    private static HumanoidArm readMainHand(String hand) {
        return "left".equals(hand) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    private static String writeMainHand(HumanoidArm humanoidArm) {
        return humanoidArm == HumanoidArm.LEFT ? "left" : "right";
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
            .add(Pair.of("resourcePacks", String.valueOf(this.resourcePacks)))
            .add(Pair.of("screenEffectScale", String.valueOf(this.screenEffectScale)))
            .add(Pair.of("syncChunkWrites", String.valueOf(this.syncWrites)))
            .add(Pair.of("useNativeTransport", String.valueOf(this.useNativeTransport)))
            .build();
        return immutableList.stream().map(pair -> pair.getFirst() + ": " + pair.getSecond()).collect(Collectors.joining(System.lineSeparator()));
    }

    @Environment(EnvType.CLIENT)
    interface FieldAccess {
        int process(String prefix, int value);

        boolean process(String prefix, boolean value);

        String process(String prefix, String value);

        double process(String prefix, double value);

        float process(String prefix, float value);

        <T> T process(String prefix, T object, Function<String, T> function, Function<T, String> function2);

        <T> T process(String prefix, T object, IntFunction<T> intFunction, ToIntFunction<T> toIntFunction);
    }
}

