package net.minecraft.client.options;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.mojang.datafixers.DataFixTypes;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.platform.InputConstants;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class GameOptions {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final Type STRING_LIST_TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{String.class};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };
    public static final Splitter COLON_SPLITTER = Splitter.on(':');
    private static final String[] GUI_SCALE_SETTINGS = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] STREAM_MIC_TOGGLE_SETTINGS = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    private static final String[] GRAPHICS_SETTINGS = new String[]{"options.off", "options.clouds.fast", "options.clouds.fancy"};
    private static final String[] ATTACK_INDICATOR_SETTINGS = new String[]{"options.off", "options.attack.crosshair", "options.attack.hotbar"};
    public static final String[] NARRATOR_SETTINGS = new String[]{
        "options.narrator.off", "options.narrator.all", "options.narrator.chat", "options.narrator.system"
    };
    public double mouseSensitivity = 0.5;
    public boolean invertMouseY;
    public int viewDistance = -1;
    public boolean viewBobbing = true;
    public boolean fboEnable = true;
    public int fpsLimit = 120;
    public int cloudRenderMode = 2;
    public boolean fancyGraphics = true;
    public int ambientOcclusion = 2;
    public List<String> resourcePacks = Lists.newArrayList();
    public List<String> incompatibleResourcePacks = Lists.newArrayList();
    public PlayerEntity.ChatVisibility chatVisibility = PlayerEntity.ChatVisibility.FULL;
    public boolean chatColors = true;
    public boolean chatLinks = true;
    public boolean chatLinksPrompt = true;
    public double anaglyph = 1.0;
    public boolean snooperEnabled = true;
    public boolean fullscreen;
    @Nullable
    public String fullscreenResolution;
    public boolean vsync = true;
    public boolean useVbo = true;
    public boolean reducedDebugInfo;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnUnfocus = true;
    private final Set<PlayerModelPart> playerModelParts = Sets.newHashSet(PlayerModelPart.values());
    public boolean touchscreen;
    public Arm mainArm = Arm.RIGHT;
    public int overrideWidth;
    public int overrideHeight;
    public boolean itemInHandTooltips = true;
    public double chatScale = 1.0;
    public double chatWidth = 1.0;
    public double unfocusedChatHeight = 0.44366196F;
    public double focusedChatHeight = 1.0;
    public int mipmapLevels = 4;
    private final Map<SoundCategory, Float> soundCategoryVolumes = Maps.newEnumMap(SoundCategory.class);
    public boolean useNativeTransport = true;
    public boolean renderClouds = true;
    public int attackIndicator = 1;
    public boolean enableWeakAttacks;
    public boolean showSubtitles;
    public boolean realmsNotifications = true;
    public boolean autoJump = true;
    public TutorialSteps tutorialStep = TutorialSteps.MOVEMENT;
    public boolean autoSuggestions = true;
    public int biomeBlendRadius = 2;
    public double discreteMouseScroll = 1.0;
    public int glDebugVerbosity = 1;
    public KeyBinding forwardKey = new KeyBinding("key.forward", 87, "key.categories.movement");
    public KeyBinding leftKey = new KeyBinding("key.left", 65, "key.categories.movement");
    public KeyBinding backKey = new KeyBinding("key.back", 83, "key.categories.movement");
    public KeyBinding rightKey = new KeyBinding("key.right", 68, "key.categories.movement");
    public KeyBinding jumpKey = new KeyBinding("key.jump", 32, "key.categories.movement");
    public KeyBinding sneakKey = new KeyBinding("key.sneak", 340, "key.categories.movement");
    public KeyBinding sprintKey = new KeyBinding("key.sprint", 341, "key.categories.movement");
    public KeyBinding inventoryKey = new KeyBinding("key.inventory", 69, "key.categories.inventory");
    public KeyBinding swapHandsKey = new KeyBinding("key.swapHands", 70, "key.categories.inventory");
    public KeyBinding dropKey = new KeyBinding("key.drop", 81, "key.categories.inventory");
    public KeyBinding useKey = new KeyBinding("key.use", InputConstants.Type.MOUSE, 1, "key.categories.gameplay");
    public KeyBinding attackKey = new KeyBinding("key.attack", InputConstants.Type.MOUSE, 0, "key.categories.gameplay");
    public KeyBinding pickItemKey = new KeyBinding("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
    public KeyBinding chatKey = new KeyBinding("key.chat", 84, "key.categories.multiplayer");
    public KeyBinding playerListKey = new KeyBinding("key.playerlist", 258, "key.categories.multiplayer");
    public KeyBinding commandKey = new KeyBinding("key.command", 47, "key.categories.multiplayer");
    public KeyBinding screenshotKey = new KeyBinding("key.screenshot", 291, "key.categories.misc");
    public KeyBinding togglePerspectiveKey = new KeyBinding("key.togglePerspective", 294, "key.categories.misc");
    public KeyBinding smoothCameraKey = new KeyBinding("key.smoothCamera", -1, "key.categories.misc");
    public KeyBinding fullscreenKey = new KeyBinding("key.fullscreen", 300, "key.categories.misc");
    public KeyBinding spectatorOutlinesKey = new KeyBinding("key.spectatorOutlines", -1, "key.categories.misc");
    public KeyBinding advancementsKey = new KeyBinding("key.advancements", 76, "key.categories.misc");
    public KeyBinding[] hotbarKeyBindings = new KeyBinding[]{
        new KeyBinding("key.hotbar.1", 49, "key.categories.inventory"),
        new KeyBinding("key.hotbar.2", 50, "key.categories.inventory"),
        new KeyBinding("key.hotbar.3", 51, "key.categories.inventory"),
        new KeyBinding("key.hotbar.4", 52, "key.categories.inventory"),
        new KeyBinding("key.hotbar.5", 53, "key.categories.inventory"),
        new KeyBinding("key.hotbar.6", 54, "key.categories.inventory"),
        new KeyBinding("key.hotbar.7", 55, "key.categories.inventory"),
        new KeyBinding("key.hotbar.8", 56, "key.categories.inventory"),
        new KeyBinding("key.hotbar.9", 57, "key.categories.inventory")
    };
    public KeyBinding saveToolbarKey = new KeyBinding("key.saveToolbarActivator", 67, "key.categories.creative");
    public KeyBinding loadToolbarKey = new KeyBinding("key.loadToolbarActivator", 88, "key.categories.creative");
    public KeyBinding[] keyBindings = ArrayUtils.addAll(
        new KeyBinding[]{
            this.attackKey,
            this.useKey,
            this.forwardKey,
            this.leftKey,
            this.backKey,
            this.rightKey,
            this.jumpKey,
            this.sneakKey,
            this.sprintKey,
            this.dropKey,
            this.inventoryKey,
            this.chatKey,
            this.playerListKey,
            this.pickItemKey,
            this.commandKey,
            this.screenshotKey,
            this.togglePerspectiveKey,
            this.smoothCameraKey,
            this.fullscreenKey,
            this.spectatorOutlinesKey,
            this.swapHandsKey,
            this.saveToolbarKey,
            this.loadToolbarKey,
            this.advancementsKey
        },
        this.hotbarKeyBindings
    );
    protected Minecraft minecraft;
    private File file;
    public Difficulty difficulty = Difficulty.NORMAL;
    public boolean hideGui;
    public int perspective;
    public boolean debugEnabled;
    public boolean debugProfilerEnabled;
    public boolean debugTpsEnabled;
    public String lastServer = "";
    public boolean smoothCamera;
    public boolean debugCamera;
    public double fov = 70.0;
    public double gamma;
    public float saturation;
    public int guiScale;
    public int particles;
    public int narrator;
    public String language = "en_us";
    public boolean forceUnicodeFont;

    public GameOptions(Minecraft minecraft, File file) {
        this.minecraft = minecraft;
        this.file = new File(file, "options.txt");
        if (minecraft.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            GameOptions.Option.RENDER_DISTANCE.setMax(32.0F);
        } else {
            GameOptions.Option.RENDER_DISTANCE.setMax(16.0F);
        }

        this.viewDistance = minecraft.is64Bit() ? 12 : 8;
        this.load();
    }

    public GameOptions() {
    }

    public void setKeyCode(KeyBinding keyBinding, InputConstants.Key key) {
        keyBinding.setKey(key);
        this.save();
    }

    public void set(GameOptions.Option option, double d) {
        if (option == GameOptions.Option.SENSITIVITY) {
            this.mouseSensitivity = d;
        }

        if (option == GameOptions.Option.FOV) {
            this.fov = d;
        }

        if (option == GameOptions.Option.GAMMA) {
            this.gamma = d;
        }

        if (option == GameOptions.Option.FRAMERATE_LIMIT) {
            this.fpsLimit = (int)d;
        }

        if (option == GameOptions.Option.CHAT_OPACITY) {
            this.anaglyph = d;
            this.minecraft.gui.getChat().reset();
        }

        if (option == GameOptions.Option.CHAT_HEIGHT_FOCUSED) {
            this.focusedChatHeight = d;
            this.minecraft.gui.getChat().reset();
        }

        if (option == GameOptions.Option.CHAT_HEIGHT_UNFOCUSED) {
            this.unfocusedChatHeight = d;
            this.minecraft.gui.getChat().reset();
        }

        if (option == GameOptions.Option.CHAT_WIDTH) {
            this.chatWidth = d;
            this.minecraft.gui.getChat().reset();
        }

        if (option == GameOptions.Option.CHAT_SCALE) {
            this.chatScale = d;
            this.minecraft.gui.getChat().reset();
        }

        if (option == GameOptions.Option.MAPMAP_LEVELS) {
            int i = this.mipmapLevels;
            this.mipmapLevels = (int)d;
            if (i != d) {
                this.minecraft.getBlocksAtlas().setMaxMipLevel(this.mipmapLevels);
                this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                this.minecraft.getBlocksAtlas().setFilter(false, this.mipmapLevels > 0);
                this.minecraft.reloadResourcesAsync();
            }
        }

        if (option == GameOptions.Option.RENDER_DISTANCE) {
            this.viewDistance = (int)d;
            this.minecraft.worldRenderer.onViewChanged();
        }

        if (option == GameOptions.Option.BIOME_BLEND_RADIUS) {
            this.biomeBlendRadius = MathHelper.clamp((int)d, 0, 7);
            this.minecraft.worldRenderer.reload();
        }

        if (option == GameOptions.Option.FULLSCREEN_RESOLUTION) {
            this.minecraft.window.setPreferredFullscreenVideoMode((int)d);
        }

        if (option == GameOptions.Option.MOUSE_WHEEL_SENSITIVITY) {
            this.discreteMouseScroll = d;
        }
    }

    public void set(GameOptions.Option option, int i) {
        if (option == GameOptions.Option.RENDER_DISTANCE) {
            this.set(option, MathHelper.clamp(this.viewDistance + i, option.getMin(), option.getMax()));
        }

        if (option == GameOptions.Option.MAIN_HAND) {
            this.mainArm = this.mainArm.opposite();
        }

        if (option == GameOptions.Option.INVERT_MOUSE) {
            this.invertMouseY = !this.invertMouseY;
        }

        if (option == GameOptions.Option.GUI_SCALE) {
            this.guiScale = Integer.remainderUnsigned(this.guiScale + i, this.minecraft.window.calculateScale(0) + 1);
        }

        if (option == GameOptions.Option.PARTICLES) {
            this.particles = (this.particles + i) % 3;
        }

        if (option == GameOptions.Option.VIEW_BOBBING) {
            this.viewBobbing = !this.viewBobbing;
        }

        if (option == GameOptions.Option.RENDER_CLOUDS) {
            this.cloudRenderMode = (this.cloudRenderMode + i) % 3;
        }

        if (option == GameOptions.Option.FORCE_UNICODE_FONT) {
            this.forceUnicodeFont = !this.forceUnicodeFont;
            this.minecraft.textRenderer.setUnicode(this.minecraft.getLanguageManager().isUnicode() || this.forceUnicodeFont);
        }

        if (option == GameOptions.Option.FBO_ENABLE) {
            this.fboEnable = !this.fboEnable;
        }

        if (option == GameOptions.Option.GRAPHICS) {
            this.fancyGraphics = !this.fancyGraphics;
            this.minecraft.worldRenderer.reload();
        }

        if (option == GameOptions.Option.AMBIENT_OCCLUSION) {
            this.ambientOcclusion = (this.ambientOcclusion + i) % 3;
            this.minecraft.worldRenderer.reload();
        }

        if (option == GameOptions.Option.CHAT_VISIBILITY) {
            this.chatVisibility = PlayerEntity.ChatVisibility.byIndex((this.chatVisibility.getIndex() + i) % 3);
        }

        if (option == GameOptions.Option.CHAT_COLOR) {
            this.chatColors = !this.chatColors;
        }

        if (option == GameOptions.Option.CHAT_LINKS) {
            this.chatLinks = !this.chatLinks;
        }

        if (option == GameOptions.Option.CHAT_LINKS_PROMPT) {
            this.chatLinksPrompt = !this.chatLinksPrompt;
        }

        if (option == GameOptions.Option.SNOOPER_ENABLED) {
            this.snooperEnabled = !this.snooperEnabled;
        }

        if (option == GameOptions.Option.TOUCHSCREEN) {
            this.touchscreen = !this.touchscreen;
        }

        if (option == GameOptions.Option.USE_FULLSCREEN) {
            this.fullscreen = !this.fullscreen;
            if (this.minecraft.window.isFullscreen() != this.fullscreen) {
                this.minecraft.window.toggleFullscreen();
            }
        }

        if (option == GameOptions.Option.ENABLE_VSYNC) {
            this.vsync = !this.vsync;
            this.minecraft.window.toggleVsync();
        }

        if (option == GameOptions.Option.USE_VBO) {
            this.useVbo = !this.useVbo;
            this.minecraft.worldRenderer.reload();
        }

        if (option == GameOptions.Option.REDUCED_DEBUG_INFO) {
            this.reducedDebugInfo = !this.reducedDebugInfo;
        }

        if (option == GameOptions.Option.ENTITY_SHADOWS) {
            this.renderClouds = !this.renderClouds;
        }

        if (option == GameOptions.Option.ATTACK_INDICATOR) {
            this.attackIndicator = (this.attackIndicator + i) % 3;
        }

        if (option == GameOptions.Option.SHOW_SUBTITLES) {
            this.showSubtitles = !this.showSubtitles;
        }

        if (option == GameOptions.Option.REALMS_NOTIFICATIONS) {
            this.realmsNotifications = !this.realmsNotifications;
        }

        if (option == GameOptions.Option.AUTO_JUMP) {
            this.autoJump = !this.autoJump;
        }

        if (option == GameOptions.Option.AUTO_SUGGESTIONS) {
            this.autoSuggestions = !this.autoSuggestions;
        }

        if (option == GameOptions.Option.NARRATOR) {
            if (NarratorChatListener.INSTANCE.isActive()) {
                this.narrator = (this.narrator + i) % NARRATOR_SETTINGS.length;
            } else {
                this.narrator = 0;
            }

            NarratorChatListener.INSTANCE.updateStatus(this.narrator);
        }

        this.save();
    }

    public double getFloat(GameOptions.Option option) {
        if (option == GameOptions.Option.BIOME_BLEND_RADIUS) {
            return this.biomeBlendRadius;
        } else if (option == GameOptions.Option.FOV) {
            return this.fov;
        } else if (option == GameOptions.Option.GAMMA) {
            return this.gamma;
        } else if (option == GameOptions.Option.SATURATION) {
            return this.saturation;
        } else if (option == GameOptions.Option.SENSITIVITY) {
            return this.mouseSensitivity;
        } else if (option == GameOptions.Option.CHAT_OPACITY) {
            return this.anaglyph;
        } else if (option == GameOptions.Option.CHAT_HEIGHT_FOCUSED) {
            return this.focusedChatHeight;
        } else if (option == GameOptions.Option.CHAT_HEIGHT_UNFOCUSED) {
            return this.unfocusedChatHeight;
        } else if (option == GameOptions.Option.CHAT_SCALE) {
            return this.chatScale;
        } else if (option == GameOptions.Option.CHAT_WIDTH) {
            return this.chatWidth;
        } else if (option == GameOptions.Option.FRAMERATE_LIMIT) {
            return this.fpsLimit;
        } else if (option == GameOptions.Option.MAPMAP_LEVELS) {
            return this.mipmapLevels;
        } else if (option == GameOptions.Option.RENDER_DISTANCE) {
            return this.viewDistance;
        } else if (option == GameOptions.Option.FULLSCREEN_RESOLUTION) {
            return this.minecraft.window.getPreferredFullscreenVideoModeIndex();
        } else {
            return option == GameOptions.Option.MOUSE_WHEEL_SENSITIVITY ? this.discreteMouseScroll : 0.0;
        }
    }

    public boolean getBoolean(GameOptions.Option option) {
        switch (option) {
            case INVERT_MOUSE:
                return this.invertMouseY;
            case VIEW_BOBBING:
                return this.viewBobbing;
            case FBO_ENABLE:
                return this.fboEnable;
            case CHAT_COLOR:
                return this.chatColors;
            case CHAT_LINKS:
                return this.chatLinks;
            case CHAT_LINKS_PROMPT:
                return this.chatLinksPrompt;
            case SNOOPER_ENABLED:
                if (this.snooperEnabled) {
                }

                return false;
            case USE_FULLSCREEN:
                return this.fullscreen;
            case ENABLE_VSYNC:
                return this.vsync;
            case USE_VBO:
                return this.useVbo;
            case TOUCHSCREEN:
                return this.touchscreen;
            case FORCE_UNICODE_FONT:
                return this.forceUnicodeFont;
            case REDUCED_DEBUG_INFO:
                return this.reducedDebugInfo;
            case ENTITY_SHADOWS:
                return this.renderClouds;
            case SHOW_SUBTITLES:
                return this.showSubtitles;
            case REALMS_NOTIFICATIONS:
                return this.realmsNotifications;
            case ENABLE_WEAK_ATTACKS:
                return this.enableWeakAttacks;
            case AUTO_JUMP:
                return this.autoJump;
            case AUTO_SUGGESTIONS:
                return this.autoSuggestions;
            default:
                return false;
        }
    }

    private static String translateIntegerValue(String[] strings, int i) {
        if (i < 0 || i >= strings.length) {
            i = 0;
        }

        return I18n.translate(strings[i]);
    }

    public String getAsString(GameOptions.Option option) {
        String string = I18n.translate(option.getName()) + ": ";
        if (option.isFloat()) {
            double d = this.getFloat(option);
            double e = option.normalize(d);
            if (option == GameOptions.Option.SENSITIVITY) {
                if (e == 0.0) {
                    return string + I18n.translate("options.sensitivity.min");
                } else {
                    return e == 1.0 ? string + I18n.translate("options.sensitivity.max") : string + (int)(e * 200.0) + "%";
                }
            } else if (option == GameOptions.Option.BIOME_BLEND_RADIUS) {
                if (e == 0.0) {
                    return string + I18n.translate("options.off");
                }

                int i = this.biomeBlendRadius * 2 + 1;
                return string + i + "x" + i;
            } else if (option == GameOptions.Option.FOV) {
                if (d == 70.0) {
                    return string + I18n.translate("options.fov.min");
                } else {
                    return d == 110.0 ? string + I18n.translate("options.fov.max") : string + (int)d;
                }
            } else {
                if (option == GameOptions.Option.FRAMERATE_LIMIT) {
                    return d == option.max ? string + I18n.translate("options.framerateLimit.max") : string + I18n.translate("options.framerate", (int)d);
                }

                if (option == GameOptions.Option.RENDER_CLOUDS) {
                    return d == option.min ? string + I18n.translate("options.cloudHeight.min") : string + ((int)d + 128);
                }

                if (option == GameOptions.Option.GAMMA) {
                    if (e == 0.0) {
                        return string + I18n.translate("options.gamma.min");
                    } else {
                        return e == 1.0 ? string + I18n.translate("options.gamma.max") : string + "+" + (int)(e * 100.0) + "%";
                    }
                } else if (option == GameOptions.Option.SATURATION) {
                    return string + (int)(e * 400.0) + "%";
                } else if (option == GameOptions.Option.CHAT_OPACITY) {
                    return string + (int)(e * 90.0 + 10.0) + "%";
                } else if (option == GameOptions.Option.CHAT_HEIGHT_UNFOCUSED) {
                    return string + ChatGui.getHeight(e) + "px";
                } else if (option == GameOptions.Option.CHAT_HEIGHT_FOCUSED) {
                    return string + ChatGui.getHeight(e) + "px";
                } else if (option == GameOptions.Option.CHAT_WIDTH) {
                    return string + ChatGui.getWidth(e) + "px";
                } else if (option == GameOptions.Option.RENDER_DISTANCE) {
                    return string + I18n.translate("options.chunks", (int)d);
                } else if (option == GameOptions.Option.MOUSE_WHEEL_SENSITIVITY) {
                    return e == 1.0 ? string + I18n.translate("options.mouseWheelSensitivity.default") : string + "+" + (int)e + "." + (int)(e * 10.0) % 10;
                } else if (option == GameOptions.Option.MAPMAP_LEVELS) {
                    return d == 0.0 ? string + I18n.translate("options.off") : string + (int)d;
                } else if (option == GameOptions.Option.FULLSCREEN_RESOLUTION) {
                    return d == 0.0 ? string + I18n.translate("options.fullscreen.current") : string + this.minecraft.window.saveVideoMode((int)d - 1);
                } else {
                    return e == 0.0 ? string + I18n.translate("options.off") : string + (int)(e * 100.0) + "%";
                }
            }
        } else {
            if (option.isBoolean()) {
                boolean bl = this.getBoolean(option);
                return bl ? string + I18n.translate("options.on") : string + I18n.translate("options.off");
            }

            if (option == GameOptions.Option.MAIN_HAND) {
                return string + this.mainArm;
            }

            if (option == GameOptions.Option.GUI_SCALE) {
                return string + (this.guiScale == 0 ? I18n.translate("options.guiScale.auto") : this.guiScale);
            }

            if (option == GameOptions.Option.CHAT_VISIBILITY) {
                return string + I18n.translate(this.chatVisibility.getId());
            }

            if (option == GameOptions.Option.PARTICLES) {
                return string + translateIntegerValue(GUI_SCALE_SETTINGS, this.particles);
            }

            if (option == GameOptions.Option.AMBIENT_OCCLUSION) {
                return string + translateIntegerValue(STREAM_MIC_TOGGLE_SETTINGS, this.ambientOcclusion);
            }

            if (option == GameOptions.Option.RENDER_CLOUDS) {
                return string + translateIntegerValue(GRAPHICS_SETTINGS, this.cloudRenderMode);
            }

            if (option == GameOptions.Option.GRAPHICS) {
                if (this.fancyGraphics) {
                    return string + I18n.translate("options.graphics.fancy");
                }

                String string2 = "options.graphics.fast";
                return string + I18n.translate("options.graphics.fast");
            } else if (option == GameOptions.Option.ATTACK_INDICATOR) {
                return string + translateIntegerValue(ATTACK_INDICATOR_SETTINGS, this.attackIndicator);
            } else if (option == GameOptions.Option.NARRATOR) {
                return NarratorChatListener.INSTANCE.isActive()
                    ? string + translateIntegerValue(NARRATOR_SETTINGS, this.narrator)
                    : string + I18n.translate("options.narrator.notavailable");
            } else {
                return string;
            }
        }
    }

    public void load() {
        try {
            if (!this.file.exists()) {
                return;
            }

            this.soundCategoryVolumes.clear();
            List<String> list = IOUtils.readLines(new FileInputStream(this.file));
            NbtCompound nbtCompound = new NbtCompound();

            for (String string : list) {
                try {
                    Iterator<String> iterator = COLON_SPLITTER.omitEmptyStrings().limit(2).split(string).iterator();
                    nbtCompound.putString(iterator.next(), iterator.next());
                } catch (Exception exception) {
                    LOGGER.warn("Skipping bad option: {}", string);
                }
            }

            nbtCompound = this.runDataFix(nbtCompound);

            for (String string2 : nbtCompound.getKeys()) {
                String string3 = nbtCompound.getString(string2);

                try {
                    if ("mouseSensitivity".equals(string2)) {
                        this.mouseSensitivity = this.parseFloat(string3);
                    }

                    if ("fov".equals(string2)) {
                        this.fov = this.parseFloat(string3) * 40.0F + 70.0F;
                    }

                    if ("gamma".equals(string2)) {
                        this.gamma = this.parseFloat(string3);
                    }

                    if ("saturation".equals(string2)) {
                        this.saturation = this.parseFloat(string3);
                    }

                    if ("invertYMouse".equals(string2)) {
                        this.invertMouseY = "true".equals(string3);
                    }

                    if ("renderDistance".equals(string2)) {
                        this.viewDistance = Integer.parseInt(string3);
                    }

                    if ("guiScale".equals(string2)) {
                        this.guiScale = Integer.parseInt(string3);
                    }

                    if ("particles".equals(string2)) {
                        this.particles = Integer.parseInt(string3);
                    }

                    if ("bobView".equals(string2)) {
                        this.viewBobbing = "true".equals(string3);
                    }

                    if ("maxFps".equals(string2)) {
                        this.fpsLimit = Integer.parseInt(string3);
                    }

                    if ("fboEnable".equals(string2)) {
                        this.fboEnable = "true".equals(string3);
                    }

                    if ("difficulty".equals(string2)) {
                        this.difficulty = Difficulty.byId(Integer.parseInt(string3));
                    }

                    if ("fancyGraphics".equals(string2)) {
                        this.fancyGraphics = "true".equals(string3);
                    }

                    if ("tutorialStep".equals(string2)) {
                        this.tutorialStep = TutorialSteps.byId(string3);
                    }

                    if ("ao".equals(string2)) {
                        if ("true".equals(string3)) {
                            this.ambientOcclusion = 2;
                        } else if ("false".equals(string3)) {
                            this.ambientOcclusion = 0;
                        } else {
                            this.ambientOcclusion = Integer.parseInt(string3);
                        }
                    }

                    if ("renderClouds".equals(string2)) {
                        if ("true".equals(string3)) {
                            this.cloudRenderMode = 2;
                        } else if ("false".equals(string3)) {
                            this.cloudRenderMode = 0;
                        } else if ("fast".equals(string3)) {
                            this.cloudRenderMode = 1;
                        }
                    }

                    if ("attackIndicator".equals(string2)) {
                        if ("0".equals(string3)) {
                            this.attackIndicator = 0;
                        } else if ("1".equals(string3)) {
                            this.attackIndicator = 1;
                        } else if ("2".equals(string3)) {
                            this.attackIndicator = 2;
                        }
                    }

                    if ("resourcePacks".equals(string2)) {
                        this.resourcePacks = JsonUtils.fromJson(GSON, string3, STRING_LIST_TYPE);
                        if (this.resourcePacks == null) {
                            this.resourcePacks = Lists.newArrayList();
                        }
                    }

                    if ("incompatibleResourcePacks".equals(string2)) {
                        this.incompatibleResourcePacks = JsonUtils.fromJson(GSON, string3, STRING_LIST_TYPE);
                        if (this.incompatibleResourcePacks == null) {
                            this.incompatibleResourcePacks = Lists.newArrayList();
                        }
                    }

                    if ("lastServer".equals(string2)) {
                        this.lastServer = string3;
                    }

                    if ("lang".equals(string2)) {
                        this.language = string3;
                    }

                    if ("chatVisibility".equals(string2)) {
                        this.chatVisibility = PlayerEntity.ChatVisibility.byIndex(Integer.parseInt(string3));
                    }

                    if ("chatColors".equals(string2)) {
                        this.chatColors = "true".equals(string3);
                    }

                    if ("chatLinks".equals(string2)) {
                        this.chatLinks = "true".equals(string3);
                    }

                    if ("chatLinksPrompt".equals(string2)) {
                        this.chatLinksPrompt = "true".equals(string3);
                    }

                    if ("chatOpacity".equals(string2)) {
                        this.anaglyph = this.parseFloat(string3);
                    }

                    if ("snooperEnabled".equals(string2)) {
                        this.snooperEnabled = "true".equals(string3);
                    }

                    if ("fullscreen".equals(string2)) {
                        this.fullscreen = "true".equals(string3);
                    }

                    if ("fullscreenResolution".equals(string2)) {
                        this.fullscreenResolution = string3;
                    }

                    if ("enableVsync".equals(string2)) {
                        this.vsync = "true".equals(string3);
                    }

                    if ("useVbo".equals(string2)) {
                        this.useVbo = "true".equals(string3);
                    }

                    if ("hideServerAddress".equals(string2)) {
                        this.hideServerAddress = "true".equals(string3);
                    }

                    if ("advancedItemTooltips".equals(string2)) {
                        this.advancedItemTooltips = "true".equals(string3);
                    }

                    if ("pauseOnLostFocus".equals(string2)) {
                        this.pauseOnUnfocus = "true".equals(string3);
                    }

                    if ("touchscreen".equals(string2)) {
                        this.touchscreen = "true".equals(string3);
                    }

                    if ("overrideHeight".equals(string2)) {
                        this.overrideHeight = Integer.parseInt(string3);
                    }

                    if ("overrideWidth".equals(string2)) {
                        this.overrideWidth = Integer.parseInt(string3);
                    }

                    if ("heldItemTooltips".equals(string2)) {
                        this.itemInHandTooltips = "true".equals(string3);
                    }

                    if ("chatHeightFocused".equals(string2)) {
                        this.focusedChatHeight = this.parseFloat(string3);
                    }

                    if ("chatHeightUnfocused".equals(string2)) {
                        this.unfocusedChatHeight = this.parseFloat(string3);
                    }

                    if ("chatScale".equals(string2)) {
                        this.chatScale = this.parseFloat(string3);
                    }

                    if ("chatWidth".equals(string2)) {
                        this.chatWidth = this.parseFloat(string3);
                    }

                    if ("mipmapLevels".equals(string2)) {
                        this.mipmapLevels = Integer.parseInt(string3);
                    }

                    if ("forceUnicodeFont".equals(string2)) {
                        this.forceUnicodeFont = "true".equals(string3);
                    }

                    if ("reducedDebugInfo".equals(string2)) {
                        this.reducedDebugInfo = "true".equals(string3);
                    }

                    if ("useNativeTransport".equals(string2)) {
                        this.useNativeTransport = "true".equals(string3);
                    }

                    if ("entityShadows".equals(string2)) {
                        this.renderClouds = "true".equals(string3);
                    }

                    if ("mainHand".equals(string2)) {
                        this.mainArm = "left".equals(string3) ? Arm.LEFT : Arm.RIGHT;
                    }

                    if ("showSubtitles".equals(string2)) {
                        this.showSubtitles = "true".equals(string3);
                    }

                    if ("realmsNotifications".equals(string2)) {
                        this.realmsNotifications = "true".equals(string3);
                    }

                    if ("enableWeakAttacks".equals(string2)) {
                        this.enableWeakAttacks = "true".equals(string3);
                    }

                    if ("autoJump".equals(string2)) {
                        this.autoJump = "true".equals(string3);
                    }

                    if ("narrator".equals(string2)) {
                        this.narrator = Integer.parseInt(string3);
                    }

                    if ("autoSuggestions".equals(string2)) {
                        this.autoSuggestions = "true".equals(string3);
                    }

                    if ("biomeBlendRadius".equals(string2)) {
                        this.biomeBlendRadius = Integer.parseInt(string3);
                    }

                    if ("mouseWheelSensitivity".equals(string2)) {
                        this.discreteMouseScroll = this.parseFloat(string3);
                    }

                    if ("glDebugVerbosity".equals(string2)) {
                        this.glDebugVerbosity = Integer.parseInt(string3);
                    }

                    for (KeyBinding keyBinding : this.keyBindings) {
                        if (string2.equals("key_" + keyBinding.getName())) {
                            keyBinding.setKey(InputConstants.getKey(string3));
                        }
                    }

                    for (SoundCategory soundCategory : SoundCategory.values()) {
                        if (string2.equals("soundCategory_" + soundCategory.getName())) {
                            this.soundCategoryVolumes.put(soundCategory, this.parseFloat(string3));
                        }
                    }

                    for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
                        if (string2.equals("modelPart_" + playerModelPart.getKey())) {
                            this.setPlayerModelPart(playerModelPart, "true".equals(string3));
                        }
                    }
                } catch (Exception exception2) {
                    LOGGER.warn("Skipping bad option: {}:{}", string2, string3);
                }
            }

            KeyBinding.resetMapping();
        } catch (Exception exception3) {
            LOGGER.error("Failed to load options", exception3);
        }
    }

    private NbtCompound runDataFix(NbtCompound nbtCompound) {
        int i = 0;

        try {
            i = Integer.parseInt(nbtCompound.getString("version"));
        } catch (RuntimeException var4) {
        }

        return NbtUtils.fix(this.minecraft.getDataFixerUpper(), DataFixTypes.OPTIONS, nbtCompound, i);
    }

    private float parseFloat(String string) {
        if ("true".equals(string)) {
            return 1.0F;
        } else {
            return "false".equals(string) ? 0.0F : Float.parseFloat(string);
        }
    }

    public void save() {
        PrintWriter printWriter = null;

        try {
            printWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.file), StandardCharsets.UTF_8));
            printWriter.println("version:1511");
            printWriter.println("invertYMouse:" + this.invertMouseY);
            printWriter.println("mouseSensitivity:" + this.mouseSensitivity);
            printWriter.println("fov:" + (this.fov - 70.0) / 40.0);
            printWriter.println("gamma:" + this.gamma);
            printWriter.println("saturation:" + this.saturation);
            printWriter.println("renderDistance:" + this.viewDistance);
            printWriter.println("guiScale:" + this.guiScale);
            printWriter.println("particles:" + this.particles);
            printWriter.println("bobView:" + this.viewBobbing);
            printWriter.println("maxFps:" + this.fpsLimit);
            printWriter.println("fboEnable:" + this.fboEnable);
            printWriter.println("difficulty:" + this.difficulty.getId());
            printWriter.println("fancyGraphics:" + this.fancyGraphics);
            printWriter.println("ao:" + this.ambientOcclusion);
            printWriter.println("biomeBlendRadius:" + this.biomeBlendRadius);
            switch (this.cloudRenderMode) {
                case 0:
                    printWriter.println("renderClouds:false");
                    break;
                case 1:
                    printWriter.println("renderClouds:fast");
                    break;
                case 2:
                    printWriter.println("renderClouds:true");
            }

            printWriter.println("resourcePacks:" + GSON.toJson(this.resourcePacks));
            printWriter.println("incompatibleResourcePacks:" + GSON.toJson(this.incompatibleResourcePacks));
            printWriter.println("lastServer:" + this.lastServer);
            printWriter.println("lang:" + this.language);
            printWriter.println("chatVisibility:" + this.chatVisibility.getIndex());
            printWriter.println("chatColors:" + this.chatColors);
            printWriter.println("chatLinks:" + this.chatLinks);
            printWriter.println("chatLinksPrompt:" + this.chatLinksPrompt);
            printWriter.println("chatOpacity:" + this.anaglyph);
            printWriter.println("snooperEnabled:" + this.snooperEnabled);
            printWriter.println("fullscreen:" + this.fullscreen);
            if (this.minecraft.window.getPreferredFullscreenVideoMode().isPresent()) {
                printWriter.println("fullscreenResolution:" + this.minecraft.window.getPreferredFullscreenVideoMode().get().write());
            }

            printWriter.println("enableVsync:" + this.vsync);
            printWriter.println("useVbo:" + this.useVbo);
            printWriter.println("hideServerAddress:" + this.hideServerAddress);
            printWriter.println("advancedItemTooltips:" + this.advancedItemTooltips);
            printWriter.println("pauseOnLostFocus:" + this.pauseOnUnfocus);
            printWriter.println("touchscreen:" + this.touchscreen);
            printWriter.println("overrideWidth:" + this.overrideWidth);
            printWriter.println("overrideHeight:" + this.overrideHeight);
            printWriter.println("heldItemTooltips:" + this.itemInHandTooltips);
            printWriter.println("chatHeightFocused:" + this.focusedChatHeight);
            printWriter.println("chatHeightUnfocused:" + this.unfocusedChatHeight);
            printWriter.println("chatScale:" + this.chatScale);
            printWriter.println("chatWidth:" + this.chatWidth);
            printWriter.println("mipmapLevels:" + this.mipmapLevels);
            printWriter.println("forceUnicodeFont:" + this.forceUnicodeFont);
            printWriter.println("reducedDebugInfo:" + this.reducedDebugInfo);
            printWriter.println("useNativeTransport:" + this.useNativeTransport);
            printWriter.println("entityShadows:" + this.renderClouds);
            printWriter.println("mainHand:" + (this.mainArm == Arm.LEFT ? "left" : "right"));
            printWriter.println("attackIndicator:" + this.attackIndicator);
            printWriter.println("showSubtitles:" + this.showSubtitles);
            printWriter.println("realmsNotifications:" + this.realmsNotifications);
            printWriter.println("enableWeakAttacks:" + this.enableWeakAttacks);
            printWriter.println("autoJump:" + this.autoJump);
            printWriter.println("narrator:" + this.narrator);
            printWriter.println("tutorialStep:" + this.tutorialStep.getId());
            printWriter.println("autoSuggestions:" + this.autoSuggestions);
            printWriter.println("mouseWheelSensitivity:" + this.discreteMouseScroll);
            printWriter.println("glDebugVerbosity:" + this.glDebugVerbosity);

            for (KeyBinding keyBinding : this.keyBindings) {
                printWriter.println("key_" + keyBinding.getName() + ":" + keyBinding.saveString());
            }

            for (SoundCategory soundCategory : SoundCategory.values()) {
                printWriter.println("soundCategory_" + soundCategory.getName() + ":" + this.getSoundCategoryVolume(soundCategory));
            }

            for (PlayerModelPart playerModelPart : PlayerModelPart.values()) {
                printWriter.println("modelPart_" + playerModelPart.getKey() + ":" + this.playerModelParts.contains(playerModelPart));
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to save options", exception);
        } finally {
            IOUtils.closeQuietly(printWriter);
        }

        this.syncClientSettings();
    }

    public float getSoundCategoryVolume(SoundCategory soundCategory) {
        return this.soundCategoryVolumes.containsKey(soundCategory) ? this.soundCategoryVolumes.get(soundCategory) : 1.0F;
    }

    public void setSoundCategoryVolume(SoundCategory soundCategory, float f) {
        this.minecraft.getSoundManager().setVolume(soundCategory, f);
        this.soundCategoryVolumes.put(soundCategory, f);
    }

    public void syncClientSettings() {
        if (this.minecraft.player != null) {
            int i = 0;

            for (PlayerModelPart playerModelPart : this.playerModelParts) {
                i |= playerModelPart.getFlag();
            }

            this.minecraft
                .player
                .networkHandler
                .sendPacket(new ClientSettingsC2SPacket(this.language, this.viewDistance, this.chatVisibility, this.chatColors, i, this.mainArm));
        }
    }

    public Set<PlayerModelPart> getPlayerModelParts() {
        return ImmutableSet.copyOf(this.playerModelParts);
    }

    public void setPlayerModelPart(PlayerModelPart playerModelPart, boolean bl) {
        if (bl) {
            this.playerModelParts.add(playerModelPart);
        } else {
            this.playerModelParts.remove(playerModelPart);
        }

        this.syncClientSettings();
    }

    public void togglePlayerModelPart(PlayerModelPart playerModelPart) {
        if (this.getPlayerModelParts().contains(playerModelPart)) {
            this.playerModelParts.remove(playerModelPart);
        } else {
            this.playerModelParts.add(playerModelPart);
        }

        this.syncClientSettings();
    }

    public int getCloudRenderMode() {
        return this.viewDistance >= 4 ? this.cloudRenderMode : 0;
    }

    public boolean shouldUseNativeTransport() {
        return this.useNativeTransport;
    }

    public void loadResourcePacks(PackRepository<UnopenedResourcePack> packRepository) {
        packRepository.reload();
        Set<UnopenedResourcePack> set = Sets.newLinkedHashSet();
        Iterator<String> iterator = this.resourcePacks.iterator();

        while (iterator.hasNext()) {
            String string = iterator.next();
            UnopenedResourcePack unopenedResourcePack = packRepository.getPack(string);
            if (unopenedResourcePack == null && !string.startsWith("file/")) {
                unopenedResourcePack = packRepository.getPack("file/" + string);
            }

            if (unopenedResourcePack == null) {
                LOGGER.warn("Removed resource pack {} from options because it doesn't seem to exist anymore", string);
                iterator.remove();
            } else if (!unopenedResourcePack.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(string)) {
                LOGGER.warn("Removed resource pack {} from options because it is no longer compatible", string);
                iterator.remove();
            } else if (unopenedResourcePack.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains(string)) {
                LOGGER.info("Removed resource pack {} from incompatibility list because it's now compatible", string);
                this.incompatibleResourcePacks.remove(string);
            } else {
                set.add(unopenedResourcePack);
            }
        }

        packRepository.select(set);
    }

    @Environment(EnvType.CLIENT)
    public enum Option {
        INVERT_MOUSE("options.invertMouse", false, true),
        SENSITIVITY("options.sensitivity", true, false),
        FOV("options.fov", true, false, 30.0, 110.0, 1.0F),
        GAMMA("options.gamma", true, false),
        SATURATION("options.saturation", true, false),
        RENDER_DISTANCE("options.renderDistance", true, false, 2.0, 16.0, 1.0F),
        VIEW_BOBBING("options.viewBobbing", false, true),
        FRAMERATE_LIMIT("options.framerateLimit", true, false, 10.0, 260.0, 10.0F),
        FBO_ENABLE("options.fboEnable", false, true),
        RENDER_CLOUDS("options.renderClouds", false, false),
        GRAPHICS("options.graphics", false, false),
        AMBIENT_OCCLUSION("options.ao", false, false),
        GUI_SCALE("options.guiScale", false, false),
        PARTICLES("options.particles", false, false),
        CHAT_VISIBILITY("options.chat.visibility", false, false),
        CHAT_COLOR("options.chat.color", false, true),
        CHAT_LINKS("options.chat.links", false, true),
        CHAT_OPACITY("options.chat.opacity", true, false),
        CHAT_LINKS_PROMPT("options.chat.links.prompt", false, true),
        SNOOPER_ENABLED("options.snooper", false, true),
        FULLSCREEN_RESOLUTION("options.fullscreen.resolution", true, false, 0.0, 0.0, 1.0F),
        USE_FULLSCREEN("options.fullscreen", false, true),
        ENABLE_VSYNC("options.vsync", false, true),
        USE_VBO("options.vbo", false, true),
        TOUCHSCREEN("options.touchscreen", false, true),
        CHAT_SCALE("options.chat.scale", true, false),
        CHAT_WIDTH("options.chat.width", true, false),
        CHAT_HEIGHT_FOCUSED("options.chat.height.focused", true, false),
        CHAT_HEIGHT_UNFOCUSED("options.chat.height.unfocused", true, false),
        MAPMAP_LEVELS("options.mipmapLevels", true, false, 0.0, 4.0, 1.0F),
        FORCE_UNICODE_FONT("options.forceUnicodeFont", false, true),
        REDUCED_DEBUG_INFO("options.reducedDebugInfo", false, true),
        ENTITY_SHADOWS("options.entityShadows", false, true),
        MAIN_HAND("options.mainHand", false, false),
        ATTACK_INDICATOR("options.attackIndicator", false, false),
        ENABLE_WEAK_ATTACKS("options.enableWeakAttacks", false, true),
        SHOW_SUBTITLES("options.showSubtitles", false, true),
        REALMS_NOTIFICATIONS("options.realmsNotifications", false, true),
        AUTO_JUMP("options.autoJump", false, true),
        NARRATOR("options.narrator", false, false),
        AUTO_SUGGESTIONS("options.autoSuggestCommands", false, true),
        BIOME_BLEND_RADIUS("options.biomeBlendRadius", true, false, 0.0, 7.0, 1.0F),
        MOUSE_WHEEL_SENSITIVITY("options.mouseWheelSensitivity", true, false, 1.0, 10.0, 0.5F);

        private final boolean isFloat;
        private final boolean isBoolean;
        private final String name;
        private final float step;
        private double min;
        private double max;

        public static GameOptions.Option byId(int i) {
            for (GameOptions.Option option : values()) {
                if (option.getId() == i) {
                    return option;
                }
            }

            return null;
        }

        Option(String string, boolean bl, boolean bl2) {
            this(string, bl, bl2, 0.0, 1.0, 0.0F);
        }

        Option(String string, boolean bl, boolean bl2, double d, double e, float f) {
            this.name = string;
            this.isFloat = bl;
            this.isBoolean = bl2;
            this.min = d;
            this.max = e;
            this.step = f;
        }

        public boolean isFloat() {
            return this.isFloat;
        }

        public boolean isBoolean() {
            return this.isBoolean;
        }

        public int getId() {
            return this.ordinal();
        }

        public String getName() {
            return this.name;
        }

        public double getMin() {
            return this.min;
        }

        public double getMax() {
            return this.max;
        }

        public void setMax(float f) {
            this.max = f;
        }

        public double normalize(double d) {
            return MathHelper.clamp((this.clampAndRoundToStepMultiple(d) - this.min) / (this.max - this.min), 0.0, 1.0);
        }

        public double denormalize(double d) {
            return this.clampAndRoundToStepMultiple(this.min + (this.max - this.min) * MathHelper.clamp(d, 0.0, 1.0));
        }

        public double clampAndRoundToStepMultiple(double d) {
            d = this.roundToStepMultiple(d);
            return MathHelper.clamp(d, this.min, this.max);
        }

        private double roundToStepMultiple(double d) {
            if (this.step > 0.0F) {
                d = this.step * (float)Math.round(d / this.step);
            }

            return d;
        }
    }
}

