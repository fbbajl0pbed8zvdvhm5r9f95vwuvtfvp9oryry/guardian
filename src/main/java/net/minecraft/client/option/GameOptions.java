package net.minecraft.client.option;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.class_651;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class GameOptions {
    private static final String[] RENDER_DISTANCE = new String[]{
        "options.renderDistance.far", "options.renderDistance.normal", "options.renderDistance.short", "options.renderDistance.tiny"
    };
    private static final String[] DIFFICULTY = new String[]{
        "options.difficulty.peaceful", "options.difficulty.easy", "options.difficulty.normal", "options.difficulty.hard"
    };
    private static final String[] GUI_SCALE = new String[]{
        "options.guiScale.auto", "options.guiScale.small", "options.guiScale.normal", "options.guiScale.large"
    };
    private static final String[] CHAT_VISIBILITY = new String[]{
        "options.chat.visibility.full", "options.chat.visibility.system", "options.chat.visibility.hidden"
    };
    private static final String[] PARTICLES = new String[]{"options.particles.all", "options.particles.decreased", "options.particles.minimal"};
    private static final String[] STREAM_CHAT_USERFILTER = new String[]{"performance.max", "performance.balanced", "performance.powersaver"};
    private static final String[] AMBIENT_OCCLUSION = new String[]{"options.ao.off", "options.ao.min", "options.ao.max"};
    public float musicVolume = 1.0F;
    public float soundVolume = 1.0F;
    public float sensitivity = 0.5F;
    public boolean invertYMouse;
    public int renderDistance;
    public boolean bobView = true;
    public boolean anaglyph3d;
    public boolean advancedOpengl;
    public int maxFramerate = 1;
    public boolean fancyGraphics = true;
    public int ao = 2;
    public boolean renderClouds = true;
    public String currentTexturePackName = "Default";
    public int chatVisibility;
    public boolean chatColor = true;
    public boolean chatLink = true;
    public boolean chatLinkPrompt = true;
    public float chatOpacity = 1.0F;
    public boolean useServerTextures = true;
    public boolean snopperEnabled = true;
    public boolean fullscreen;
    public boolean vsync = true;
    public boolean hideServerAddress;
    public boolean advancedItemTooltips;
    public boolean pauseOnLostFocus = true;
    public boolean field_5053 = true;
    public boolean touchscreen;
    public int overrideWidth;
    public int overrideHeight;
    public boolean heldItemTooltips = true;
    public float chatScale = 1.0F;
    public float chatWidth = 1.0F;
    public float chatHeightUnfocused = 0.44366196F;
    public float chatHeightFocused = 1.0F;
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
    public KeyBinding[] allKeys = new KeyBinding[]{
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
    protected MinecraftClient client;
    private File optionsFile;
    public int difficultyLevel = 2;
    public boolean hudHidden;
    public int perspective;
    public boolean debugEnabled;
    public boolean debugProfilerEnabled;
    public String lastServer = "";
    public boolean field_953;
    public boolean smoothCameraEnabled;
    public boolean field_955;
    public float field_956 = 1.0F;
    public float field_957 = 1.0F;
    public float fov;
    public float gamma;
    public int guiScale;
    public int particle;
    public String language = "en_US";

    public GameOptions(MinecraftClient var1, File var2) {
        this.client = var1;
        this.optionsFile = new File(var2, "options.txt");
        this.load();
    }

    public GameOptions() {
    }

    public String getLanguageFromId(int var1) {
        return I18n.method_5933(this.allKeys[var1].translationKey);
    }

    public String method_874(int var1) {
        int var2 = this.allKeys[var1].code;
        return getFormattedNameForKeyCode(var2);
    }

    public static String getFormattedNameForKeyCode(int var0) {
        return var0 < 0 ? I18n.translate("key.mouseButton", var0 + 101) : Keyboard.getKeyName(var0);
    }

    public static boolean isPressed(KeyBinding var0) {
        return var0.code < 0 ? Mouse.isButtonDown(var0.code + 100) : Keyboard.isKeyDown(var0.code);
    }

    public void method_867(int var1, int var2) {
        this.allKeys[var1].code = var2;
        this.save();
    }

    public void setOption(GameOption var1, float var2) {
        if (var1 == GameOption.MUSIC) {
            this.musicVolume = var2;
            this.client.field_3759.updateMusicVolume();
        }

        if (var1 == GameOption.SOUND) {
            this.soundVolume = var2;
            this.client.field_3759.updateMusicVolume();
        }

        if (var1 == GameOption.SENSITIVITY) {
            this.sensitivity = var2;
        }

        if (var1 == GameOption.FOV) {
            this.fov = var2;
        }

        if (var1 == GameOption.GAMMA) {
            this.gamma = var2;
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
    }

    public void setOption(GameOption var1, int var2) {
        if (var1 == GameOption.INVERT_MOUSE) {
            this.invertYMouse = !this.invertYMouse;
        }

        if (var1 == GameOption.RENDER_DISTANCE) {
            this.renderDistance = this.renderDistance + var2 & 3;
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
            this.renderClouds = !this.renderClouds;
        }

        if (var1 == GameOption.ADVANCED_OPENGL) {
            this.advancedOpengl = !this.advancedOpengl;
            this.client.worldRenderer.reload();
        }

        if (var1 == GameOption.ANAGLYPH) {
            this.anaglyph3d = !this.anaglyph3d;
            this.client.reloadResources();
        }

        if (var1 == GameOption.FRAMERATE_LIMIT) {
            this.maxFramerate = (this.maxFramerate + var2 + 3) % 3;
        }

        if (var1 == GameOption.DIFFICULTY) {
            this.difficultyLevel = this.difficultyLevel + var2 & 3;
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
            this.chatVisibility = (this.chatVisibility + var2) % 3;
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

        if (var1 == GameOption.USE_SERVER_TEXTURES) {
            this.useServerTextures = !this.useServerTextures;
        }

        if (var1 == GameOption.SNOOPER_ENABLED) {
            this.snopperEnabled = !this.snopperEnabled;
        }

        if (var1 == GameOption.SHOW_CAPE) {
            this.field_5053 = !this.field_5053;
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

        this.save();
    }

    public float getFLoatOption(GameOption var1) {
        if (var1 == GameOption.FOV) {
            return this.fov;
        } else if (var1 == GameOption.GAMMA) {
            return this.gamma;
        } else if (var1 == GameOption.MUSIC) {
            return this.musicVolume;
        } else if (var1 == GameOption.SOUND) {
            return this.soundVolume;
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
        } else {
            return var1 == GameOption.CHAT_WIDTH ? this.chatWidth : 0.0F;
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
            case ADVANCED_OPENGL:
                return this.advancedOpengl;
            case RENDER_CLOUDS:
                return this.renderClouds;
            case CHAT_COLOR:
                return this.chatColor;
            case CHAT_LINKS:
                return this.chatLink;
            case CHAT_LINKS_PROMPT:
                return this.chatLinkPrompt;
            case USE_SERVER_TEXTURES:
                return this.useServerTextures;
            case SNOOPER_ENABLED:
                return this.snopperEnabled;
            case USE_FULLSCREEN:
                return this.fullscreen;
            case ENABLE_VSYNC:
                return this.vsync;
            case SHOW_CAPE:
                return this.field_5053;
            case TOUCHSCREEN:
                return this.touchscreen;
            default:
                return false;
        }
    }

    private static String translateArrayElement(String[] var0, int var1) {
        if (var1 < 0 || var1 >= var0.length) {
            var1 = 0;
        }

        return I18n.method_5933(var0[var1]);
    }

    public String getStringOption(GameOption var1) {
        String var2 = I18n.method_5933(var1.getTranslationKey()) + ": ";
        if (var1.method_879()) {
            float var5 = this.getFLoatOption(var1);
            if (var1 == GameOption.SENSITIVITY) {
                if (var5 == 0.0F) {
                    return var2 + I18n.method_5933("options.sensitivity.min");
                } else {
                    return var5 == 1.0F ? var2 + I18n.method_5933("options.sensitivity.max") : var2 + (int)(var5 * 200.0F) + "%";
                }
            } else if (var1 == GameOption.FOV) {
                if (var5 == 0.0F) {
                    return var2 + I18n.method_5933("options.fov.min");
                } else {
                    return var5 == 1.0F ? var2 + I18n.method_5933("options.fov.max") : var2 + (int)(70.0F + var5 * 40.0F);
                }
            } else if (var1 == GameOption.GAMMA) {
                if (var5 == 0.0F) {
                    return var2 + I18n.method_5933("options.gamma.min");
                } else {
                    return var5 == 1.0F ? var2 + I18n.method_5933("options.gamma.max") : var2 + "+" + (int)(var5 * 100.0F) + "%";
                }
            } else if (var1 == GameOption.CHAT_OPACITY) {
                return var2 + (int)(var5 * 90.0F + 10.0F) + "%";
            } else if (var1 == GameOption.CHAT_HEIGHT_UNFOCUSED) {
                return var2 + ChatHud.getHeight(var5) + "px";
            } else if (var1 == GameOption.CHAT_HEIGHT_FOCUSED) {
                return var2 + ChatHud.getHeight(var5) + "px";
            } else if (var1 == GameOption.CHAT_WIDTH) {
                return var2 + ChatHud.getWidth(var5) + "px";
            } else {
                return var5 == 0.0F ? var2 + I18n.method_5933("options.off") : var2 + (int)(var5 * 100.0F) + "%";
            }
        } else {
            if (var1.method_881()) {
                boolean var4 = this.gteIntOption(var1);
                return var4 ? var2 + I18n.method_5933("options.on") : var2 + I18n.method_5933("options.off");
            }

            if (var1 == GameOption.RENDER_DISTANCE) {
                return var2 + translateArrayElement(RENDER_DISTANCE, this.renderDistance);
            }

            if (var1 == GameOption.DIFFICULTY) {
                return var2 + translateArrayElement(DIFFICULTY, this.difficultyLevel);
            }

            if (var1 == GameOption.GUI_SCALE) {
                return var2 + translateArrayElement(GUI_SCALE, this.guiScale);
            }

            if (var1 == GameOption.CHAT_VISIBILITY) {
                return var2 + translateArrayElement(CHAT_VISIBILITY, this.chatVisibility);
            }

            if (var1 == GameOption.PARTICLES) {
                return var2 + translateArrayElement(PARTICLES, this.particle);
            }

            if (var1 == GameOption.FRAMERATE_LIMIT) {
                return var2 + translateArrayElement(STREAM_CHAT_USERFILTER, this.maxFramerate);
            }

            if (var1 == GameOption.AMBIENT_OCCLUSION) {
                return var2 + translateArrayElement(AMBIENT_OCCLUSION, this.ao);
            }

            if (var1 == GameOption.GRAPHICS) {
                if (this.fancyGraphics) {
                    return var2 + I18n.method_5933("options.graphics.fancy");
                }

                String var3 = "options.graphics.fast";
                return var2 + I18n.method_5933("options.graphics.fast");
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
                        this.sensitivity = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("fov")) {
                        this.fov = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("gamma")) {
                        this.gamma = this.parseFloat(var3[1]);
                    }

                    if (var3[0].equals("invertYMouse")) {
                        this.invertYMouse = var3[1].equals("true");
                    }

                    if (var3[0].equals("viewDistance")) {
                        this.renderDistance = Integer.parseInt(var3[1]);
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

                    if (var3[0].equals("advancedOpengl")) {
                        this.advancedOpengl = var3[1].equals("true");
                    }

                    if (var3[0].equals("fpsLimit")) {
                        this.maxFramerate = Integer.parseInt(var3[1]);
                    }

                    if (var3[0].equals("difficulty")) {
                        this.difficultyLevel = Integer.parseInt(var3[1]);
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

                    if (var3[0].equals("clouds")) {
                        this.renderClouds = var3[1].equals("true");
                    }

                    if (var3[0].equals("skin")) {
                        this.currentTexturePackName = var3[1];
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

                    if (var3[0].equals("serverTextures")) {
                        this.useServerTextures = var3[1].equals("true");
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

                    if (var3[0].equals("hideServerAddress")) {
                        this.hideServerAddress = var3[1].equals("true");
                    }

                    if (var3[0].equals("advancedItemTooltips")) {
                        this.advancedItemTooltips = var3[1].equals("true");
                    }

                    if (var3[0].equals("pauseOnLostFocus")) {
                        this.pauseOnLostFocus = var3[1].equals("true");
                    }

                    if (var3[0].equals("showCape")) {
                        this.field_5053 = var3[1].equals("true");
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

                    for (int var4 = 0; var4 < this.allKeys.length; var4++) {
                        if (var3[0].equals("key_" + this.allKeys[var4].translationKey)) {
                            this.allKeys[var4].code = Integer.parseInt(var3[1]);
                        }
                    }
                } catch (Exception var5) {
                    this.client.getLogManager().warn("Skipping bad option: " + var2);
                }
            }

            KeyBinding.updateKeysByCode();
            var1.close();
        } catch (Exception var6) {
            this.client.getLogManager().warn("Failed to load options");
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
            PrintWriter var1 = new PrintWriter(new FileWriter(this.optionsFile));
            var1.println("music:" + this.musicVolume);
            var1.println("sound:" + this.soundVolume);
            var1.println("invertYMouse:" + this.invertYMouse);
            var1.println("mouseSensitivity:" + this.sensitivity);
            var1.println("fov:" + this.fov);
            var1.println("gamma:" + this.gamma);
            var1.println("viewDistance:" + this.renderDistance);
            var1.println("guiScale:" + this.guiScale);
            var1.println("particles:" + this.particle);
            var1.println("bobView:" + this.bobView);
            var1.println("anaglyph3d:" + this.anaglyph3d);
            var1.println("advancedOpengl:" + this.advancedOpengl);
            var1.println("fpsLimit:" + this.maxFramerate);
            var1.println("difficulty:" + this.difficultyLevel);
            var1.println("fancyGraphics:" + this.fancyGraphics);
            var1.println("ao:" + this.ao);
            var1.println("clouds:" + this.renderClouds);
            var1.println("skin:" + this.currentTexturePackName);
            var1.println("lastServer:" + this.lastServer);
            var1.println("lang:" + this.language);
            var1.println("chatVisibility:" + this.chatVisibility);
            var1.println("chatColors:" + this.chatColor);
            var1.println("chatLinks:" + this.chatLink);
            var1.println("chatLinksPrompt:" + this.chatLinkPrompt);
            var1.println("chatOpacity:" + this.chatOpacity);
            var1.println("serverTextures:" + this.useServerTextures);
            var1.println("snooperEnabled:" + this.snopperEnabled);
            var1.println("fullscreen:" + this.fullscreen);
            var1.println("enableVsync:" + this.vsync);
            var1.println("hideServerAddress:" + this.hideServerAddress);
            var1.println("advancedItemTooltips:" + this.advancedItemTooltips);
            var1.println("pauseOnLostFocus:" + this.pauseOnLostFocus);
            var1.println("showCape:" + this.field_5053);
            var1.println("touchscreen:" + this.touchscreen);
            var1.println("overrideWidth:" + this.overrideWidth);
            var1.println("overrideHeight:" + this.overrideHeight);
            var1.println("heldItemTooltips:" + this.heldItemTooltips);
            var1.println("chatHeightFocused:" + this.chatHeightFocused);
            var1.println("chatHeightUnfocused:" + this.chatHeightUnfocused);
            var1.println("chatScale:" + this.chatScale);
            var1.println("chatWidth:" + this.chatWidth);

            for (int var2 = 0; var2 < this.allKeys.length; var2++) {
                var1.println("key_" + this.allKeys[var2].translationKey + ":" + this.allKeys[var2].code);
            }

            var1.close();
        } catch (Exception var3) {
            this.client.getLogManager().warn("Failed to save options");
            var3.printStackTrace();
        }

        this.onPlayerModelPartChange();
    }

    public void onPlayerModelPartChange() {
        if (this.client.field_3805 != null) {
            this.client
                .field_3805
                .field_1667
                .sendPacket(new class_651(this.language, this.renderDistance, this.chatVisibility, this.chatColor, this.difficultyLevel, this.field_5053));
        }
    }

    public boolean method_876() {
        return this.renderDistance < 2 && this.renderClouds;
    }
}

