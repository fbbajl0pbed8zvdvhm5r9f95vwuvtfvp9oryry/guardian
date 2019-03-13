package net.minecraft.client.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.ChatVisibility;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class Option {
    public static final DoubleOption BIOME_BLEND_RADIUS = new DoubleOption(
        "options.biomeBlendRadius", 0.0, 7.0, 1.0F, gameOptions -> (double)gameOptions.biomeBlendRadius, (gameOptions, double_) -> {
            gameOptions.biomeBlendRadius = MathHelper.clamp((int)double_.doubleValue(), 0, 7);
            Minecraft.getInstance().worldRenderer.reload();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            if (d == 0.0) {
                return string + I18n.translate("options.off");
            }

            int i = (int)d * 2 + 1;
            return string + i + "x" + i;
        }
    );
    public static final DoubleOption CHAT_HEIGHT_FOCUSED = new DoubleOption(
        "options.chat.height.focused", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.focusedChatHeight, (gameOptions, double_) -> {
            gameOptions.focusedChatHeight = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            return doubleOption.getDisplayPrefix() + ChatGui.getHeight(d) + "px";
        }
    );
    public static final DoubleOption CHAT_HEIGHT_UNFOCUSED = new DoubleOption(
        "options.chat.height.unfocused", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.unfocusedChatHeight, (gameOptions, double_) -> {
            gameOptions.unfocusedChatHeight = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            return doubleOption.getDisplayPrefix() + ChatGui.getHeight(d) + "px";
        }
    );
    public static final DoubleOption CHAT_OPACITY = new DoubleOption(
        "options.chat.opacity", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.anaglyph, (gameOptions, double_) -> {
            gameOptions.anaglyph = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            return doubleOption.getDisplayPrefix() + (int)(d * 90.0 + 10.0) + "%";
        }
    );
    public static final DoubleOption CHAT_SCALE = new DoubleOption(
        "options.chat.scale", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.chatScale, (gameOptions, double_) -> {
            gameOptions.chatScale = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            String string = doubleOption.getDisplayPrefix();
            return d == 0.0 ? string + I18n.translate("options.off") : string + (int)(d * 100.0) + "%";
        }
    );
    public static final DoubleOption CHAT_WIDTH = new DoubleOption(
        "options.chat.width", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.chatWidth, (gameOptions, double_) -> {
            gameOptions.chatWidth = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            return doubleOption.getDisplayPrefix() + ChatGui.getWidth(d) + "px";
        }
    );
    public static final DoubleOption FOV = new DoubleOption(
        "options.fov", 30.0, 110.0, 1.0F, gameOptions -> gameOptions.fov, (gameOptions, double_) -> gameOptions.fov = double_, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            if (d == 70.0) {
                return string + I18n.translate("options.fov.min");
            } else {
                return d == doubleOption.getMaxValue() ? string + I18n.translate("options.fov.max") : string + (int)d;
            }
        }
    );
    public static final DoubleOption FRANERATE_LIMIT = new DoubleOption(
        "options.framerateLimit", 10.0, 260.0, 10.0F, gameOptions -> (double)gameOptions.fpsLimit, (gameOptions, double_) -> {
            gameOptions.fpsLimit = (int)double_.doubleValue();
            Minecraft.getInstance().window.setMaxFps(gameOptions.fpsLimit);
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            return d == doubleOption.getMaxValue()
                ? string + I18n.translate("options.framerateLimit.max")
                : string + I18n.translate("options.framerate", (int)d);
        }
    );
    public static final DoubleOption f_16117511 = new DoubleOption(
        "options.fullscreen.resolution",
        0.0,
        0.0,
        1.0F,
        gameOptions -> (double)Minecraft.getInstance().window.getPreferredFullscreenVideoModeIndex(),
        (gameOptions, double_) -> Minecraft.getInstance().window.setPreferredFullscreenVideoMode((int)double_.doubleValue()),
        (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            return d == 0.0 ? string + I18n.translate("options.fullscreen.current") : string + Minecraft.getInstance().window.saveVideoMode((int)d - 1);
        }
    );
    public static final DoubleOption GAMMA = new DoubleOption(
        "options.gamma",
        0.0,
        1.0,
        0.0F,
        gameOptions -> gameOptions.gamma,
        (gameOptions, double_) -> gameOptions.gamma = double_,
        (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            String string = doubleOption.getDisplayPrefix();
            if (d == 0.0) {
                return string + I18n.translate("options.gamma.min");
            } else {
                return d == 1.0 ? string + I18n.translate("options.gamma.max") : string + "+" + (int)(d * 100.0) + "%";
            }
        }
    );
    public static final DoubleOption MIPMAP_LEVELS = new DoubleOption(
        "options.mipmapLevels", 0.0, 4.0, 1.0F, gameOptions -> (double)gameOptions.mipmapLevels, (gameOptions, double_) -> {
            int i = gameOptions.mipmapLevels;
            gameOptions.mipmapLevels = (int)double_.doubleValue();
            if (i != double_) {
                Minecraft minecraft = Minecraft.getInstance();
                minecraft.getBlocksAtlas().setMaxMipLevel(gameOptions.mipmapLevels);
                minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                minecraft.getBlocksAtlas().setFilter(false, gameOptions.mipmapLevels > 0);
                minecraft.reloadResourcesAsync();
            }
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            String string = doubleOption.getDisplayPrefix();
            return d == 0.0 ? string + I18n.translate("options.off") : string + (int)d;
        }
    );
    public static final DoubleOption MOUSE_WHEEL_SENSITIVITY = new DoubleOption(
        "options.mouseWheelSensitivity",
        1.0,
        10.0,
        0.5F,
        gameOptions -> gameOptions.discreteMouseScroll,
        (gameOptions, double_) -> gameOptions.discreteMouseScroll = double_,
        (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            String string = doubleOption.getDisplayPrefix();
            return d == 1.0 ? string + I18n.translate("options.mouseWheelSensitivity.default") : string + "+" + (int)d + "." + (int)(d * 10.0) % 10;
        }
    );
    public static final DoubleOption RENDER_DISTANCE = new DoubleOption(
        "options.renderDistance", 2.0, 16.0, 1.0F, gameOptions -> (double)gameOptions.viewDistance, (gameOptions, double_) -> {
            gameOptions.viewDistance = (int)double_.doubleValue();
            Minecraft.getInstance().worldRenderer.onViewChanged();
        }, (gameOptions, doubleOption) -> {
            double d = doubleOption.m_45739383(gameOptions);
            return doubleOption.getDisplayPrefix() + I18n.translate("options.chunks", (int)d);
        }
    );
    public static final DoubleOption SENSITIVITY = new DoubleOption(
        "options.sensitivity",
        0.0,
        1.0,
        0.0F,
        gameOptions -> gameOptions.mouseSensitivity,
        (gameOptions, double_) -> gameOptions.mouseSensitivity = double_,
        (gameOptions, doubleOption) -> {
            double d = doubleOption.m_33125844(doubleOption.m_45739383(gameOptions));
            String string = doubleOption.getDisplayPrefix();
            if (d == 0.0) {
                return string + I18n.translate("options.sensitivity.min");
            } else {
                return d == 1.0 ? string + I18n.translate("options.sensitivity.max") : string + (int)(d * 200.0) + "%";
            }
        }
    );
    public static final DoubleOption TEXT_BACKGROUND_OPACITY = new DoubleOption(
        "options.accessibility.text_background_opacity", 0.0, 1.0, 0.0F, gameOptions -> gameOptions.f_14851997, (gameOptions, double_) -> {
            gameOptions.f_14851997 = double_;
            Minecraft.getInstance().gui.getChat().reset();
        }, (gameOptions, doubleOption) -> doubleOption.getDisplayPrefix() + (int)(doubleOption.m_33125844(doubleOption.m_45739383(gameOptions)) * 100.0) + "%"
    );
    public static final CycleOption AMBIENT_OCCLUSION = new CycleOption("options.ao", (gameOptions, integer) -> {
        gameOptions.ambientOcclusion = AmbientOcclusionMode.byId(gameOptions.ambientOcclusion.getId() + integer);
        Minecraft.getInstance().worldRenderer.reload();
    }, (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.ambientOcclusion.getKey()));
    public static final CycleOption ATTACK_INDICATOR = new CycleOption(
        "options.attackIndicator",
        (gameOptions, integer) -> gameOptions.attackIndicator = AttackIndicatorMode.byId(gameOptions.attackIndicator.getId() + integer),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.attackIndicator.getKey())
    );
    public static final CycleOption CHAT_VISIBILITY = new CycleOption(
        "options.chat.visibility",
        (gameOptions, integer) -> gameOptions.chatVisibility = ChatVisibility.byId((gameOptions.chatVisibility.getId() + integer) % 3),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.chatVisibility.getKey())
    );
    public static final CycleOption GRAPHICS = new CycleOption(
        "options.graphics",
        (gameOptions, integer) -> {
            gameOptions.fancyGraphics = !gameOptions.fancyGraphics;
            Minecraft.getInstance().worldRenderer.reload();
        },
        (gameOptions, cycleOption) -> gameOptions.fancyGraphics
            ? cycleOption.getDisplayPrefix() + I18n.translate("options.graphics.fancy")
            : cycleOption.getDisplayPrefix() + I18n.translate("options.graphics.fast")
    );
    public static final CycleOption GUI_SCALE = new CycleOption(
        "options.guiScale",
        (gameOptions, integer) -> gameOptions.guiScale = Integer.remainderUnsigned(
            gameOptions.guiScale + integer, Minecraft.getInstance().window.calculateScale(0, Minecraft.getInstance().isUnicode()) + 1
        ),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix()
            + (gameOptions.guiScale == 0 ? I18n.translate("options.guiScale.auto") : gameOptions.guiScale)
    );
    public static final CycleOption MAIN_HAND = new CycleOption(
        "options.mainHand",
        (gameOptions, integer) -> gameOptions.mainArm = gameOptions.mainArm.opposite(),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + gameOptions.mainArm
    );
    public static final CycleOption NARRATOR = new CycleOption(
        "options.narrator",
        (gameOptions, integer) -> {
            if (NarratorChatListener.INSTANCE.isActive()) {
                gameOptions.narrator = NarratorMode.byId(gameOptions.narrator.getId() + integer);
            } else {
                gameOptions.narrator = NarratorMode.OFF;
            }

            NarratorChatListener.INSTANCE.updateStatus(gameOptions.narrator);
        },
        (gameOptions, cycleOption) -> NarratorChatListener.INSTANCE.isActive()
            ? cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.narrator.getKey())
            : cycleOption.getDisplayPrefix() + I18n.translate("options.narrator.notavailable")
    );
    public static final CycleOption PARTICLES = new CycleOption(
        "options.particles",
        (gameOptions, integer) -> gameOptions.particles = ParticleRenderMode.byId(gameOptions.particles.getId() + integer),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.particles.getKey())
    );
    public static final CycleOption RENDER_CLOUDS = new CycleOption(
        "options.renderClouds",
        (gameOptions, integer) -> gameOptions.cloudRenderMode = CloudRenderMode.byId(gameOptions.cloudRenderMode.getId() + integer),
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix() + I18n.translate(gameOptions.cloudRenderMode.getKey())
    );
    public static final CycleOption TEXT_BACKGROUND = new CycleOption(
        "options.accessibility.text_background",
        (gameOptions, integer) -> gameOptions.f_60056753 = !gameOptions.f_60056753,
        (gameOptions, cycleOption) -> cycleOption.getDisplayPrefix()
            + I18n.translate(gameOptions.f_60056753 ? "options.accessibility.text_background.chat" : "options.accessibility.text_background.everywhere")
    );
    public static final BooleanOption AUTO_JUMP = new BooleanOption(
        "options.autoJump", gameOptions -> gameOptions.autoJump, (gameOptions, boolean_) -> gameOptions.autoJump = boolean_
    );
    public static final BooleanOption AUTO_SUGGESTIONS = new BooleanOption(
        "options.autoSuggestCommands", gameOptions -> gameOptions.autoSuggestions, (gameOptions, boolean_) -> gameOptions.autoSuggestions = boolean_
    );
    public static final BooleanOption CHAT_COLOR = new BooleanOption(
        "options.chat.color", gameOptions -> gameOptions.chatColors, (gameOptions, boolean_) -> gameOptions.chatColors = boolean_
    );
    public static final BooleanOption CHAT_LINKS = new BooleanOption(
        "options.chat.links", gameOptions -> gameOptions.chatLinks, (gameOptions, boolean_) -> gameOptions.chatLinks = boolean_
    );
    public static final BooleanOption CHAT_LINKS_PROMPT = new BooleanOption(
        "options.chat.links.prompt", gameOptions -> gameOptions.chatLinksPrompt, (gameOptions, boolean_) -> gameOptions.chatLinksPrompt = boolean_
    );
    public static final BooleanOption ENABLE_VSYNC = new BooleanOption("options.vsync", gameOptions -> gameOptions.vsync, (gameOptions, boolean_) -> {
        gameOptions.vsync = boolean_;
        Minecraft.getInstance().window.setVsync(gameOptions.vsync);
    });
    public static final BooleanOption ENTITY_SHADOWS = new BooleanOption(
        "options.entityShadows", gameOptions -> gameOptions.renderClouds, (gameOptions, boolean_) -> gameOptions.renderClouds = boolean_
    );
    public static final BooleanOption FORCE_UNICODE_FONT = new BooleanOption(
        "options.forceUnicodeFont", gameOptions -> gameOptions.forceUnicodeFont, (gameOptions, boolean_) -> {
            gameOptions.forceUnicodeFont = boolean_;
            Minecraft minecraft = Minecraft.getInstance();
            Minecraft.getInstance().getFontManager().setForceUnicode(gameOptions.forceUnicodeFont, Utils.m_82786589(), minecraft);
        }
    );
    public static final BooleanOption INVERT_MOUSE = new BooleanOption(
        "options.invertMouse", gameOptions -> gameOptions.invertMouseY, (gameOptions, boolean_) -> gameOptions.invertMouseY = boolean_
    );
    public static final BooleanOption REALMS_NOTIFICATIONS = new BooleanOption(
        "options.realmsNotifications", gameOptions -> gameOptions.realmsNotifications, (gameOptions, boolean_) -> gameOptions.realmsNotifications = boolean_
    );
    public static final BooleanOption REDUCED_DEBUG_INFO = new BooleanOption(
        "options.reducedDebugInfo", gameOptions -> gameOptions.reducedDebugInfo, (gameOptions, boolean_) -> gameOptions.reducedDebugInfo = boolean_
    );
    public static final BooleanOption SHOW_SUBTITLES = new BooleanOption(
        "options.showSubtitles", gameOptions -> gameOptions.showSubtitles, (gameOptions, boolean_) -> gameOptions.showSubtitles = boolean_
    );
    public static final BooleanOption SNOOPER_ENABLED = new BooleanOption("options.snooper", gameOptions -> {
        if (gameOptions.snooperEnabled) {
        }

        return false;
    }, (gameOptions, boolean_) -> gameOptions.snooperEnabled = boolean_);
    public static final BooleanOption TOUCHSCREEN = new BooleanOption(
        "options.touchscreen", gameOptions -> gameOptions.touchscreen, (gameOptions, boolean_) -> gameOptions.touchscreen = boolean_
    );
    public static final BooleanOption USE_FULLSCREEN = new BooleanOption(
        "options.fullscreen", gameOptions -> gameOptions.fullscreen, (gameOptions, boolean_) -> {
            gameOptions.fullscreen = boolean_;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.window.isFullscreen() != gameOptions.fullscreen) {
                minecraft.window.toggleFullscreen();
                gameOptions.fullscreen = minecraft.window.isFullscreen();
            }
        }
    );
    public static final BooleanOption VIEW_BOBBING = new BooleanOption(
        "options.viewBobbing", gameOptions -> gameOptions.viewBobbing, (gameOptions, boolean_) -> gameOptions.viewBobbing = boolean_
    );
    private final String prefix;

    public Option(String string) {
        this.prefix = string;
    }

    public abstract ButtonWidget createButton(GameOptions gameOptions, int i, int j, int k);

    public String getDisplayPrefix() {
        return I18n.translate(this.prefix) + ": ";
    }
}

