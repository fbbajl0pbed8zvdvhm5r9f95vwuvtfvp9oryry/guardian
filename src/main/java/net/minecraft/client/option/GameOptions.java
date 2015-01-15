package net.minecraft.client.option;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4733;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.twitch.TwitchAuth;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.world.Difficulty;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class GameOptions {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final ParameterizedType STRING_LIST_TYPE = new class_4733();
    private static final String[] GUI_SCALE = new String[]{
        "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
    };
    private static final String[] PARTICLES = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] AMBIENT_OCCLUSION = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    private static final String[] CHAT_VISIBILITY = new String[]{
        "options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"
    };
    private static final String[] STREAM_CHAT_ENABLED = new String[]{
        "options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"
    };
    private static final String[] STREAM_CHAT_USERFILTER = new String[]{
        "options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"
    };
    private static final String[] STREAM_MIC_TOGGLE = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
    private static final String[] GRAPHICS_LEVEL = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
    public float sensitivity = 0.5F;
    public boolean invertYMouse;
    public int viewDistance = -1;
    public boolean bobView = true;
    public boolean anaglyph3d;
    public boolean fbo = true;
    public int maxFramerate = 120;
    public int cloudMode = 2;
    public boolean fancyGraphics = true;
    public int ao = 2;
    public List resourcePacks = Lists.newArrayList();
    public ChatVisibility field_7671 = ChatVisibility.FULL;
    public boolean chatColor = true;
    public boolean chatLink = true;
    public boolean chatLinkPrompt = true;
    public float chatOpacity = 1.0F;
    public boolean snopperEnabled = true;
    public boolean fullscreen;
    public boolean vsync = true;
    public boolean vbo = false;
    public boolean alternativeBlocks = true;
    public boolean reducedDebugInfo = false;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus = true;
    private final Set playerModelParts = Sets.newHashSet(PlayerModelPart.values());
    public boolean touchscreen;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips = true;
    public float chatScale = 1.0F;
    public float chatWidth = 1.0F;
    public float chatHeightUnfocused = 0.44366196F;
    public float chatHeightFocused = 1.0F;
    public boolean showInventoryAchievementHint = true;
    public int mipmapLevels = 4;
    private Map soundVolumeLevels = Maps.newEnumMap(SoundCategory.class);
    public float streamBytesPerPixel = 0.5F;
    public float streamMicVolume = 1.0F;
    public float streamSystemVolume = 1.0F;
    public float streamKbps = 0.5412844F;
    public float streamFps = 0.31690142F;
    public int streamCompression = 1;
    public boolean streamSendMetadata = true;
    public String currentTexturePackName = "";
    public int streamChatEnabled = 0;
    public int streamChatUserFilter = 0;
    public int streamMicToggleBehavior = 0;
    public boolean useNativeTransport = true;
    public boolean entityShadows = true;
    public int field_22365 = 16;
    public KeyBinding forwardKey = new KeyBinding("key.forward", 17, "key.categories.movement");
    public KeyBinding leftKey = new KeyBinding("key.left", 30, "key.categories.movement");
    public KeyBinding backKey = new KeyBinding("key.back", 31, "key.categories.movement");
    public KeyBinding rightKey = new KeyBinding("key.right", 32, "key.categories.movement");
    public KeyBinding jumpKey = new KeyBinding("key.jump", 57, "key.categories.movement");
    public KeyBinding sneakKey = new KeyBinding("key.sneak", 42, "key.categories.movement");
    public KeyBinding sprintKey = new KeyBinding("key.sprint", 29, "key.categories.movement");
    public KeyBinding inventoryKey = new KeyBinding("key.inventory", 18, "key.categories.inventory");
    public KeyBinding useKey = new KeyBinding("key.use", -99, "key.categories.gameplay");
    public KeyBinding dropKey = new KeyBinding("key.drop", 16, "key.categories.gameplay");
    public KeyBinding attackKey = new KeyBinding("key.attack", -100, "key.categories.gameplay");
    public KeyBinding pickItemKey = new KeyBinding("key.pickItem", -98, "key.categories.gameplay");
    public KeyBinding chatKey = new KeyBinding("key.chat", 20, "key.categories.multiplayer");
    public KeyBinding playerListKey = new KeyBinding("key.playerlist", 15, "key.categories.multiplayer");
    public KeyBinding commandKey = new KeyBinding("key.command", 53, "key.categories.multiplayer");
    public KeyBinding screenshotKey = new KeyBinding("key.screenshot", 60, "key.categories.misc");
    public KeyBinding togglePerspectiveKey = new KeyBinding("key.togglePerspective", 63, "key.categories.misc");
    public KeyBinding smoothCameraKey = new KeyBinding("key.smoothCamera", 0, "key.categories.misc");
    public KeyBinding fullscreenKey = new KeyBinding("key.fullscreen", 87, "key.categories.misc");
    public KeyBinding spectatorOutlines = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
    public KeyBinding streamStartStopKey = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
    public KeyBinding streamPauseUnpauseKey = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
    public KeyBinding streamCommercialKey = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
    public KeyBinding streamToggleMicKey = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
    public KeyBinding[] hotbarKeys = new KeyBinding[]{
        new KeyBinding("key.hotbar.1", 2, "key.categories.inventory"),
        new KeyBinding("key.hotbar.2", 3, "key.categories.inventory"),
        new KeyBinding("key.hotbar.3", 4, "key.categories.inventory"),
        new KeyBinding("key.hotbar.4", 5, "key.categories.inventory"),
        new KeyBinding("key.hotbar.5", 6, "key.categories.inventory"),
        new KeyBinding("key.hotbar.6", 7, "key.categories.inventory"),
        new KeyBinding("key.hotbar.7", 8, "key.categories.inventory"),
        new KeyBinding("key.hotbar.8", 9, "key.categories.inventory"),
        new KeyBinding("key.hotbar.9", 10, "key.categories.inventory")
    };
    public KeyBinding[] allKeys = ArrayUtils.addAll(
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
            this.streamStartStopKey,
            this.streamPauseUnpauseKey,
            this.streamCommercialKey,
            this.streamToggleMicKey,
            this.fullscreenKey,
            this.spectatorOutlines
        },
        this.hotbarKeys
    );
    protected MinecraftClient client;
    private File optionsFile;
    public Difficulty difficulty = Difficulty.NORMAL;
    public boolean hudHidden;
    public int perspective;
    public boolean debugEnabled;
    public boolean debugProfilerEnabled;
    public boolean debugFpsEnabled;
    public String lastServer = "";
    public boolean smoothCameraEnabled;
    public boolean field_955;
    public float fov = 70.0F;
    public float gamma;
    public float saturation;
    public int guiScale;
    public int particle;
    public String language = "en_US";
    public boolean forcesUnicodeFont = false;

    public GameOptions(MinecraftClient var1, File var2) {
        this.client = var1;
        this.optionsFile = new File(var2, "options.txt");
        if (var1.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            GameOption.RENDER_DISTANCE.method_6658(32.0F);
        } else {
            GameOption.RENDER_DISTANCE.method_6658(16.0F);
        }

        this.viewDistance = var1.is64Bit() ? 12 : 8;
        this.load();
    }

    public GameOptions() {
    }

    public static String getFormattedNameForKeyCode(int var0) {
        if (var0 < 0) {
            return I18n.translate("key.mouseButton", var0 + 101);
        } else {
            return var0 < 256 ? Keyboard.getKeyName(var0) : String.format("%c", (char)(var0 - 256)).toUpperCase();
        }
    }

    public static boolean isPressed(KeyBinding var0) {
        if (var0.getCode() == 0) {
            return false;
        } else {
            return var0.getCode() < 0 ? Mouse.isButtonDown(var0.getCode() + 100) : Keyboard.isKeyDown(var0.getCode());
        }
    }

    public void setKeyBindingCode(KeyBinding var1, int var2) {
        var1.setCode(var2);
        this.save();
    }

    public void setOption(GameOption var1, float var2) {
        if (var1 == GameOption.SENSITIVITY) {
            this.sensitivity = var2;
        }

        if (var1 == GameOption.FOV) {
            this.fov = var2;
        }

        if (var1 == GameOption.GAMMA) {
            this.gamma = var2;
        }

        if (var1 == GameOption.FRAMERATE_LIMIT) {
            this.maxFramerate = (int)var2;
        }

        if (var1 == GameOption.CHAT_OPACITY) {
            this.chatOpacity = var2;
            this.client.inGameHud.getChatHud().reset();
        }

        if (var1 == GameOption.CHAT_HEIGHT_FOCUSED) {
            this.chatHeightFocused = var2;
            this.client.inGameHud.getChatHud().reset();
        }

        if (var1 == GameOption.CHAT_HEIGHT_UNFOCUSED) {
            this.chatHeightUnfocused = var2;
            this.client.inGameHud.getChatHud().reset();
        }

        if (var1 == GameOption.CHAT_WIDTH) {
            this.chatWidth = var2;
            this.client.inGameHud.getChatHud().reset();
        }

        if (var1 == GameOption.CHAT_SCALE) {
            this.chatScale = var2;
            this.client.inGameHud.getChatHud().reset();
        }

        if (var1 == GameOption.MIPMAP_LEVELS) {
            int var3 = this.mipmapLevels;
            this.mipmapLevels = (int)var2;
            if (var3 != var2) {
                this.client.getSpriteAtlasTexture().setMaxTextureSize(this.mipmapLevels);
                this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                this.client.getSpriteAtlasTexture().setFilter(false, this.mipmapLevels > 0);
                this.client.reloadResourcesConcurrently();
            }
        }

        if (var1 == GameOption.BLOCK_ALTERNATIVES) {
            this.alternativeBlocks = !this.alternativeBlocks;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.RENDER_DISTANCE) {
            this.viewDistance = (int)var2;
            this.client.worldRenderer.scheduleTerrainUpdate();
        }

        if (var1 == GameOption.STREAM_BYTES_PER_PIXEL) {
            this.streamBytesPerPixel = var2;
        }

        if (var1 == GameOption.STREAM_VOLUME_MIC) {
            this.streamMicVolume = var2;
            this.client.getTwitchStreamProvider().setStreamVolume();
        }

        if (var1 == GameOption.STREAM_VOLUME_SYSTEM) {
            this.streamSystemVolume = var2;
            this.client.getTwitchStreamProvider().setStreamVolume();
        }

        if (var1 == GameOption.STREAM_KBPS) {
            this.streamKbps = var2;
        }

        if (var1 == GameOption.STREAM_FPS) {
            this.streamFps = var2;
        }
    }

    public void setOption(GameOption var1, int var2) {
        if (var1 == GameOption.INVERT_MOUSE) {
            this.invertYMouse = !this.invertYMouse;
        }

        if (var1 == GameOption.GUI_SCALE) {
            this.guiScale = this.guiScale + var2 & 3;
        }

        if (var1 == GameOption.PARTICLES) {
            this.particle = (this.particle + var2) % 3;
        }

        if (var1 == GameOption.VIEW_BOBBING) {
            this.bobView = !this.bobView;
        }

        if (var1 == GameOption.RENDER_CLOUDS) {
            this.cloudMode = (this.cloudMode + var2) % 3;
        }

        if (var1 == GameOption.FORCE_UNICODE_FONT) {
            this.forcesUnicodeFont = !this.forcesUnicodeFont;
            this.client.textRenderer.setUnicode(this.client.getLanguageManager().forcesUnicodeFont() || this.forcesUnicodeFont);
        }

        if (var1 == GameOption.FBO_ENABLE) {
            this.fbo = !this.fbo;
        }

        if (var1 == GameOption.ANAGLYPH) {
            this.anaglyph3d = !this.anaglyph3d;
            this.client.reloadResources();
        }

        if (var1 == GameOption.GRAPHICS) {
            this.fancyGraphics = !this.fancyGraphics;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.AMBIENT_OCCLUSION) {
            this.ao = (this.ao + var2) % 3;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.CHAT_VISIBILITY) {
            this.field_7671 = ChatVisibility.get((this.field_7671.getId() + var2) % 3);
        }

        if (var1 == GameOption.STREAM_COMPRESSION) {
            this.streamCompression = (this.streamCompression + var2) % 3;
        }

        if (var1 == GameOption.STREAM_SEND_METADATA) {
            this.streamSendMetadata = !this.streamSendMetadata;
        }

        if (var1 == GameOption.STREAM_CHAT_ENABLED) {
            this.streamChatEnabled = (this.streamChatEnabled + var2) % 3;
        }

        if (var1 == GameOption.STREAM_CHAT_USER_FILTER) {
            this.streamChatUserFilter = (this.streamChatUserFilter + var2) % 3;
        }

        if (var1 == GameOption.STREAM_MIC_TOGGLE_BEHAVIOR) {
            this.streamMicToggleBehavior = (this.streamMicToggleBehavior + var2) % 2;
        }

        if (var1 == GameOption.CHAT_COLOR) {
            this.chatColor = !this.chatColor;
        }

        if (var1 == GameOption.CHAT_LINKS) {
            this.chatLink = !this.chatLink;
        }

        if (var1 == GameOption.CHAT_LINKS_PROMPT) {
            this.chatLinkPrompt = !this.chatLinkPrompt;
        }

        if (var1 == GameOption.SNOOPER_ENABLED) {
            this.snopperEnabled = !this.snopperEnabled;
        }

        if (var1 == GameOption.TOUCHSCREEN) {
            this.touchscreen = !this.touchscreen;
        }

        if (var1 == GameOption.USE_FULLSCREEN) {
            this.fullscreen = !this.fullscreen;
            if (this.client.isFullscreen() != this.fullscreen) {
                this.client.toggleFullscreen();
            }
        }

        if (var1 == GameOption.ENABLE_VSYNC) {
            this.vsync = !this.vsync;
            Display.setVSyncEnabled(this.vsync);
        }

        if (var1 == GameOption.USE_VBO) {
            this.vbo = !this.vbo;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.BLOCK_ALTERNATIVES) {
            this.alternativeBlocks = !this.alternativeBlocks;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.REDUCED_DEBUG_INFO) {
            this.reducedDebugInfo = !this.reducedDebugInfo;
        }

        if (var1 == GameOption.ENTITY_SHADOWS) {
            this.entityShadows = !this.entityShadows;
        }

        this.save();
    }

    public float getFLoatOption(GameOption var1) {
        if (var1 == GameOption.FOV) {
            return this.fov;
        } else if (var1 == GameOption.GAMMA) {
            return this.gamma;
        } else if (var1 == GameOption.SATURATION) {
            return this.saturation;
        } else if (var1 == GameOption.SENSITIVITY) {
            return this.sensitivity;
        } else if (var1 == GameOption.CHAT_OPACITY) {
            return this.chatOpacity;
        } else if (var1 == GameOption.CHAT_HEIGHT_FOCUSED) {
            return this.chatHeightFocused;
        } else if (var1 == GameOption.CHAT_HEIGHT_UNFOCUSED) {
            return this.chatHeightUnfocused;
        } else if (var1 == GameOption.CHAT_SCALE) {
            return this.chatScale;
        } else if (var1 == GameOption.CHAT_WIDTH) {
            return this.chatWidth;
        } else if (var1 == GameOption.FRAMERATE_LIMIT) {
            return this.maxFramerate;
        } else if (var1 == GameOption.MIPMAP_LEVELS) {
            return this.mipmapLevels;
        } else if (var1 == GameOption.RENDER_DISTANCE) {
            return this.viewDistance;
        } else if (var1 == GameOption.STREAM_BYTES_PER_PIXEL) {
            return this.streamBytesPerPixel;
        } else if (var1 == GameOption.STREAM_VOLUME_MIC) {
            return this.streamMicVolume;
        } else if (var1 == GameOption.STREAM_VOLUME_SYSTEM) {
            return this.streamSystemVolume;
        } else if (var1 == GameOption.STREAM_KBPS) {
            return this.streamKbps;
        } else {
            return var1 == GameOption.STREAM_FPS ? this.streamFps : 0.0F;
        }
    }

    public boolean gteIntOption(GameOption var1) {
        switch (var1) {
            case INVERT_MOUSE:
                return this.invertYMouse;
            case VIEW_BOBBING:
                return this.bobView;
            case ANAGLYPH:
                return this.anaglyph3d;
            case FBO_ENABLE:
                return this.fbo;
            case CHAT_COLOR:
                return this.chatColor;
            case CHAT_LINKS:
                return this.chatLink;
            case CHAT_LINKS_PROMPT:
                return this.chatLinkPrompt;
            case SNOOPER_ENABLED:
                return this.snopperEnabled;
            case USE_FULLSCREEN:
                return this.fullscreen;
            case ENABLE_VSYNC:
                return this.vsync;
            case USE_VBO:
                return this.vbo;
            case TOUCHSCREEN:
                return this.touchscreen;
            case STREAM_SEND_METADATA:
                return this.streamSendMetadata;
            case FORCE_UNICODE_FONT:
                return this.forcesUnicodeFont;
            case BLOCK_ALTERNATIVES:
                return this.alternativeBlocks;
            case REDUCED_DEBUG_INFO:
                return this.reducedDebugInfo;
            case ENTITY_SHADOWS:
                return this.entityShadows;
            default:
                return false;
        }
    }

    private static String translateArrayElement(String[] var0, int var1) {
        if (var1 < 0 || var1 >= var0.length) {
            var1 = 0;
        }

        return I18n.translate(var0[var1]);
    }

    public String getStringOption(GameOption var1) {
        String var2 = I18n.translate(var1.getTranslationKey()) + ": ";
        if (var1.method_879()) {
            float var6 = this.getFLoatOption(var1);
            float var4 = var1.method_6660(var6);
            if (var1 == GameOption.SENSITIVITY) {
                if (var4 == 0.0F) {
                    return var2 + I18n.translate("options.sensitivity.min");
                } else {
                    return var4 == 1.0F ? var2 + I18n.translate("options.sensitivity.max") : var2 + (int)(var4 * 200.0F) + "%";
                }
            } else if (var1 == GameOption.FOV) {
                if (var6 == 70.0F) {
                    return var2 + I18n.translate("options.fov.min");
                } else {
                    return var6 == 110.0F ? var2 + I18n.translate("options.fov.max") : var2 + (int)var6;
                }
            } else {
                if (var1 == GameOption.FRAMERATE_LIMIT) {
                    return var6 == GameOption.method_6659(var1) ? var2 + I18n.translate("options.framerateLimit.max") : var2 + (int)var6 + " fps";
                }

                if (var1 == GameOption.RENDER_CLOUDS) {
                    return var6 == GameOption.method_9416(var1) ? var2 + I18n.translate("options.cloudHeight.min") : var2 + ((int)var6 + 128);
                }

                if (var1 == GameOption.GAMMA) {
                    if (var4 == 0.0F) {
                        return var2 + I18n.translate("options.gamma.min");
                    } else {
                        return var4 == 1.0F ? var2 + I18n.translate("options.gamma.max") : var2 + "+" + (int)(var4 * 100.0F) + "%";
                    }
                } else if (var1 == GameOption.SATURATION) {
                    return var2 + (int)(var4 * 400.0F) + "%";
                } else if (var1 == GameOption.CHAT_OPACITY) {
                    return var2 + (int)(var4 * 90.0F + 10.0F) + "%";
                } else if (var1 == GameOption.CHAT_HEIGHT_UNFOCUSED) {
                    return var2 + ChatHud.getHeight(var4) + "px";
                } else if (var1 == GameOption.CHAT_HEIGHT_FOCUSED) {
                    return var2 + ChatHud.getHeight(var4) + "px";
                } else if (var1 == GameOption.CHAT_WIDTH) {
                    return var2 + ChatHud.getWidth(var4) + "px";
                } else if (var1 == GameOption.RENDER_DISTANCE) {
                    return var2 + (int)var6 + " chunks";
                } else if (var1 == GameOption.MIPMAP_LEVELS) {
                    return var6 == 0.0F ? var2 + I18n.translate("options.off") : var2 + (int)var6;
                } else if (var1 == GameOption.STREAM_FPS) {
                    return var2 + TwitchAuth.setStreamFps(var4) + " fps";
                } else if (var1 == GameOption.STREAM_KBPS) {
                    return var2 + TwitchAuth.setStreamBitrate(var4) + " Kbps";
                } else if (var1 == GameOption.STREAM_BYTES_PER_PIXEL) {
                    return var2 + String.format("%.3f bpp", TwitchAuth.setStreamBytesPerPixel(var4));
                } else {
                    return var4 == 0.0F ? var2 + I18n.translate("options.off") : var2 + (int)(var4 * 100.0F) + "%";
                }
            }
        } else {
            if (var1.method_881()) {
                boolean var5 = this.gteIntOption(var1);
                return var5 ? var2 + I18n.translate("options.on") : var2 + I18n.translate("options.off");
            }

            if (var1 == GameOption.GUI_SCALE) {
                return var2 + translateArrayElement(GUI_SCALE, this.guiScale);
            }

            if (var1 == GameOption.CHAT_VISIBILITY) {
                return var2 + I18n.translate(this.field_7671.getKey());
            }

            if (var1 == GameOption.PARTICLES) {
                return var2 + translateArrayElement(PARTICLES, this.particle);
            }

            if (var1 == GameOption.AMBIENT_OCCLUSION) {
                return var2 + translateArrayElement(AMBIENT_OCCLUSION, this.ao);
            }

            if (var1 == GameOption.STREAM_COMPRESSION) {
                return var2 + translateArrayElement(CHAT_VISIBILITY, this.streamCompression);
            }

            if (var1 == GameOption.STREAM_CHAT_ENABLED) {
                return var2 + translateArrayElement(STREAM_CHAT_ENABLED, this.streamChatEnabled);
            }

            if (var1 == GameOption.STREAM_CHAT_USER_FILTER) {
                return var2 + translateArrayElement(STREAM_CHAT_USERFILTER, this.streamChatUserFilter);
            }

            if (var1 == GameOption.STREAM_MIC_TOGGLE_BEHAVIOR) {
                return var2 + translateArrayElement(STREAM_MIC_TOGGLE, this.streamMicToggleBehavior);
            }

            if (var1 == GameOption.RENDER_CLOUDS) {
                return var2 + translateArrayElement(GRAPHICS_LEVEL, this.cloudMode);
            }

            if (var1 == GameOption.GRAPHICS) {
                if (this.fancyGraphics) {
                    return var2 + I18n.translate("options.graphics.fancy");
                }

                String var3 = "options.graphics.fast";
                return var2 + I18n.translate("options.graphics.fast");
            } else {
                return var2;
            }
        }
    }

    public void load() {
        try {
            if (!this.optionsFile.exists()) {
                return;
            }

            BufferedReader var1 = new BufferedReader(new FileReader(this.optionsFile));
            String var2 = "";
            this.soundVolumeLevels.clear();

            while ((var2 = var1.readLine()) != null) {
                try {
                    String[] var3 = var2.split(":");
                    if (var3[0].equals("mouseSensitivity")) {
                        this.sensitivity = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("fov")) {
                        this.fov = this.parseFloat(var3[1]) * 40.0F + 70.0F;
                    }

                    if (var3[0].equals("gamma")) {
                        this.gamma = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("saturation")) {
                        this.saturation = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("invertYMouse")) {
                        this.invertYMouse = var3[1].equals("true");
                    }

                    if (var3[0].equals("renderDistance")) {
                        this.viewDistance = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("guiScale")) {
                        this.guiScale = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("particles")) {
                        this.particle = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("bobView")) {
                        this.bobView = var3[1].equals("true");
                    }

                    if (var3[0].equals("anaglyph3d")) {
                        this.anaglyph3d = var3[1].equals("true");
                    }

                    if (var3[0].equals("maxFps")) {
                        this.maxFramerate = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("fboEnable")) {
                        this.fbo = var3[1].equals("true");
                    }

                    if (var3[0].equals("difficulty")) {
                        this.difficulty = Difficulty.byOrdinal(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("fancyGraphics")) {
                        this.fancyGraphics = var3[1].equals("true");
                    }

                    if (var3[0].equals("ao")) {
                        if (var3[1].equals("true")) {
                            this.ao = 2;
                        } else if (var3[1].equals("false")) {
                            this.ao = 0;
                        } else {
                            this.ao = Integer.parseInt(var3[1]);
                        }
                    }

                    if (var3[0].equals("renderClouds")) {
                        if (var3[1].equals("true")) {
                            this.cloudMode = 2;
                        } else if (var3[1].equals("false")) {
                            this.cloudMode = 0;
                        } else if (var3[1].equals("fast")) {
                            this.cloudMode = 1;
                        }
                    }

                    if (var3[0].equals("resourcePacks")) {
                        this.resourcePacks = GSON.fromJson(var2.substring(var2.indexOf(58) + 1), STRING_LIST_TYPE);
                        if (this.resourcePacks == null) {
                            this.resourcePacks = Lists.newArrayList();
                        }
                    }

                    if (var3[0].equals("lastServer") && var3.length >= 2) {
                        this.lastServer = var2.substring(var2.indexOf(58) + 1);
                    }

                    if (var3[0].equals("lang") && var3.length >= 2) {
                        this.language = var3[1];
                    }

                    if (var3[0].equals("chatVisibility")) {
                        this.field_7671 = ChatVisibility.get(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("chatColors")) {
                        this.chatColor = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinks")) {
                        this.chatLink = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinksPrompt")) {
                        this.chatLinkPrompt = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatOpacity")) {
                        this.chatOpacity = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("snooperEnabled")) {
                        this.snopperEnabled = var3[1].equals("true");
                    }

                    if (var3[0].equals("fullscreen")) {
                        this.fullscreen = var3[1].equals("true");
                    }

                    if (var3[0].equals("enableVsync")) {
                        this.vsync = var3[1].equals("true");
                    }

                    if (var3[0].equals("useVbo")) {
                        this.vbo = var3[1].equals("true");
                    }

                    if (var3[0].equals("hideServerAddress")) {
                        this.hideServerAddress = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("pauseOnLostFocus")) {
                        this.pauseOnLostFocus = var3[1].equals("true");
                    }

                    if (var3[0].equals("touchscreen")) {
                        this.touchscreen = var3[1].equals("true");
                    }

                    if (var3[0].equals("overrideHeight")) {
                        this.overrideHeight = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("overrideWidth")) {
                        this.overrideWidth = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("heldItemTooltips")) {
                        this.heldItemTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatHeightFocused")) {
                        this.chatHeightFocused = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("chatHeightUnfocused")) {
                        this.chatHeightUnfocused = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("chatScale")) {
                        this.chatScale = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("chatWidth")) {
                        this.chatWidth = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("showInventoryAchievementHint")) {
                        this.showInventoryAchievementHint = var3[1].equals("true");
                    }

                    if (var3[0].equals("mipmapLevels")) {
                        this.mipmapLevels = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamBytesPerPixel")) {
                        this.streamBytesPerPixel = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("streamMicVolume")) {
                        this.streamMicVolume = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("streamSystemVolume")) {
                        this.streamSystemVolume = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("streamKbps")) {
                        this.streamKbps = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("streamFps")) {
                        this.streamFps = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("streamCompression")) {
                        this.streamCompression = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamSendMetadata")) {
                        this.streamSendMetadata = var3[1].equals("true");
                    }

                    if (var3[0].equals("streamPreferredServer") && var3.length >= 2) {
                        this.currentTexturePackName = var2.substring(var2.indexOf(58) + 1);
                    }

                    if (var3[0].equals("streamChatEnabled")) {
                        this.streamChatEnabled = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamChatUserFilter")) {
                        this.streamChatUserFilter = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("streamMicToggleBehavior")) {
                        this.streamMicToggleBehavior = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("forceUnicodeFont")) {
                        this.forcesUnicodeFont = var3[1].equals("true");
                    }

                    if (var3[0].equals("allowBlockAlternatives")) {
                        this.alternativeBlocks = var3[1].equals("true");
                    }

                    if (var3[0].equals("reducedDebugInfo")) {
                        this.reducedDebugInfo = var3[1].equals("true");
                    }

                    if (var3[0].equals("useNativeTransport")) {
                        this.useNativeTransport = var3[1].equals("true");
                    }

                    if (var3[0].equals("entityShadows")) {
                        this.entityShadows = var3[1].equals("true");
                    }

                    if (var3[0].equals("uploadsPerFrame")) {
                        this.field_22365 = Integer.parseInt(var3[1]);
                    }

                    for (KeyBinding var7 : this.allKeys) {
                        if (var3[0].equals("key_" + var7.getTranslationKey())) {
                            var7.setCode(Integer.parseInt(var3[1]));
                        }
                    }

                    for (SoundCategory var17 : SoundCategory.values()) {
                        if (var3[0].equals("soundCategory_" + var17.getName())) {
                            this.soundVolumeLevels.put(var17, this.parseFloat(var3[1]));
                        }
                    }

                    for (PlayerModelPart var18 : PlayerModelPart.values()) {
                        if (var3[0].equals("modelPart_" + var18.getName())) {
                            this.setPlayerModelPart(var18, var3[1].equals("true"));
                        }
                    }
                } catch (Exception var8) {
                    LOGGER.warn("Skipping bad option: " + var2);
                }
            }

            KeyBinding.updateKeysByCode();
            var1.close();
        } catch (Exception var9) {
            LOGGER.error("Failed to load options", var9);
        }
    }

    private float parseFloat(String var1) {
        if (var1.equals("true")) {
            return 1.0F;
        } else {
            return var1.equals("false") ? 0.0F : Float.parseFloat(var1);
        }
    }

    public void save() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.optionsFile));
            var1.println("invertYMouse:" + this.invertYMouse);
            var1.println("mouseSensitivity:" + this.sensitivity);
            var1.println("fov:" + (this.fov - 70.0F) / 40.0F);
            var1.println("gamma:" + this.gamma);
            var1.println("saturation:" + this.saturation);
            var1.println("renderDistance:" + this.viewDistance);
            var1.println("guiScale:" + this.guiScale);
            var1.println("particles:" + this.particle);
            var1.println("bobView:" + this.bobView);
            var1.println("anaglyph3d:" + this.anaglyph3d);
            var1.println("maxFps:" + this.maxFramerate);
            var1.println("fboEnable:" + this.fbo);
            var1.println("difficulty:" + this.difficulty.getId());
            var1.println("fancyGraphics:" + this.fancyGraphics);
            var1.println("ao:" + this.ao);
            switch (this.cloudMode) {
                case 0:
                    var1.println("renderClouds:false");
                    break;
                case 1:
                    var1.println("renderClouds:fast");
                    break;
                case 2:
                    var1.println("renderClouds:true");
            }

            var1.println("resourcePacks:" + GSON.toJson(this.resourcePacks));
            var1.println("lastServer:" + this.lastServer);
            var1.println("lang:" + this.language);
            var1.println("chatVisibility:" + this.field_7671.getId());
            var1.println("chatColors:" + this.chatColor);
            var1.println("chatLinks:" + this.chatLink);
            var1.println("chatLinksPrompt:" + this.chatLinkPrompt);
            var1.println("chatOpacity:" + this.chatOpacity);
            var1.println("snooperEnabled:" + this.snopperEnabled);
            var1.println("fullscreen:" + this.fullscreen);
            var1.println("enableVsync:" + this.vsync);
            var1.println("useVbo:" + this.vbo);
            var1.println("hideServerAddress:" + this.hideServerAddress);
            var1.println("advancedItemTooltips:" + this.advancedItemTooltips);
            var1.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
            var1.println("touchscreen:" + this.touchscreen);
            var1.println("overrideWidth:" + this.overrideWidth);
            var1.println("overrideHeight:" + this.overrideHeight);
            var1.println("heldItemTooltips:" + this.heldItemTooltips);
            var1.println("chatHeightFocused:" + this.chatHeightFocused);
            var1.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
            var1.println("chatScale:" + this.chatScale);
            var1.println("chatWidth:" + this.chatWidth);
            var1.println("showInventoryAchievementHint:" + this.showInventoryAchievementHint);
            var1.println("mipmapLevels:" + this.mipmapLevels);
            var1.println("streamBytesPerPixel:" + this.streamBytesPerPixel);
            var1.println("streamMicVolume:" + this.streamMicVolume);
            var1.println("streamSystemVolume:" + this.streamSystemVolume);
            var1.println("streamKbps:" + this.streamKbps);
            var1.println("streamFps:" + this.streamFps);
            var1.println("streamCompression:" + this.streamCompression);
            var1.println("streamSendMetadata:" + this.streamSendMetadata);
            var1.println("streamPreferredServer:" + this.currentTexturePackName);
            var1.println("streamChatEnabled:" + this.streamChatEnabled);
            var1.println("streamChatUserFilter:" + this.streamChatUserFilter);
            var1.println("streamMicToggleBehavior:" + this.streamMicToggleBehavior);
            var1.println("forceUnicodeFont:" + this.forcesUnicodeFont);
            var1.println("allowBlockAlternatives:" + this.alternativeBlocks);
            var1.println("reducedDebugInfo:" + this.reducedDebugInfo);
            var1.println("useNativeTransport:" + this.useNativeTransport);
            var1.println("entityShadows:" + this.entityShadows);
            var1.println("uploadsPerFrame:" + this.field_22365);

            for (KeyBinding var5 : this.allKeys) {
                var1.println("key_" + var5.getTranslationKey() + ":" + var5.getCode());
            }

            for (SoundCategory var13 : SoundCategory.values()) {
                var1.println("soundCategory_" + var13.getName() + ":" + this.getSoundVolume(var13));
            }

            for (PlayerModelPart var14 : PlayerModelPart.values()) {
                var1.println("modelPart_" + var14.getName() + ":" + this.playerModelParts.contains(var14));
            }

            var1.close();
        } catch (Exception var6) {
            LOGGER.error("Failed to save options", var6);
        }

        this.onPlayerModelPartChange();
    }

    public float getSoundVolume(SoundCategory var1) {
        return this.soundVolumeLevels.containsKey(var1) ? (Float)this.soundVolumeLevels.get(var1) : 1.0F;
    }

    public void setSoundVolume(SoundCategory var1, float var2) {
        this.client.getSoundManager().updateSoundVolume(var1, var2);
        this.soundVolumeLevels.put(var1, var2);
    }

    public void onPlayerModelPartChange() {
        if (this.client.player != null) {
            int var1 = 0;

            for (PlayerModelPart var3 : this.playerModelParts) {
                var1 |= var3.getBitFlag();
            }

            this.client.player.networkHandler.sendPacket(new ClientSettingsC2SPacket(this.language, this.viewDistance, this.field_7671, this.chatColor, var1));
        }
    }

    public Set getEnabledPlayerModelParts() {
        return ImmutableSet.copyOf(this.playerModelParts);
    }

    public void setPlayerModelPart(PlayerModelPart var1, boolean var2) {
        if (var2) {
            this.playerModelParts.add(var1);
        } else {
            this.playerModelParts.remove(var1);
        }

        this.onPlayerModelPartChange();
    }

    public void togglePlayerModelPart(PlayerModelPart var1) {
        if (!this.getEnabledPlayerModelParts().contains(var1)) {
            this.playerModelParts.add(var1);
        } else {
            this.playerModelParts.remove(var1);
        }

        this.onPlayerModelPartChange();
    }

    public int getCloudMode() {
        return this.viewDistance >= 4 ? this.cloudMode : 0;
    }

    public boolean shouldUseNativeTransport() {
        return this.useNativeTransport;
    }
}

