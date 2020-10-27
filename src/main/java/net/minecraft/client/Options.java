package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.VideoMode;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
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
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final TypeToken<List<String>> RESOURCE_PACK_TYPE = new TypeToken<List<String>>() {
    };
    private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
    public double sensitivity = 0.5;
    public int renderDistance = -1;
    public float entityDistanceScaling = 1.0F;
    public int framerateLimit = 120;
    public CloudStatus renderClouds;
    public GraphicsStatus graphicsMode;
    public AmbientOcclusionStatus ambientOcclusion;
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
    public double chatHeightUnfocused;
    public double chatHeightFocused;
    public double chatDelay;
    public int mipmapLevels;
    private final Map<SoundSource, Float> sourceVolumes;
    public boolean useNativeTransport;
    public AttackIndicatorStatus attackIndicator;
    public TutorialSteps tutorialStep;
    public boolean joinedFirstServer;
    public int biomeBlendRadius;
    public double mouseWheelSensitivity;
    public boolean rawMouseInput;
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
    public boolean reducedDebugInfo;
    public boolean snooperEnabled;
    public boolean showSubtitles;
    public boolean backgroundForChatOnly;
    public boolean touchscreen;
    public boolean fullscreen;
    public boolean bobView;
    public boolean toggleCrouch;
    public boolean toggleSprint;
    public boolean skipMultiplayerWarning;
    public boolean hideMatchedNames;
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
    public double fov;
    public float screenEffectScale;
    public float fovEffectScale;
    public double gamma;
    public int guiScale;
    public ParticleStatus particles;
    public NarratorStatus narratorStatus;
    public String languageCode;
    public boolean syncWrites;

    public Options(Minecraft minecraft, File file) {
        this.renderClouds = CloudStatus.FANCY;
        this.graphicsMode = GraphicsStatus.FANCY;
        this.ambientOcclusion = AmbientOcclusionStatus.MAX;
        this.resourcePacks = Lists.newArrayList();
        this.incompatibleResourcePacks = Lists.newArrayList();
        this.chatVisibility = ChatVisiblity.FULL;
        this.chatOpacity = 1.0;
        this.chatLineSpacing = 0.0;
        this.textBackgroundOpacity = 0.5;
        this.pauseOnLostFocus = true;
        this.modelParts = Sets.newHashSet((Object[])PlayerModelPart.values());
        this.mainHand = HumanoidArm.RIGHT;
        this.heldItemTooltips = true;
        this.chatScale = 1.0;
        this.chatWidth = 1.0;
        this.chatHeightUnfocused = 0.44366195797920227;
        this.chatHeightFocused = 1.0;
        this.chatDelay = 0.0;
        this.mipmapLevels = 4;
        this.sourceVolumes = Maps.newEnumMap(SoundSource.class);
        this.useNativeTransport = true;
        this.attackIndicator = AttackIndicatorStatus.CROSSHAIR;
        this.tutorialStep = TutorialSteps.MOVEMENT;
        this.joinedFirstServer = false;
        this.biomeBlendRadius = 2;
        this.mouseWheelSensitivity = 1.0;
        this.rawMouseInput = true;
        this.glDebugVerbosity = 1;
        this.autoJump = true;
        this.autoSuggestions = true;
        this.chatColors = true;
        this.chatLinks = true;
        this.chatLinksPrompt = true;
        this.enableVsync = true;
        this.entityShadows = true;
        this.realmsNotifications = true;
        this.snooperEnabled = true;
        this.backgroundForChatOnly = true;
        this.bobView = true;
        this.hideMatchedNames = true;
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
        this.fov = 70.0;
        this.screenEffectScale = 1.0F;
        this.fovEffectScale = 1.0F;
        this.particles = ParticleStatus.ALL;
        this.narratorStatus = NarratorStatus.OFF;
        this.languageCode = "en_us";
        this.minecraft = minecraft;
        this.optionsFile = new File(file, "options.txt");
        if (minecraft.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            Option.RENDER_DISTANCE.setMaxValue(32.0F);
        } else {
            Option.RENDER_DISTANCE.setMaxValue(16.0F);
        }

        this.renderDistance = minecraft.is64Bit() ? 12 : 8;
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

    public void load() {
        try {
            if (!this.optionsFile.exists()) {
                return;
            }

            this.sourceVolumes.clear();
            CompoundTag compoundTag = new CompoundTag();
            BufferedReader bufferedReader = Files.newReader(this.optionsFile, Charsets.UTF_8);
            Throwable var3 = null;

            try {
                bufferedReader.lines().forEach((stringx) -> {
                    try {
                        Iterator<String> iterator = OPTION_SPLITTER.split(stringx).iterator();
                        compoundTag.putString((String)iterator.next(), (String)iterator.next());
                    } catch (Exception var3) {
                        LOGGER.warn((String)"Skipping bad option: {}", (Object)stringx);
                    }

                });
            } catch (Throwable var17) {
                var3 = var17;
                throw var17;
            } finally {
                if (bufferedReader != null) {
                    if (var3 != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable var16) {
                            var3.addSuppressed(var16);
                        }
                    } else {
                        bufferedReader.close();
                    }
                }

            }

            CompoundTag compoundTag2 = this.dataFix(compoundTag);
            if (!compoundTag2.contains("graphicsMode") && compoundTag2.contains("fancyGraphics")) {
                if ("true".equals(compoundTag2.getString("fancyGraphics"))) {
                    this.graphicsMode = GraphicsStatus.FANCY;
                } else {
                    this.graphicsMode = GraphicsStatus.FAST;
                }
            }

            Iterator var22 = compoundTag2.getAllKeys().iterator();

            while(var22.hasNext()) {
                String string = (String)var22.next();
                String string2 = compoundTag2.getString(string);

                try {
                    if ("autoJump".equals(string)) {
                        Option.AUTO_JUMP.set(this, string2);
                    }

                    if ("autoSuggestions".equals(string)) {
                        Option.AUTO_SUGGESTIONS.set(this, string2);
                    }

                    if ("chatColors".equals(string)) {
                        Option.CHAT_COLOR.set(this, string2);
                    }

                    if ("chatLinks".equals(string)) {
                        Option.CHAT_LINKS.set(this, string2);
                    }

                    if ("chatLinksPrompt".equals(string)) {
                        Option.CHAT_LINKS_PROMPT.set(this, string2);
                    }

                    if ("enableVsync".equals(string)) {
                        Option.ENABLE_VSYNC.set(this, string2);
                    }

                    if ("entityShadows".equals(string)) {
                        Option.ENTITY_SHADOWS.set(this, string2);
                    }

                    if ("forceUnicodeFont".equals(string)) {
                        Option.FORCE_UNICODE_FONT.set(this, string2);
                    }

                    if ("discrete_mouse_scroll".equals(string)) {
                        Option.DISCRETE_MOUSE_SCROLL.set(this, string2);
                    }

                    if ("invertYMouse".equals(string)) {
                        Option.INVERT_MOUSE.set(this, string2);
                    }

                    if ("realmsNotifications".equals(string)) {
                        Option.REALMS_NOTIFICATIONS.set(this, string2);
                    }

                    if ("reducedDebugInfo".equals(string)) {
                        Option.REDUCED_DEBUG_INFO.set(this, string2);
                    }

                    if ("showSubtitles".equals(string)) {
                        Option.SHOW_SUBTITLES.set(this, string2);
                    }

                    if ("snooperEnabled".equals(string)) {
                        Option.SNOOPER_ENABLED.set(this, string2);
                    }

                    if ("touchscreen".equals(string)) {
                        Option.TOUCHSCREEN.set(this, string2);
                    }

                    if ("fullscreen".equals(string)) {
                        Option.USE_FULLSCREEN.set(this, string2);
                    }

                    if ("bobView".equals(string)) {
                        Option.VIEW_BOBBING.set(this, string2);
                    }

                    if ("toggleCrouch".equals(string)) {
                        this.toggleCrouch = "true".equals(string2);
                    }

                    if ("toggleSprint".equals(string)) {
                        this.toggleSprint = "true".equals(string2);
                    }

                    if ("mouseSensitivity".equals(string)) {
                        this.sensitivity = (double)readFloat(string2);
                    }

                    if ("fov".equals(string)) {
                        this.fov = (double)(readFloat(string2) * 40.0F + 70.0F);
                    }

                    if ("screenEffectScale".equals(string)) {
                        this.screenEffectScale = readFloat(string2);
                    }

                    if ("fovEffectScale".equals(string)) {
                        this.fovEffectScale = readFloat(string2);
                    }

                    if ("gamma".equals(string)) {
                        this.gamma = (double)readFloat(string2);
                    }

                    if ("renderDistance".equals(string)) {
                        this.renderDistance = Integer.parseInt(string2);
                    }

                    if ("entityDistanceScaling".equals(string)) {
                        this.entityDistanceScaling = Float.parseFloat(string2);
                    }

                    if ("guiScale".equals(string)) {
                        this.guiScale = Integer.parseInt(string2);
                    }

                    if ("particles".equals(string)) {
                        this.particles = ParticleStatus.byId(Integer.parseInt(string2));
                    }

                    if ("maxFps".equals(string)) {
                        this.framerateLimit = Integer.parseInt(string2);
                        if (this.minecraft.getWindow() != null) {
                            this.minecraft.getWindow().setFramerateLimit(this.framerateLimit);
                        }
                    }

                    if ("difficulty".equals(string)) {
                        this.difficulty = Difficulty.byId(Integer.parseInt(string2));
                    }

                    if ("graphicsMode".equals(string)) {
                        this.graphicsMode = GraphicsStatus.byId(Integer.parseInt(string2));
                    }

                    if ("tutorialStep".equals(string)) {
                        this.tutorialStep = TutorialSteps.getByName(string2);
                    }

                    if ("ao".equals(string)) {
                        if ("true".equals(string2)) {
                            this.ambientOcclusion = AmbientOcclusionStatus.MAX;
                        } else if ("false".equals(string2)) {
                            this.ambientOcclusion = AmbientOcclusionStatus.OFF;
                        } else {
                            this.ambientOcclusion = AmbientOcclusionStatus.byId(Integer.parseInt(string2));
                        }
                    }

                    if ("renderClouds".equals(string)) {
                        if ("true".equals(string2)) {
                            this.renderClouds = CloudStatus.FANCY;
                        } else if ("false".equals(string2)) {
                            this.renderClouds = CloudStatus.OFF;
                        } else if ("fast".equals(string2)) {
                            this.renderClouds = CloudStatus.FAST;
                        }
                    }

                    if ("attackIndicator".equals(string)) {
                        this.attackIndicator = AttackIndicatorStatus.byId(Integer.parseInt(string2));
                    }

                    if ("resourcePacks".equals(string)) {
                        this.resourcePacks = (List)GsonHelper.fromJson(GSON, string2, RESOURCE_PACK_TYPE);
                        if (this.resourcePacks == null) {
                            this.resourcePacks = Lists.newArrayList();
                        }
                    }

                    if ("incompatibleResourcePacks".equals(string)) {
                        this.incompatibleResourcePacks = (List)GsonHelper.fromJson(GSON, string2, RESOURCE_PACK_TYPE);
                        if (this.incompatibleResourcePacks == null) {
                            this.incompatibleResourcePacks = Lists.newArrayList();
                        }
                    }

                    if ("lastServer".equals(string)) {
                        this.lastMpIp = string2;
                    }

                    if ("lang".equals(string)) {
                        this.languageCode = string2;
                    }

                    if ("chatVisibility".equals(string)) {
                        this.chatVisibility = ChatVisiblity.byId(Integer.parseInt(string2));
                    }

                    if ("chatOpacity".equals(string)) {
                        this.chatOpacity = (double)readFloat(string2);
                    }

                    if ("chatLineSpacing".equals(string)) {
                        this.chatLineSpacing = (double)readFloat(string2);
                    }

                    if ("textBackgroundOpacity".equals(string)) {
                        this.textBackgroundOpacity = (double)readFloat(string2);
                    }

                    if ("backgroundForChatOnly".equals(string)) {
                        this.backgroundForChatOnly = "true".equals(string2);
                    }

                    if ("fullscreenResolution".equals(string)) {
                        this.fullscreenVideoModeString = string2;
                    }

                    if ("hideServerAddress".equals(string)) {
                        this.hideServerAddress = "true".equals(string2);
                    }

                    if ("advancedItemTooltips".equals(string)) {
                        this.advancedItemTooltips = "true".equals(string2);
                    }

                    if ("pauseOnLostFocus".equals(string)) {
                        this.pauseOnLostFocus = "true".equals(string2);
                    }

                    if ("overrideHeight".equals(string)) {
                        this.overrideHeight = Integer.parseInt(string2);
                    }

                    if ("overrideWidth".equals(string)) {
                        this.overrideWidth = Integer.parseInt(string2);
                    }

                    if ("heldItemTooltips".equals(string)) {
                        this.heldItemTooltips = "true".equals(string2);
                    }

                    if ("chatHeightFocused".equals(string)) {
                        this.chatHeightFocused = (double)readFloat(string2);
                    }

                    if ("chatDelay".equals(string)) {
                        this.chatDelay = (double)readFloat(string2);
                    }

                    if ("chatHeightUnfocused".equals(string)) {
                        this.chatHeightUnfocused = (double)readFloat(string2);
                    }

                    if ("chatScale".equals(string)) {
                        this.chatScale = (double)readFloat(string2);
                    }

                    if ("chatWidth".equals(string)) {
                        this.chatWidth = (double)readFloat(string2);
                    }

                    if ("mipmapLevels".equals(string)) {
                        this.mipmapLevels = Integer.parseInt(string2);
                    }

                    if ("useNativeTransport".equals(string)) {
                        this.useNativeTransport = "true".equals(string2);
                    }

                    if ("mainHand".equals(string)) {
                        this.mainHand = "left".equals(string2) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
                    }

                    if ("narrator".equals(string)) {
                        this.narratorStatus = NarratorStatus.byId(Integer.parseInt(string2));
                    }

                    if ("biomeBlendRadius".equals(string)) {
                        this.biomeBlendRadius = Integer.parseInt(string2);
                    }

                    if ("mouseWheelSensitivity".equals(string)) {
                        this.mouseWheelSensitivity = (double)readFloat(string2);
                    }

                    if ("rawMouseInput".equals(string)) {
                        this.rawMouseInput = "true".equals(string2);
                    }

                    if ("glDebugVerbosity".equals(string)) {
                        this.glDebugVerbosity = Integer.parseInt(string2);
                    }

                    if ("skipMultiplayerWarning".equals(string)) {
                        this.skipMultiplayerWarning = "true".equals(string2);
                    }

                    if ("hideMatchedNames".equals(string)) {
                        this.hideMatchedNames = "true".equals(string2);
                    }

                    if ("joinedFirstServer".equals(string)) {
                        this.joinedFirstServer = "true".equals(string2);
                    }

                    if ("syncChunkWrites".equals(string)) {
                        this.syncWrites = "true".equals(string2);
                    }

                    KeyMapping[] var6 = this.keyMappings;
                    int var7 = var6.length;

                    int var8;
                    for(var8 = 0; var8 < var7; ++var8) {
                        KeyMapping keyMapping = var6[var8];
                        if (string.equals("key_" + keyMapping.getName())) {
                            keyMapping.setKey(InputConstants.getKey(string2));
                        }
                    }

                    SoundSource[] var23 = SoundSource.values();
                    var7 = var23.length;

                    for(var8 = 0; var8 < var7; ++var8) {
                        SoundSource soundSource = var23[var8];
                        if (string.equals("soundCategory_" + soundSource.getName())) {
                            this.sourceVolumes.put(soundSource, readFloat(string2));
                        }
                    }

                    PlayerModelPart[] var24 = PlayerModelPart.values();
                    var7 = var24.length;

                    for(var8 = 0; var8 < var7; ++var8) {
                        PlayerModelPart playerModelPart = var24[var8];
                        if (string.equals("modelPart_" + playerModelPart.getId())) {
                            this.setModelPart(playerModelPart, "true".equals(string2));
                        }
                    }
                } catch (Exception var19) {
                    LOGGER.warn((String)"Skipping bad option: {}:{}", (Object)string, (Object)string2);
                }
            }

            KeyMapping.resetMapping();
        } catch (Exception var20) {
            LOGGER.error((String)"Failed to load options", (Throwable)var20);
        }

    }

    private CompoundTag dataFix(CompoundTag compoundTag) {
        int i = 0;

        try {
            i = Integer.parseInt(compoundTag.getString("version"));
        } catch (RuntimeException var4) {
        }

        return NbtUtils.update(this.minecraft.getFixerUpper(), DataFixTypes.OPTIONS, compoundTag, i);
    }

    private static float readFloat(String string) {
        if ("true".equals(string)) {
            return 1.0F;
        } else {
            return "false".equals(string) ? 0.0F : Float.parseFloat(string);
        }
    }

    public void save() {
        try {
            PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8));
            Throwable var2 = null;

            try {
                printWriter.println("version:" + SharedConstants.getCurrentVersion().getWorldVersion());
                printWriter.println("autoJump:" + Option.AUTO_JUMP.get(this));
                printWriter.println("autoSuggestions:" + Option.AUTO_SUGGESTIONS.get(this));
                printWriter.println("chatColors:" + Option.CHAT_COLOR.get(this));
                printWriter.println("chatLinks:" + Option.CHAT_LINKS.get(this));
                printWriter.println("chatLinksPrompt:" + Option.CHAT_LINKS_PROMPT.get(this));
                printWriter.println("enableVsync:" + Option.ENABLE_VSYNC.get(this));
                printWriter.println("entityShadows:" + Option.ENTITY_SHADOWS.get(this));
                printWriter.println("forceUnicodeFont:" + Option.FORCE_UNICODE_FONT.get(this));
                printWriter.println("discrete_mouse_scroll:" + Option.DISCRETE_MOUSE_SCROLL.get(this));
                printWriter.println("invertYMouse:" + Option.INVERT_MOUSE.get(this));
                printWriter.println("realmsNotifications:" + Option.REALMS_NOTIFICATIONS.get(this));
                printWriter.println("reducedDebugInfo:" + Option.REDUCED_DEBUG_INFO.get(this));
                printWriter.println("snooperEnabled:" + Option.SNOOPER_ENABLED.get(this));
                printWriter.println("showSubtitles:" + Option.SHOW_SUBTITLES.get(this));
                printWriter.println("touchscreen:" + Option.TOUCHSCREEN.get(this));
                printWriter.println("fullscreen:" + Option.USE_FULLSCREEN.get(this));
                printWriter.println("bobView:" + Option.VIEW_BOBBING.get(this));
                printWriter.println("toggleCrouch:" + this.toggleCrouch);
                printWriter.println("toggleSprint:" + this.toggleSprint);
                printWriter.println("mouseSensitivity:" + this.sensitivity);
                printWriter.println("fov:" + (this.fov - 70.0) / 40.0);
                printWriter.println("screenEffectScale:" + this.screenEffectScale);
                printWriter.println("fovEffectScale:" + this.fovEffectScale);
                printWriter.println("gamma:" + this.gamma);
                printWriter.println("renderDistance:" + this.renderDistance);
                printWriter.println("entityDistanceScaling:" + this.entityDistanceScaling);
                printWriter.println("guiScale:" + this.guiScale);
                printWriter.println("particles:" + this.particles.getId());
                printWriter.println("maxFps:" + this.framerateLimit);
                printWriter.println("difficulty:" + this.difficulty.getId());
                printWriter.println("graphicsMode:" + this.graphicsMode.getId());
                printWriter.println("ao:" + this.ambientOcclusion.getId());
                printWriter.println("biomeBlendRadius:" + this.biomeBlendRadius);
                switch (this.renderClouds) {
                    case FANCY:
                        printWriter.println("renderClouds:true");
                        break;
                    case FAST:
                        printWriter.println("renderClouds:fast");
                        break;
                    case OFF:
                        printWriter.println("renderClouds:false");
                }

                printWriter.println("resourcePacks:" + GSON.toJson((Object)this.resourcePacks));
                printWriter.println("incompatibleResourcePacks:" + GSON.toJson((Object)this.incompatibleResourcePacks));
                printWriter.println("lastServer:" + this.lastMpIp);
                printWriter.println("lang:" + this.languageCode);
                printWriter.println("chatVisibility:" + this.chatVisibility.getId());
                printWriter.println("chatOpacity:" + this.chatOpacity);
                printWriter.println("chatLineSpacing:" + this.chatLineSpacing);
                printWriter.println("textBackgroundOpacity:" + this.textBackgroundOpacity);
                printWriter.println("backgroundForChatOnly:" + this.backgroundForChatOnly);
                if (this.minecraft.getWindow().getPreferredFullscreenVideoMode().isPresent()) {
                    printWriter.println("fullscreenResolution:" + ((VideoMode)this.minecraft.getWindow().getPreferredFullscreenVideoMode().get()).write());
                }

                printWriter.println("hideServerAddress:" + this.hideServerAddress);
                printWriter.println("advancedItemTooltips:" + this.advancedItemTooltips);
                printWriter.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
                printWriter.println("overrideWidth:" + this.overrideWidth);
                printWriter.println("overrideHeight:" + this.overrideHeight);
                printWriter.println("heldItemTooltips:" + this.heldItemTooltips);
                printWriter.println("chatHeightFocused:" + this.chatHeightFocused);
                printWriter.println("chatDelay: " + this.chatDelay);
                printWriter.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
                printWriter.println("chatScale:" + this.chatScale);
                printWriter.println("chatWidth:" + this.chatWidth);
                printWriter.println("mipmapLevels:" + this.mipmapLevels);
                printWriter.println("useNativeTransport:" + this.useNativeTransport);
                printWriter.println("mainHand:" + (this.mainHand == HumanoidArm.LEFT ? "left" : "right"));
                printWriter.println("attackIndicator:" + this.attackIndicator.getId());
                printWriter.println("narrator:" + this.narratorStatus.getId());
                printWriter.println("tutorialStep:" + this.tutorialStep.getName());
                printWriter.println("mouseWheelSensitivity:" + this.mouseWheelSensitivity);
                printWriter.println("rawMouseInput:" + Option.RAW_MOUSE_INPUT.get(this));
                printWriter.println("glDebugVerbosity:" + this.glDebugVerbosity);
                printWriter.println("skipMultiplayerWarning:" + this.skipMultiplayerWarning);
                printWriter.println("hideMatchedNames:" + this.hideMatchedNames);
                printWriter.println("joinedFirstServer:" + this.joinedFirstServer);
                printWriter.println("syncChunkWrites:" + this.syncWrites);
                KeyMapping[] var3 = this.keyMappings;
                int var4 = var3.length;

                int var5;
                for(var5 = 0; var5 < var4; ++var5) {
                    KeyMapping keyMapping = var3[var5];
                    printWriter.println("key_" + keyMapping.getName() + ":" + keyMapping.saveString());
                }

                SoundSource[] var18 = SoundSource.values();
                var4 = var18.length;

                for(var5 = 0; var5 < var4; ++var5) {
                    SoundSource soundSource = var18[var5];
                    printWriter.println("soundCategory_" + soundSource.getName() + ":" + this.getSoundSourceVolume(soundSource));
                }

                PlayerModelPart[] var19 = PlayerModelPart.values();
                var4 = var19.length;

                for(var5 = 0; var5 < var4; ++var5) {
                    PlayerModelPart playerModelPart = var19[var5];
                    printWriter.println("modelPart_" + playerModelPart.getId() + ":" + this.modelParts.contains(playerModelPart));
                }
            } catch (Throwable var15) {
                var2 = var15;
                throw var15;
            } finally {
                if (printWriter != null) {
                    if (var2 != null) {
                        try {
                            printWriter.close();
                        } catch (Throwable var14) {
                            var2.addSuppressed(var14);
                        }
                    } else {
                        printWriter.close();
                    }
                }

            }
        } catch (Exception var17) {
            LOGGER.error((String)"Failed to save options", (Throwable)var17);
        }

        this.broadcastOptions();
    }

    public float getSoundSourceVolume(SoundSource soundSource) {
        return this.sourceVolumes.containsKey(soundSource) ? (Float)this.sourceVolumes.get(soundSource) : 1.0F;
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

            this.minecraft.player.connection.send((Packet)(new ServerboundClientInformationPacket(this.languageCode, this.renderDistance, this.chatVisibility, this.chatColors, i, this.mainHand)));
        }

    }

    public Set<PlayerModelPart> getModelParts() {
        return ImmutableSet.copyOf((Collection)this.modelParts);
    }

    public void setModelPart(PlayerModelPart playerModelPart, boolean bl) {
        if (bl) {
            this.modelParts.add(playerModelPart);
        } else {
            this.modelParts.remove(playerModelPart);
        }

        this.broadcastOptions();
    }

    public void toggleModelPart(PlayerModelPart playerModelPart) {
        if (this.getModelParts().contains(playerModelPart)) {
            this.modelParts.remove(playerModelPart);
        } else {
            this.modelParts.add(playerModelPart);
        }

        this.broadcastOptions();
    }

    public CloudStatus getCloudsType() {
        return this.renderDistance >= 4 ? this.renderClouds : CloudStatus.OFF;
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
}

