package net.minecraft.client.option;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public enum GameOption {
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
    MIPMAP_LEVELS("options.mipmapLevels", true, false, 0.0F, 4.0F, 1.0F),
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

    private final boolean field_7685;
    private final boolean field_7686;
    private final String key;
    private final float field_7688;
    private float field_7689;
    private float field_7690;

    public static GameOption method_880(int var0) {
        for (GameOption var4 : values()) {
            if (var4.method_882() == var0) {
                return var4;
            }
        }

        return null;
    }

    GameOption(String var3, boolean var4, boolean var5) {
        this(var3, var4, var5, 0.0F, 1.0F, 0.0F);
    }

    GameOption(String var3, boolean var4, boolean var5, float var6, float var7, float var8) {
        this.key = var3;
        this.field_7685 = var4;
        this.field_7686 = var5;
        this.field_7689 = var6;
        this.field_7690 = var7;
        this.field_7688 = var8;
    }

    public boolean method_879() {
        return this.field_7685;
    }

    public boolean method_881() {
        return this.field_7686;
    }

    public int method_882() {
        return this.ordinal();
    }

    public String getTranslationKey() {
        return this.key;
    }

    public float method_6663() {
        return this.field_7690;
    }

    public void method_6658(float var1) {
        this.field_7690 = var1;
    }

    public float method_6660(float var1) {
        return MathHelper.clamp((this.method_6662(var1) - this.field_7689) / (this.field_7690 - this.field_7689), 0.0F, 1.0F);
    }

    public float method_6661(float var1) {
        return this.method_6662(this.field_7689 + (this.field_7690 - this.field_7689) * MathHelper.clamp(var1, 0.0F, 1.0F));
    }

    public float method_6662(float var1) {
        var1 = this.method_6664(var1);
        return MathHelper.clamp(var1, this.field_7689, this.field_7690);
    }

    protected float method_6664(float var1) {
        if (this.field_7688 > 0.0F) {
            var1 = this.field_7688 * Math.round(var1 / this.field_7688);
        }

        return var1;
    }
}

