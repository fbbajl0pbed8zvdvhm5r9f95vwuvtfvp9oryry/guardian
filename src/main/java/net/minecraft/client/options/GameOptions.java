package net.minecraft.client.options;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.packet.ClientSettingsPacket;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class GameOptions {
    private static final String[] RENDER_DISTANCE_SETTINGS = new String[]{
        "options.renderDistance.far", "options.renderDistance.normal", "options.renderDistance.short", "options.renderDistance.tiny"
    };
    private static final String[] DIFFICULTY_SETTINGS = new String[]{
        "options.difficulty.peaceful", "options.difficulty.easy", "options.difficulty.normal", "options.difficulty.hard"
    };
    private static final String[] GUI_SCALE_SETTINGS = new String[]{
        "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
    };
    private static final String[] CHAT_VISIBILITY_SETTINGS = new String[]{
        "options.chat.visibility.full", "options.chat.visibility.system", "options.chat.visibility.hidden"
    };
    private static final String[] PARTICLE_SETTINGS = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] FPS_LIMIT_SETTINGS = new String[]{"performance.max", "performance.balanced", "performance.powersaver"};
    private static final String[] AMBIENT_OCCLUSION_SETTINGS = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    public float musicVolume = 1.0F;
    public float soundVolume = 1.0F;
    public float mouseSensitivity = 0.5F;
    public boolean invertMouseY = false;
    public int viewDistance = 0;
    public boolean viewBobbing = true;
    public boolean anaglyph = false;
    public boolean advancedOpengl = false;
    public int fpsLimit = 1;
    public boolean fancyGraphics = true;
    public int ambientOcclusion = 2;
    public boolean renderClouds = true;
    public String skin = "Default";
    public int chatVisibility = 0;
    public boolean chatColors = true;
    public boolean chatLinks = true;
    public boolean chatLinksPrompt = true;
    public float chatOpacity = 1.0F;
    public boolean serverTextures = true;
    public boolean snooperEnabled = true;
    public boolean fullscreen = false;
    public boolean vsync = true;
    public boolean hideServerAddress = false;
    public boolean advancedItemTooltips = false;
    public boolean pauseOnUnfocus = true;
    public boolean showCape = true;
    public boolean touchscreen = false;
    public int overrideWidth = 0;
    public int overrideHeight = 0;
    public boolean itemInHandTooltips = true;
    public float chatScale = 1.0F;
    public float chatWidth = 1.0F;
    public float unfocusedChatHeight = 0.44366196F;
    public float focusedChatHeight = 1.0F;
    public KeyBinding forwardKey = new KeyBinding("key.forward", 17);
    public KeyBinding leftKey = new KeyBinding("key.left", 30);
    public KeyBinding backKey = new KeyBinding("key.back", 31);
    public KeyBinding rightKey = new KeyBinding("key.right", 32);
    public KeyBinding jumpKey = new KeyBinding("key.jump", 57);
    public KeyBinding inventoryKey = new KeyBinding("key.inventory", 18);
    public KeyBinding dropKey = new KeyBinding("key.drop", 16);
    public KeyBinding chatKey = new KeyBinding("key.chat", 20);
    public KeyBinding sneakKey = new KeyBinding("key.sneak", 42);
    public KeyBinding attackKey = new KeyBinding("key.attack", -100);
    public KeyBinding useKey = new KeyBinding("key.use", -99);
    public KeyBinding playerListKey = new KeyBinding("key.playerlist", 15);
    public KeyBinding pickItemKey = new KeyBinding("key.pickItem", -98);
    public KeyBinding commandKey = new KeyBinding("key.command", 53);
    public KeyBinding[] keyBindings = new KeyBinding[]{
        this.attackKey,
        this.useKey,
        this.forwardKey,
        this.leftKey,
        this.backKey,
        this.rightKey,
        this.jumpKey,
        this.sneakKey,
        this.dropKey,
        this.inventoryKey,
        this.chatKey,
        this.playerListKey,
        this.pickItemKey,
        this.commandKey
    };
    protected Minecraft minecraft;
    private File file;
    public int difficulty = 2;
    public boolean hideGui = false;
    public int perspective = 0;
    public boolean debugEnabled = false;
    public boolean debugProfilerEnabled = false;
    public String lastServer = "";
    public boolean discreteScroll = false;
    public boolean smoothCamera = false;
    public boolean debugCamera = false;
    public float totalDiscreteScroll = 1.0F;
    public float f_69299673 = 1.0F;
    public float fov = 0.0F;
    public float gamma = 0.0F;
    public int guiScale = 0;
    public int particles = 0;
    public String language = "en_US";

    public GameOptions(Minecraft var1, File var2) {
        this.minecraft = var1;
        this.file = new File(var2, "options.txt");
        this.load();
    }

    public GameOptions() {
    }

    public String getKeyBindingName(int var1) {
        Language var2 = Language.getInstance();
        return var2.translate(this.keyBindings[var1].name);
    }

    public String getBoundKeyName(int var1) {
        int var2 = this.keyBindings[var1].keyCode;
        return getKeyName(var2);
    }

    public static String getKeyName(int var0) {
        return var0 < 0 ? I18n.translate("key.mouseButton", var0 + 101) : Keyboard.getKeyName(var0);
    }

    public static boolean isPressed(KeyBinding var0) {
        return var0.keyCode < 0 ? Mouse.isButtonDown(var0.keyCode + 100) : Keyboard.isKeyDown(var0.keyCode);
    }

    public void bindKey(int var1, int var2) {
        this.keyBindings[var1].keyCode = var2;
        this.save();
    }

    public void set(GameOptions__Option var1, float var2) {
        if (var1 == GameOptions__Option.MUSIC) {
            this.musicVolume = var2;
            this.minecraft.soundEngine.volumeChanged();
        }

        if (var1 == GameOptions__Option.SOUND) {
            this.soundVolume = var2;
            this.minecraft.soundEngine.volumeChanged();
        }

        if (var1 == GameOptions__Option.SENSITIVITY) {
            this.mouseSensitivity = var2;
        }

        if (var1 == GameOptions__Option.FOV) {
            this.fov = var2;
        }

        if (var1 == GameOptions__Option.GAMMA) {
            this.gamma = var2;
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
    }

    public void set(GameOptions__Option var1, int var2) {
        if (var1 == GameOptions__Option.INVERT_MOUSE) {
            this.invertMouseY = !this.invertMouseY;
        }

        if (var1 == GameOptions__Option.RENDER_DISTANCE) {
            this.viewDistance = this.viewDistance + var2 & 3;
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
            this.renderClouds = !this.renderClouds;
        }

        if (var1 == GameOptions__Option.ADVANCED_OPENGL) {
            this.advancedOpengl = !this.advancedOpengl;
            this.minecraft.worldRenderer.reload();
        }

        if (var1 == GameOptions__Option.ANAGLYPH) {
            this.anaglyph = !this.anaglyph;
            this.minecraft.getTextureManager().reload(this.minecraft.texturePacks.getSelected());
        }

        if (var1 == GameOptions__Option.FRAMERATE_LIMIT) {
            this.fpsLimit = (this.fpsLimit + var2 + 3) % 3;
        }

        if (var1 == GameOptions__Option.DIFFICULTY) {
            this.difficulty = this.difficulty + var2 & 3;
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
            this.chatVisibility = (this.chatVisibility + var2) % 3;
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

        if (var1 == GameOptions__Option.USE_SERVER_TEXTURES) {
            this.serverTextures = !this.serverTextures;
        }

        if (var1 == GameOptions__Option.SNOOPER_ENABLED) {
            this.snooperEnabled = !this.snooperEnabled;
        }

        if (var1 == GameOptions__Option.SHOW_CAPE) {
            this.showCape = !this.showCape;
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

        this.save();
    }

    public float getFloat(GameOptions__Option var1) {
        if (var1 == GameOptions__Option.FOV) {
            return this.fov;
        } else if (var1 == GameOptions__Option.GAMMA) {
            return this.gamma;
        } else if (var1 == GameOptions__Option.MUSIC) {
            return this.musicVolume;
        } else if (var1 == GameOptions__Option.SOUND) {
            return this.soundVolume;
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
        } else {
            return var1 == GameOptions__Option.CHAT_WIDTH ? this.chatWidth : 0.0F;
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
            case ADVANCED_OPENGL:
                return this.advancedOpengl;
            case RENDER_CLOUDS:
                return this.renderClouds;
            case CHAT_COLOR:
                return this.chatColors;
            case CHAT_LINKS:
                return this.chatLinks;
            case CHAT_LINKS_PROMPT:
                return this.chatLinksPrompt;
            case USE_SERVER_TEXTURES:
                return this.serverTextures;
            case SNOOPER_ENABLED:
                return this.snooperEnabled;
            case USE_FULLSCREEN:
                return this.fullscreen;
            case ENABLE_VSYNC:
                return this.vsync;
            case SHOW_CAPE:
                return this.showCape;
            case TOUCHSCREEN:
                return this.touchscreen;
            default:
                return false;
        }
    }

    private static String translateIntegerValue(String[] var0, int var1) {
        if (var1 < 0 || var1 >= var0.length) {
            var1 = 0;
        }

        Language var2 = Language.getInstance();
        return var2.translate(var0[var1]);
    }

    public String getAsString(GameOptions__Option var1) {
        Language var2 = Language.getInstance();
        String var3 = var2.translate(var1.getName()) + ": ";
        if (var1.isFloat()) {
            float var5 = this.getFloat(var1);
            if (var1 == GameOptions__Option.SENSITIVITY) {
                if (var5 == 0.0F) {
                    return var3 + var2.translate("options.sensitivity.min");
                } else {
                    return var5 == 1.0F ? var3 + var2.translate("options.sensitivity.max") : var3 + (int)(var5 * 200.0F) + "%";
                }
            } else if (var1 == GameOptions__Option.FOV) {
                if (var5 == 0.0F) {
                    return var3 + var2.translate("options.fov.min");
                } else {
                    return var5 == 1.0F ? var3 + var2.translate("options.fov.max") : var3 + (int)(70.0F + var5 * 40.0F);
                }
            } else if (var1 == GameOptions__Option.GAMMA) {
                if (var5 == 0.0F) {
                    return var3 + var2.translate("options.gamma.min");
                } else {
                    return var5 == 1.0F ? var3 + var2.translate("options.gamma.max") : var3 + "+" + (int)(var5 * 100.0F) + "%";
                }
            } else if (var1 == GameOptions__Option.CHAT_OPACITY) {
                return var3 + (int)(var5 * 90.0F + 10.0F) + "%";
            } else if (var1 == GameOptions__Option.CHAT_HEIGHT_UNFOCUSED) {
                return var3 + ChatGui.getHeight(var5) + "px";
            } else if (var1 == GameOptions__Option.CHAT_HEIGHT_FOCUSED) {
                return var3 + ChatGui.getHeight(var5) + "px";
            } else if (var1 == GameOptions__Option.CHAT_WIDTH) {
                return var3 + ChatGui.getWidth(var5) + "px";
            } else {
                return var5 == 0.0F ? var3 + var2.translate("options.off") : var3 + (int)(var5 * 100.0F) + "%";
            }
        } else if (var1.isBoolean()) {
            boolean var4 = this.getBoolean(var1);
            return var4 ? var3 + var2.translate("options.on") : var3 + var2.translate("options.off");
        } else if (var1 == GameOptions__Option.RENDER_DISTANCE) {
            return var3 + translateIntegerValue(RENDER_DISTANCE_SETTINGS, this.viewDistance);
        } else if (var1 == GameOptions__Option.DIFFICULTY) {
            return var3 + translateIntegerValue(DIFFICULTY_SETTINGS, this.difficulty);
        } else if (var1 == GameOptions__Option.GUI_SCALE) {
            return var3 + translateIntegerValue(GUI_SCALE_SETTINGS, this.guiScale);
        } else if (var1 == GameOptions__Option.CHAT_VISIBILITY) {
            return var3 + translateIntegerValue(CHAT_VISIBILITY_SETTINGS, this.chatVisibility);
        } else if (var1 == GameOptions__Option.PARTICLES) {
            return var3 + translateIntegerValue(PARTICLE_SETTINGS, this.particles);
        } else if (var1 == GameOptions__Option.FRAMERATE_LIMIT) {
            return var3 + translateIntegerValue(FPS_LIMIT_SETTINGS, this.fpsLimit);
        } else if (var1 == GameOptions__Option.AMBIENT_OCCLUSION) {
            return var3 + translateIntegerValue(AMBIENT_OCCLUSION_SETTINGS, this.ambientOcclusion);
        } else if (var1 == GameOptions__Option.GRAPHICS) {
            return this.fancyGraphics ? var3 + var2.translate("options.graphics.fancy") : var3 + var2.translate("options.graphics.fast");
        } else {
            return var3;
        }
    }

    public void load() {
        try {
            if (!this.file.exists()) {
                return;
            }

            BufferedReader var1 = new BufferedReader(new FileReader(this.file));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                try {
                    String[] var3 = var2.split(":");
                    if (var3[0].equals("music")) {
                        this.musicVolume = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("sound")) {
                        this.soundVolume = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("mouseSensitivity")) {
                        this.mouseSensitivity = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("fov")) {
                        this.fov = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("gamma")) {
                        this.gamma = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("invertYMouse")) {
                        this.invertMouseY = var3[1].equals("true");
                    }

                    if (var3[0].equals("viewDistance")) {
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

                    if (var3[0].equals("advancedOpengl")) {
                        this.advancedOpengl = var3[1].equals("true");
                    }

                    if (var3[0].equals("fpsLimit")) {
                        this.fpsLimit = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("difficulty")) {
                        this.difficulty = Integer.parseInt(var3[1]);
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

                    if (var3[0].equals("clouds")) {
                        this.renderClouds = var3[1].equals("true");
                    }

                    if (var3[0].equals("skin")) {
                        this.skin = var3[1];
                    }

                    if (var3[0].equals("lastServer") && var3.length >= 2) {
                        this.lastServer = var3[1];
                    }

                    if (var3[0].equals("lang") && var3.length >= 2) {
                        this.language = var3[1];
                    }

                    if (var3[0].equals("chatVisibility")) {
                        this.chatVisibility = Integer.parseInt(var3[1]);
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

                    if (var3[0].equals("serverTextures")) {
                        this.serverTextures = var3[1].equals("true");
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

                    if (var3[0].equals("hideServerAddress")) {
                        this.hideServerAddress = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("pauseOnLostFocus")) {
                        this.pauseOnUnfocus = var3[1].equals("true");
                    }

                    if (var3[0].equals("showCape")) {
                        this.showCape = var3[1].equals("true");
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

                    for (int var4 = 0; var4 < this.keyBindings.length; var4++) {
                        if (var3[0].equals("key_" + this.keyBindings[var4].name)) {
                            this.keyBindings[var4].keyCode = Integer.parseInt(var3[1]);
                        }
                    }
                } catch (Exception var5) {
                    this.minecraft.getLogger().warning("Skipping bad option: " + var2);
                }
            }

            KeyBinding.resetMapping();
            var1.close();
        } catch (Exception var6) {
            this.minecraft.getLogger().warning("Failed to load options");
            var6.printStackTrace();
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
            var1.println("music:" + this.musicVolume);
            var1.println("sound:" + this.soundVolume);
            var1.println("invertYMouse:" + this.invertMouseY);
            var1.println("mouseSensitivity:" + this.mouseSensitivity);
            var1.println("fov:" + this.fov);
            var1.println("gamma:" + this.gamma);
            var1.println("viewDistance:" + this.viewDistance);
            var1.println("guiScale:" + this.guiScale);
            var1.println("particles:" + this.particles);
            var1.println("bobView:" + this.viewBobbing);
            var1.println("anaglyph3d:" + this.anaglyph);
            var1.println("advancedOpengl:" + this.advancedOpengl);
            var1.println("fpsLimit:" + this.fpsLimit);
            var1.println("difficulty:" + this.difficulty);
            var1.println("fancyGraphics:" + this.fancyGraphics);
            var1.println("ao:" + this.ambientOcclusion);
            var1.println("clouds:" + this.renderClouds);
            var1.println("skin:" + this.skin);
            var1.println("lastServer:" + this.lastServer);
            var1.println("lang:" + this.language);
            var1.println("chatVisibility:" + this.chatVisibility);
            var1.println("chatColors:" + this.chatColors);
            var1.println("chatLinks:" + this.chatLinks);
            var1.println("chatLinksPrompt:" + this.chatLinksPrompt);
            var1.println("chatOpacity:" + this.chatOpacity);
            var1.println("serverTextures:" + this.serverTextures);
            var1.println("snooperEnabled:" + this.snooperEnabled);
            var1.println("fullscreen:" + this.fullscreen);
            var1.println("enableVsync:" + this.vsync);
            var1.println("hideServerAddress:" + this.hideServerAddress);
            var1.println("advancedItemTooltips:" + this.advancedItemTooltips);
            var1.println("pauseOnLostFocus:" + this.pauseOnUnfocus);
            var1.println("showCape:" + this.showCape);
            var1.println("touchscreen:" + this.touchscreen);
            var1.println("overrideWidth:" + this.overrideWidth);
            var1.println("overrideHeight:" + this.overrideHeight);
            var1.println("heldItemTooltips:" + this.itemInHandTooltips);
            var1.println("chatHeightFocused:" + this.focusedChatHeight);
            var1.println("chatHeightUnfocused:" + this.unfocusedChatHeight);
            var1.println("chatScale:" + this.chatScale);
            var1.println("chatWidth:" + this.chatWidth);

            for (int var2 = 0; var2 < this.keyBindings.length; var2++) {
                var1.println("key_" + this.keyBindings[var2].name + ":" + this.keyBindings[var2].keyCode);
            }

            var1.close();
        } catch (Exception var3) {
            this.minecraft.getLogger().warning("Failed to save options");
            var3.printStackTrace();
        }

        this.syncClientSettings();
    }

    public void syncClientSettings() {
        if (this.minecraft.player != null) {
            this.minecraft
                .player
                .networkHandler
                .sendPacket(new ClientSettingsPacket(this.language, this.viewDistance, this.chatVisibility, this.chatColors, this.difficulty, this.showCape));
        }
    }

    public boolean renderClouds() {
        return this.viewDistance < 2 && this.renderClouds;
    }
}

