package net.minecraft.client.options;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.twitch.Twitch;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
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
    private static final ParameterizedType STRING_LIST_TYPE = new GameOptions__79585668();
    private static final String[] GUI_SCALE_SETTINGS = new String[]{
        "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
    };
    private static final String[] PARTICLE_SETTINGS = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] AMBIENT_OCCLUSION_SETTINGS = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    private static final String[] STREAM_COMPRESSION_SETTINGS = new String[]{
        "options.stream.compression.low", "options.stream.compression.medium", "options.stream.compression.high"
    };
    private static final String[] STREAM_CHAT_ENABLED_SETTINGS = new String[]{
        "options.stream.chat.enabled.streaming", "options.stream.chat.enabled.always", "options.stream.chat.enabled.never"
    };
    private static final String[] STREAM_USER_FILTER_SETTINGS = new String[]{
        "options.stream.chat.userFilter.all", "options.stream.chat.userFilter.subs", "options.stream.chat.userFilter.mods"
    };
    private static final String[] STREAM_MIC_TOGGLE_SETTINGS = new String[]{"options.stream.mic_toggle.mute", "options.stream.mic_toggle.talk"};
    private static final String[] GRAPHICS_SETTINGS = new String[]{"options.off", "options.graphics.fast", "options.graphics.fancy"};
    public float mouseSensitivity = 0.5F;
    public boolean invertMouseY;
    public int viewDistance = -1;
    public boolean viewBobbing = true;
    public boolean anaglyph;
    public boolean fboEnable = true;
    public int fpsLimit = 120;
    public int cloudRenderMode = 2;
    public boolean fancyGraphics = true;
    public int ambientOcclusion = 2;
    public List resourcePacks = Lists.newArrayList();
    public PlayerEntity__ChatVisibility chatVisibility = PlayerEntity__ChatVisibility.FULL;
    public boolean chatColors = true;
    public boolean chatLinks = true;
    public boolean chatLinksPrompt = true;
    public float chatOpacity = 1.0F;
    public boolean snooperEnabled = true;
    public boolean fullscreen;
    public boolean vsync = true;
    public boolean useVbo = false;
    public boolean allowBlockAlternatives = true;
    public boolean reducedDebugInfo = false;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnUnfocus = true;
    private final Set playerModelParts = Sets.newHashSet(PlayerModelPart.values());
    public boolean touchscreen;
    public int overrideWidth;
    public int overrideHeight;
    public boolean itemInHandTooltips = true;
    public float chatScale = 1.0F;
    public float chatWidth = 1.0F;
    public float unfocusedChatHeight = 0.44366196F;
    public float focusedChatHeight = 1.0F;
    public boolean showInventoryAchievementHint = true;
    public int mipmapLevels = 4;
    private Map soundCategoryVolumes = Maps.newEnumMap(SoundCategory.class);
    public float streamBytesPerPixel = 0.5F;
    public float streamMicVolume = 1.0F;
    public float streamSystemVolume = 1.0F;
    public float streamKbps = 0.5412844F;
    public float streamFps = 0.31690142F;
    public int streamCompression = 1;
    public boolean streamSendMetadata = true;
    public String streamPreferredServer = "";
    public int streamChatEnabled = 0;
    public int streamChatUserFilter = 0;
    public int streamMicToggleBehavior = 0;
    public boolean useNativeTransport = true;
    public boolean renderClouds = true;
    public int chunksPerFrame = 16;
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
    public KeyBinding spectatorOutlinesKey = new KeyBinding("key.spectatorOutlines", 0, "key.categories.misc");
    public KeyBinding streamStartStopKey = new KeyBinding("key.streamStartStop", 64, "key.categories.stream");
    public KeyBinding streamPauseKey = new KeyBinding("key.streamPauseUnpause", 65, "key.categories.stream");
    public KeyBinding streamCommercialKey = new KeyBinding("key.streamCommercial", 0, "key.categories.stream");
    public KeyBinding streamToggleMicKey = new KeyBinding("key.streamToggleMic", 0, "key.categories.stream");
    public KeyBinding[] hotbarKeyBindings = new KeyBinding[]{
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
            this.streamStartStopKey,
            this.streamPauseKey,
            this.streamCommercialKey,
            this.streamToggleMicKey,
            this.fullscreenKey,
            this.spectatorOutlinesKey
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
    public float fov = 70.0F;
    public float gamma;
    public float saturation;
    public int guiScale;
    public int particles;
    public String language = "en_US";
    public boolean forceUnicodeFont = false;

    public GameOptions(Minecraft var1, File var2) {
        this.minecraft = var1;
        this.file = new File(var2, "options.txt");
        if (var1.is64Bit() && Runtime.getRuntime().maxMemory() >= 1000000000L) {
            GameOptions__Option.RENDER_DISTANCE.setMax(32.0F);
        } else {
            GameOptions__Option.RENDER_DISTANCE.setMax(16.0F);
        }

        this.viewDistance = var1.is64Bit() ? 12 : 8;
        this.load();
    }

    public GameOptions() {
    }

    public static String getKeyName(int var0) {
        if (var0 < 0) {
            return I18n.translate("key.mouseButton", var0 + 101);
        } else {
            return var0 < 256 ? Keyboard.getKeyName(var0) : String.format("%c", (char)(var0 - 256)).toUpperCase();
        }
    }

    public static boolean isPressed(KeyBinding var0) {
        if (var0.getKeyCode() == 0) {
            return false;
        } else {
            return var0.getKeyCode() < 0 ? Mouse.isButtonDown(var0.getKeyCode() + 100) : Keyboard.isKeyDown(var0.getKeyCode());
        }
    }

    public void setKeyCode(KeyBinding var1, int var2) {
        var1.setKeyCode(var2);
        this.save();
    }

    public void set(GameOptions__Option var1, float var2) {
        if (var1 == GameOptions__Option.SENSITIVITY) {
            this.mouseSensitivity = var2;
        }

        if (var1 == GameOptions__Option.FOV) {
            this.fov = var2;
        }

        if (var1 == GameOptions__Option.GAMMA) {
            this.gamma = var2;
        }

        if (var1 == GameOptions__Option.FRAMERATE_LIMIT) {
            this.fpsLimit = (int)var2;
        }

        if (var1 == GameOptions__Option.CHAT_OPACITY) {
            this.chatOpacity = var2;
            this.minecraft.gui.getChat().reset();
        }

        if (var1 == GameOptions__Option.CHAT_HEIGHT_FOCUSED) {
            this.focusedChatHeight = var2;
            this.minecraft.gui.getChat().reset();
        }

        if (var1 == GameOptions__Option.CHAT_HEIGHT_UNFOCUSED) {
            this.unfocusedChatHeight = var2;
            this.minecraft.gui.getChat().reset();
        }

        if (var1 == GameOptions__Option.CHAT_WIDTH) {
            this.chatWidth = var2;
            this.minecraft.gui.getChat().reset();
        }

        if (var1 == GameOptions__Option.CHAT_SCALE) {
            this.chatScale = var2;
            this.minecraft.gui.getChat().reset();
        }

        if (var1 == GameOptions__Option.MAPMAP_LEVELS) {
            int var3 = this.mipmapLevels;
            this.mipmapLevels = (int)var2;
            if (var3 != var2) {
                this.minecraft.getBlocksAtlas().setMaxMipLevel(this.mipmapLevels);
                this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                this.minecraft.getBlocksAtlas().setFilter(false, this.mipmapLevels > 0);
                this.minecraft.reloadResourcesAsync();
            }
        }

        if (var1 == GameOptions__Option.BLOCK_ALTERNATIVES) {
            this.allowBlockAlternatives = !this.allowBlockAlternatives;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.RENDER_DISTANCE) {
            this.viewDistance = (int)var2;
            this.minecraft.worldRenderer.onViewChanged();
        }

        if (var1 == GameOptions__Option.STREAM_BYTES_PER_PIXEL) {
            this.streamBytesPerPixel = var2;
        }

        if (var1 == GameOptions__Option.STREAM_VOLUME_MIC) {
            this.streamMicVolume = var2;
            this.minecraft.getTwitchStream().updateVolume();
        }

        if (var1 == GameOptions__Option.STREAM_VOLUME_SYSTEM) {
            this.streamSystemVolume = var2;
            this.minecraft.getTwitchStream().updateVolume();
        }

        if (var1 == GameOptions__Option.STREAM_KBPS) {
            this.streamKbps = var2;
        }

        if (var1 == GameOptions__Option.STREAM_FPS) {
            this.streamFps = var2;
        }
    }

    public void set(GameOptions__Option var1, int var2) {
        if (var1 == GameOptions__Option.INVERT_MOUSE) {
            this.invertMouseY = !this.invertMouseY;
        }

        if (var1 == GameOptions__Option.GUI_SCALE) {
            this.guiScale = this.guiScale + var2 & 3;
        }

        if (var1 == GameOptions__Option.PARTICLES) {
            this.particles = (this.particles + var2) % 3;
        }

        if (var1 == GameOptions__Option.VIEW_BOBBING) {
            this.viewBobbing = !this.viewBobbing;
        }

        if (var1 == GameOptions__Option.RENDER_CLOUDS) {
            this.cloudRenderMode = (this.cloudRenderMode + var2) % 3;
        }

        if (var1 == GameOptions__Option.FORCE_UNICODE_FONT) {
            this.forceUnicodeFont = !this.forceUnicodeFont;
            this.minecraft.textRenderer.setUnicode(this.minecraft.getLanguageManager().isUnicode() || this.forceUnicodeFont);
        }

        if (var1 == GameOptions__Option.FBO_ENABLE) {
            this.fboEnable = !this.fboEnable;
        }

        if (var1 == GameOptions__Option.ANAGLYPH) {
            this.anaglyph = !this.anaglyph;
            this.minecraft.reloadResources();
        }

        if (var1 == GameOptions__Option.GRAPHICS) {
            this.fancyGraphics = !this.fancyGraphics;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.AMBIENT_OCCLUSION) {
            this.ambientOcclusion = (this.ambientOcclusion + var2) % 3;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.CHAT_VISIBILITY) {
            this.chatVisibility = PlayerEntity__ChatVisibility.byIndex((this.chatVisibility.getIndex() + var2) % 3);
        }

        if (var1 == GameOptions__Option.STREAM_COMPRESSION) {
            this.streamCompression = (this.streamCompression + var2) % 3;
        }

        if (var1 == GameOptions__Option.STREAM_SEND_METADATA) {
            this.streamSendMetadata = !this.streamSendMetadata;
        }

        if (var1 == GameOptions__Option.STREAM_CHAT_ENABLED) {
            this.streamChatEnabled = (this.streamChatEnabled + var2) % 3;
        }

        if (var1 == GameOptions__Option.STREAM_CHAT_USER_FILTER) {
            this.streamChatUserFilter = (this.streamChatUserFilter + var2) % 3;
        }

        if (var1 == GameOptions__Option.STREAM_MIC_TOGGLE_BEHAVIOR) {
            this.streamMicToggleBehavior = (this.streamMicToggleBehavior + var2) % 2;
        }

        if (var1 == GameOptions__Option.CHAT_COLOR) {
            this.chatColors = !this.chatColors;
        }

        if (var1 == GameOptions__Option.CHAT_LINKS) {
            this.chatLinks = !this.chatLinks;
        }

        if (var1 == GameOptions__Option.CHAT_LINKS_PROMPT) {
            this.chatLinksPrompt = !this.chatLinksPrompt;
        }

        if (var1 == GameOptions__Option.SNOOPER_ENABLED) {
            this.snooperEnabled = !this.snooperEnabled;
        }

        if (var1 == GameOptions__Option.TOUCHSCREEN) {
            this.touchscreen = !this.touchscreen;
        }

        if (var1 == GameOptions__Option.USE_FULLSCREEN) {
            this.fullscreen = !this.fullscreen;
            if (this.minecraft.isFullscreen() != this.fullscreen) {
                this.minecraft.toggleFullscreen();
            }
        }

        if (var1 == GameOptions__Option.ENABLE_VSYNC) {
            this.vsync = !this.vsync;
            Display.setVSyncEnabled(this.vsync);
        }

        if (var1 == GameOptions__Option.USE_VBO) {
            this.useVbo = !this.useVbo;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.BLOCK_ALTERNATIVES) {
            this.allowBlockAlternatives = !this.allowBlockAlternatives;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.REDUCED_DEBUG_INFO) {
            this.reducedDebugInfo = !this.reducedDebugInfo;
        }

        if (var1 == GameOptions__Option.ENTITY_SHADOWS) {
            this.renderClouds = !this.renderClouds;
        }

        this.save();
    }

    public float getFloat(GameOptions__Option var1) {
        if (var1 == GameOptions__Option.FOV) {
            return this.fov;
        } else if (var1 == GameOptions__Option.GAMMA) {
            return this.gamma;
        } else if (var1 == GameOptions__Option.SATURATION) {
            return this.saturation;
        } else if (var1 == GameOptions__Option.SENSITIVITY) {
            return this.mouseSensitivity;
        } else if (var1 == GameOptions__Option.CHAT_OPACITY) {
            return this.chatOpacity;
        } else if (var1 == GameOptions__Option.CHAT_HEIGHT_FOCUSED) {
            return this.focusedChatHeight;
        } else if (var1 == GameOptions__Option.CHAT_HEIGHT_UNFOCUSED) {
            return this.unfocusedChatHeight;
        } else if (var1 == GameOptions__Option.CHAT_SCALE) {
            return this.chatScale;
        } else if (var1 == GameOptions__Option.CHAT_WIDTH) {
            return this.chatWidth;
        } else if (var1 == GameOptions__Option.FRAMERATE_LIMIT) {
            return this.fpsLimit;
        } else if (var1 == GameOptions__Option.MAPMAP_LEVELS) {
            return this.mipmapLevels;
        } else if (var1 == GameOptions__Option.RENDER_DISTANCE) {
            return this.viewDistance;
        } else if (var1 == GameOptions__Option.STREAM_BYTES_PER_PIXEL) {
            return this.streamBytesPerPixel;
        } else if (var1 == GameOptions__Option.STREAM_VOLUME_MIC) {
            return this.streamMicVolume;
        } else if (var1 == GameOptions__Option.STREAM_VOLUME_SYSTEM) {
            return this.streamSystemVolume;
        } else if (var1 == GameOptions__Option.STREAM_KBPS) {
            return this.streamKbps;
        } else {
            return var1 == GameOptions__Option.STREAM_FPS ? this.streamFps : 0.0F;
        }
    }

    public boolean getBoolean(GameOptions__Option var1) {
        switch (var1) {
            case INVERT_MOUSE:
                return this.invertMouseY;
            case VIEW_BOBBING:
                return this.viewBobbing;
            case ANAGLYPH:
                return this.anaglyph;
            case FBO_ENABLE:
                return this.fboEnable;
            case CHAT_COLOR:
                return this.chatColors;
            case CHAT_LINKS:
                return this.chatLinks;
            case CHAT_LINKS_PROMPT:
                return this.chatLinksPrompt;
            case SNOOPER_ENABLED:
                return this.snooperEnabled;
            case USE_FULLSCREEN:
                return this.fullscreen;
            case ENABLE_VSYNC:
                return this.vsync;
            case USE_VBO:
                return this.useVbo;
            case TOUCHSCREEN:
                return this.touchscreen;
            case STREAM_SEND_METADATA:
                return this.streamSendMetadata;
            case FORCE_UNICODE_FONT:
                return this.forceUnicodeFont;
            case BLOCK_ALTERNATIVES:
                return this.allowBlockAlternatives;
            case REDUCED_DEBUG_INFO:
                return this.reducedDebugInfo;
            case ENTITY_SHADOWS:
                return this.renderClouds;
            default:
                return false;
        }
    }

    private static String translateIntegerValue(String[] var0, int var1) {
        if (var1 < 0 || var1 >= var0.length) {
            var1 = 0;
        }

        return I18n.translate(var0[var1]);
    }

    public String getAsString(GameOptions__Option var1) {
        String var2 = I18n.translate(var1.getName()) + ": ";
        if (var1.isFloat()) {
            float var6 = this.getFloat(var1);
            float var4 = var1.normalize(var6);
            if (var1 == GameOptions__Option.SENSITIVITY) {
                if (var4 == 0.0F) {
                    return var2 + I18n.translate("options.sensitivity.min");
                } else {
                    return var4 == 1.0F ? var2 + I18n.translate("options.sensitivity.max") : var2 + (int)(var4 * 200.0F) + "%";
                }
            } else if (var1 == GameOptions__Option.FOV) {
                if (var6 == 70.0F) {
                    return var2 + I18n.translate("options.fov.min");
                } else {
                    return var6 == 110.0F ? var2 + I18n.translate("options.fov.max") : var2 + (int)var6;
                }
            } else {
                if (var1 == GameOptions__Option.FRAMERATE_LIMIT) {
                    return var6 == GameOptions__Option.getMaxValue(var1) ? var2 + I18n.translate("options.framerateLimit.max") : var2 + (int)var6 + " fps";
                }

                if (var1 == GameOptions__Option.RENDER_CLOUDS) {
                    return var6 == GameOptions__Option.m_34530385(var1) ? var2 + I18n.translate("options.cloudHeight.min") : var2 + ((int)var6 + 128);
                }

                if (var1 == GameOptions__Option.GAMMA) {
                    if (var4 == 0.0F) {
                        return var2 + I18n.translate("options.gamma.min");
                    } else {
                        return var4 == 1.0F ? var2 + I18n.translate("options.gamma.max") : var2 + "+" + (int)(var4 * 100.0F) + "%";
                    }
                } else if (var1 == GameOptions__Option.SATURATION) {
                    return var2 + (int)(var4 * 400.0F) + "%";
                } else if (var1 == GameOptions__Option.CHAT_OPACITY) {
                    return var2 + (int)(var4 * 90.0F + 10.0F) + "%";
                } else if (var1 == GameOptions__Option.CHAT_HEIGHT_UNFOCUSED) {
                    return var2 + ChatGui.getHeight(var4) + "px";
                } else if (var1 == GameOptions__Option.CHAT_HEIGHT_FOCUSED) {
                    return var2 + ChatGui.getHeight(var4) + "px";
                } else if (var1 == GameOptions__Option.CHAT_WIDTH) {
                    return var2 + ChatGui.getWidth(var4) + "px";
                } else if (var1 == GameOptions__Option.RENDER_DISTANCE) {
                    return var2 + (int)var6 + " chunks";
                } else if (var1 == GameOptions__Option.MAPMAP_LEVELS) {
                    return var6 == 0.0F ? var2 + I18n.translate("options.off") : var2 + (int)var6;
                } else if (var1 == GameOptions__Option.STREAM_FPS) {
                    return var2 + Twitch.m_07155626(var4) + " fps";
                } else if (var1 == GameOptions__Option.STREAM_KBPS) {
                    return var2 + Twitch.m_19819309(var4) + " Kbps";
                } else if (var1 == GameOptions__Option.STREAM_BYTES_PER_PIXEL) {
                    return var2 + String.format("%.3f bpp", Twitch.m_70909363(var4));
                } else {
                    return var4 == 0.0F ? var2 + I18n.translate("options.off") : var2 + (int)(var4 * 100.0F) + "%";
                }
            }
        } else {
            if (var1.isBoolean()) {
                boolean var5 = this.getBoolean(var1);
                return var5 ? var2 + I18n.translate("options.on") : var2 + I18n.translate("options.off");
            }

            if (var1 == GameOptions__Option.GUI_SCALE) {
                return var2 + translateIntegerValue(GUI_SCALE_SETTINGS, this.guiScale);
            }

            if (var1 == GameOptions__Option.CHAT_VISIBILITY) {
                return var2 + I18n.translate(this.chatVisibility.getId());
            }

            if (var1 == GameOptions__Option.PARTICLES) {
                return var2 + translateIntegerValue(PARTICLE_SETTINGS, this.particles);
            }

            if (var1 == GameOptions__Option.AMBIENT_OCCLUSION) {
                return var2 + translateIntegerValue(AMBIENT_OCCLUSION_SETTINGS, this.ambientOcclusion);
            }

            if (var1 == GameOptions__Option.STREAM_COMPRESSION) {
                return var2 + translateIntegerValue(STREAM_COMPRESSION_SETTINGS, this.streamCompression);
            }

            if (var1 == GameOptions__Option.STREAM_CHAT_ENABLED) {
                return var2 + translateIntegerValue(STREAM_CHAT_ENABLED_SETTINGS, this.streamChatEnabled);
            }

            if (var1 == GameOptions__Option.STREAM_CHAT_USER_FILTER) {
                return var2 + translateIntegerValue(STREAM_USER_FILTER_SETTINGS, this.streamChatUserFilter);
            }

            if (var1 == GameOptions__Option.STREAM_MIC_TOGGLE_BEHAVIOR) {
                return var2 + translateIntegerValue(STREAM_MIC_TOGGLE_SETTINGS, this.streamMicToggleBehavior);
            }

            if (var1 == GameOptions__Option.RENDER_CLOUDS) {
                return var2 + translateIntegerValue(GRAPHICS_SETTINGS, this.cloudRenderMode);
            }

            if (var1 == GameOptions__Option.GRAPHICS) {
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
            if (!this.file.exists()) {
                return;
            }

            BufferedReader var1 = new BufferedReader(new FileReader(this.file));
            String var2 = "";
            this.soundCategoryVolumes.clear();

            while ((var2 = var1.readLine()) != null) {
                try {
                    String[] var3 = var2.split(":");
                    if (var3[0].equals("mouseSensitivity")) {
                        this.mouseSensitivity = this.parseFloat(var3[1]);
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
                        this.invertMouseY = var3[1].equals("true");
                    }

                    if (var3[0].equals("renderDistance")) {
                        this.viewDistance = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("guiScale")) {
                        this.guiScale = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("particles")) {
                        this.particles = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("bobView")) {
                        this.viewBobbing = var3[1].equals("true");
                    }

                    if (var3[0].equals("anaglyph3d")) {
                        this.anaglyph = var3[1].equals("true");
                    }

                    if (var3[0].equals("maxFps")) {
                        this.fpsLimit = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("fboEnable")) {
                        this.fboEnable = var3[1].equals("true");
                    }

                    if (var3[0].equals("difficulty")) {
                        this.difficulty = Difficulty.byId(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("fancyGraphics")) {
                        this.fancyGraphics = var3[1].equals("true");
                    }

                    if (var3[0].equals("ao")) {
                        if (var3[1].equals("true")) {
                            this.ambientOcclusion = 2;
                        } else if (var3[1].equals("false")) {
                            this.ambientOcclusion = 0;
                        } else {
                            this.ambientOcclusion = Integer.parseInt(var3[1]);
                        }
                    }

                    if (var3[0].equals("renderClouds")) {
                        if (var3[1].equals("true")) {
                            this.cloudRenderMode = 2;
                        } else if (var3[1].equals("false")) {
                            this.cloudRenderMode = 0;
                        } else if (var3[1].equals("fast")) {
                            this.cloudRenderMode = 1;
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
                        this.chatVisibility = PlayerEntity__ChatVisibility.byIndex(Integer.parseInt(var3[1]));
                    }

                    if (var3[0].equals("chatColors")) {
                        this.chatColors = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinks")) {
                        this.chatLinks = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatLinksPrompt")) {
                        this.chatLinksPrompt = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatOpacity")) {
                        this.chatOpacity = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("snooperEnabled")) {
                        this.snooperEnabled = var3[1].equals("true");
                    }

                    if (var3[0].equals("fullscreen")) {
                        this.fullscreen = var3[1].equals("true");
                    }

                    if (var3[0].equals("enableVsync")) {
                        this.vsync = var3[1].equals("true");
                    }

                    if (var3[0].equals("useVbo")) {
                        this.useVbo = var3[1].equals("true");
                    }

                    if (var3[0].equals("hideServerAddress")) {
                        this.hideServerAddress = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("pauseOnLostFocus")) {
                        this.pauseOnUnfocus = var3[1].equals("true");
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
                        this.itemInHandTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("chatHeightFocused")) {
                        this.focusedChatHeight = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("chatHeightUnfocused")) {
                        this.unfocusedChatHeight = this.parseFloat(var3[1]);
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
                        this.streamPreferredServer = var2.substring(var2.indexOf(58) + 1);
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
                        this.forceUnicodeFont = var3[1].equals("true");
                    }

                    if (var3[0].equals("allowBlockAlternatives")) {
                        this.allowBlockAlternatives = var3[1].equals("true");
                    }

                    if (var3[0].equals("reducedDebugInfo")) {
                        this.reducedDebugInfo = var3[1].equals("true");
                    }

                    if (var3[0].equals("useNativeTransport")) {
                        this.useNativeTransport = var3[1].equals("true");
                    }

                    if (var3[0].equals("entityShadows")) {
                        this.renderClouds = var3[1].equals("true");
                    }

                    if (var3[0].equals("uploadsPerFrame")) {
                        this.chunksPerFrame = Integer.parseInt(var3[1]);
                    }

                    for (KeyBinding var7 : this.keyBindings) {
                        if (var3[0].equals("key_" + var7.getName())) {
                            var7.setKeyCode(Integer.parseInt(var3[1]));
                        }
                    }

                    for (SoundCategory var17 : SoundCategory.values()) {
                        if (var3[0].equals("soundCategory_" + var17.getName())) {
                            this.soundCategoryVolumes.put(var17, this.parseFloat(var3[1]));
                        }
                    }

                    for (PlayerModelPart var18 : PlayerModelPart.values()) {
                        if (var3[0].equals("modelPart_" + var18.getKey())) {
                            this.setPlayerModelPart(var18, var3[1].equals("true"));
                        }
                    }
                } catch (Exception var8) {
                    LOGGER.warn("Skipping bad option: " + var2);
                }
            }

            KeyBinding.resetMapping();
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
            PrintWriter var1 = new PrintWriter(new FileWriter(this.file));
            var1.println("invertYMouse:" + this.invertMouseY);
            var1.println("mouseSensitivity:" + this.mouseSensitivity);
            var1.println("fov:" + (this.fov - 70.0F) / 40.0F);
            var1.println("gamma:" + this.gamma);
            var1.println("saturation:" + this.saturation);
            var1.println("renderDistance:" + this.viewDistance);
            var1.println("guiScale:" + this.guiScale);
            var1.println("particles:" + this.particles);
            var1.println("bobView:" + this.viewBobbing);
            var1.println("anaglyph3d:" + this.anaglyph);
            var1.println("maxFps:" + this.fpsLimit);
            var1.println("fboEnable:" + this.fboEnable);
            var1.println("difficulty:" + this.difficulty.getId());
            var1.println("fancyGraphics:" + this.fancyGraphics);
            var1.println("ao:" + this.ambientOcclusion);
            switch (this.cloudRenderMode) {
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
            var1.println("chatVisibility:" + this.chatVisibility.getIndex());
            var1.println("chatColors:" + this.chatColors);
            var1.println("chatLinks:" + this.chatLinks);
            var1.println("chatLinksPrompt:" + this.chatLinksPrompt);
            var1.println("chatOpacity:" + this.chatOpacity);
            var1.println("snooperEnabled:" + this.snooperEnabled);
            var1.println("fullscreen:" + this.fullscreen);
            var1.println("enableVsync:" + this.vsync);
            var1.println("useVbo:" + this.useVbo);
            var1.println("hideServerAddress:" + this.hideServerAddress);
            var1.println("advancedItemTooltips:" + this.advancedItemTooltips);
            var1.println("pauseOnLostFocus:" + this.pauseOnUnfocus);
            var1.println("touchscreen:" + this.touchscreen);
            var1.println("overrideWidth:" + this.overrideWidth);
            var1.println("overrideHeight:" + this.overrideHeight);
            var1.println("heldItemTooltips:" + this.itemInHandTooltips);
            var1.println("chatHeightFocused:" + this.focusedChatHeight);
            var1.println("chatHeightUnfocused:" + this.unfocusedChatHeight);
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
            var1.println("streamPreferredServer:" + this.streamPreferredServer);
            var1.println("streamChatEnabled:" + this.streamChatEnabled);
            var1.println("streamChatUserFilter:" + this.streamChatUserFilter);
            var1.println("streamMicToggleBehavior:" + this.streamMicToggleBehavior);
            var1.println("forceUnicodeFont:" + this.forceUnicodeFont);
            var1.println("allowBlockAlternatives:" + this.allowBlockAlternatives);
            var1.println("reducedDebugInfo:" + this.reducedDebugInfo);
            var1.println("useNativeTransport:" + this.useNativeTransport);
            var1.println("entityShadows:" + this.renderClouds);
            var1.println("uploadsPerFrame:" + this.chunksPerFrame);

            for (KeyBinding var5 : this.keyBindings) {
                var1.println("key_" + var5.getName() + ":" + var5.getKeyCode());
            }

            for (SoundCategory var13 : SoundCategory.values()) {
                var1.println("soundCategory_" + var13.getName() + ":" + this.getSoundCategoryVolume(var13));
            }

            for (PlayerModelPart var14 : PlayerModelPart.values()) {
                var1.println("modelPart_" + var14.getKey() + ":" + this.playerModelParts.contains(var14));
            }

            var1.close();
        } catch (Exception var6) {
            LOGGER.error("Failed to save options", var6);
        }

        this.syncClientSettings();
    }

    public float getSoundCategoryVolume(SoundCategory var1) {
        return this.soundCategoryVolumes.containsKey(var1) ? (Float)this.soundCategoryVolumes.get(var1) : 1.0F;
    }

    public void setSoundCategoryVolume(SoundCategory var1, float var2) {
        this.minecraft.getSoundManager().setVolume(var1, var2);
        this.soundCategoryVolumes.put(var1, var2);
    }

    public void syncClientSettings() {
        if (this.minecraft.player != null) {
            int var1 = 0;

            for (PlayerModelPart var3 : this.playerModelParts) {
                var1 |= var3.getFlag();
            }

            this.minecraft
                .player
                .networkHandler
                .sendPacket(new ClientSettingsC2SPacket(this.language, this.viewDistance, this.chatVisibility, this.chatColors, var1));
        }
    }

    public Set getPlayerModelParts() {
        return ImmutableSet.copyOf(this.playerModelParts);
    }

    public void setPlayerModelPart(PlayerModelPart var1, boolean var2) {
        if (var2) {
            this.playerModelParts.add(var1);
        } else {
            this.playerModelParts.remove(var1);
        }

        this.syncClientSettings();
    }

    public void togglePlayerModelPart(PlayerModelPart var1) {
        if (!this.getPlayerModelParts().contains(var1)) {
            this.playerModelParts.add(var1);
        } else {
            this.playerModelParts.remove(var1);
        }

        this.syncClientSettings();
    }

    public int getCloudRenderMode() {
        return this.viewDistance >= 4 ? this.cloudRenderMode : 0;
    }

    public boolean shouldUseNativeTransport() {
        return this.useNativeTransport;
    }
}

