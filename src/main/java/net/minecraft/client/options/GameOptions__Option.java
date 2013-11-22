package net.minecraft.client.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum GameOptions__Option {
    INVERT_MOUSE("options.invertMouse", false, true),
    SENSITIVITY("options.sensitivity", true, false),
    FOV("options.fov", true, false),
    GAMMA("options.gamma", true, false),
    SATURATION("options.saturation", true, false),
    RENDER_DISTANCE("options.renderDistance", true, false, 2.0F, 16.0F, 1.0F),
    VIEW_BOBBING("options.viewBobbing", false, true),
    ANAGLYPH("options.anaglyph", false, true),
    ADVANCED_OPENGL("options.advancedOpengl", false, true),
    FRAMERATE_LIMIT("options.framerateLimit", true, false, 10.0F, 260.0F, 10.0F),
    FBO_ENABLE("options.fboEnable", false, true),
    DIFFICULTY("options.difficulty", false, false),
    GRAPHICS("options.graphics", false, false),
    AMBIENT_OCCLUSION("options.ao", false, false),
    GUI_SCALE("options.guiScale", false, false),
    RENDER_CLOUDS("options.renderClouds", false, true),
    PARTICLES("options.particles", false, false),
    CHAT_VISIBILITY("options.chat.visibility", false, false),
    CHAT_COLOR("options.chat.color", false, true),
    CHAT_LINKS("options.chat.links", false, true),
    CHAT_OPACITY("options.chat.opacity", true, false),
    CHAT_LINKS_PROMPT("options.chat.links.prompt", false, true),
    USE_SERVER_TEXTURES("options.serverTextures", false, true),
    SNOOPER_ENABLED("options.snooper", false, true),
    USE_FULLSCREEN("options.fullscreen", false, true),
    ENABLE_VSYNC("options.vsync", false, true),
    SHOW_CAPE("options.showCape", false, true),
    TOUCHSCREEN("options.touchscreen", false, true),
    CHAT_SCALE("options.chat.scale", true, false),
    CHAT_WIDTH("options.chat.width", true, false),
    CHAT_HEIGHT_FOCUSED("options.chat.height.focused", true, false),
    CHAT_HEIGHT_UNFOCUSED("options.chat.height.unfocused", true, false),
    MAPMAP_LEVELS("options.mipmapLevels", true, false, 0.0F, 4.0F, 1.0F),
    ANISOTROPIC_FILTERING("options.anisotropicFiltering", true, false, 1.0F, 16.0F, 0.0F),
    FORCE_UNICODE_FONT("options.forceUnicodeFont", false, true),
    STREAM_BYTES_PER_PIXEL("options.stream.bytesPerPixel", true, false),
    STREAM_VOLUME_MIC("options.stream.micVolumne", true, false),
    STREAM_VOLUME_SYSTEM("options.stream.systemVolume", true, false),
    STREAM_KBPS("options.stream.kbps", true, false),
    STREAM_FPS("options.stream.fps", true, false),
    STREAM_COMPRESSION("options.stream.compression", false, false),
    STREAM_SEND_METADATA("options.stream.sendMetadata", false, true),
    STREAM_CHAT_ENABLED("options.stream.chat.enabled", false, false),
    STREAM_CHAT_USER_FILTER("options.stream.chat.userFilter", false, false),
    STREAM_MIC_TOGGLE_BEHAVIOR("options.stream.micToggleBehavior", false, false);

    private final boolean isFloat;
    private final boolean isBoolean;
    private final String name;
    private final float step;
    private float min;
    private float max;

    public static GameOptions__Option byId(int var0) {
        for (GameOptions__Option var4 : values()) {
            if (var4.getId() == var0) {
                return var4;
            }
        }

        return null;
    }

    GameOptions__Option(String var3, boolean var4, boolean var5) {
        this(var3, var4, var5, 0.0F, 1.0F, 0.0F);
    }

    GameOptions__Option(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
        this.name = var3;
        this.isFloat = var4;
        this.isBoolean = var5;
        this.min = var6;
        this.max = var7;
        this.step = var8;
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

    public float getMax() {
        return this.max;
    }

    public void setMax(float var1) {
        this.max = var1;
    }

    public float normalize(float var1) {
        return MathHelper.clamp((this.clampAndRoundToStepMultiple(var1) - this.min) / (this.max - this.min), 0.0F, 1.0F);
    }

    public float denormalize(float var1) {
        return this.clampAndRoundToStepMultiple(this.min + (this.max - this.min) * MathHelper.clamp(var1, 0.0F, 1.0F));
    }

    public float clampAndRoundToStepMultiple(float var1) {
        var1 = this.roundToStepMultiple(var1);
        return MathHelper.clamp(var1, this.min, this.max);
    }

    protected float roundToStepMultiple(float var1) {
        if (this.step > 0.0F) {
            var1 = this.step * Math.round(var1 / this.step);
        }

        return var1;
    }
}

