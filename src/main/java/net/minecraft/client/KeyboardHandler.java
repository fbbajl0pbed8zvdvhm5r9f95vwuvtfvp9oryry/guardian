package net.minecraft.client;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.render.platform.InputConstants;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;

@Environment(EnvType.CLIENT)
public class KeyboardHandler {
    private final Minecraft minecraft;
    private boolean sendRepeatsToGui;
    private long debugCrashKeyTime = -1L;
    private long debugCrashKeyReportedTime = -1L;
    private long debugCrashKeyReportedCount = -1L;
    private boolean handledDebugKey;

    public KeyboardHandler(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private void sendDebugInfo(String string, Object... objects) {
        this.minecraft
            .gui
            .getChat()
            .addMessage(
                new LiteralText("")
                    .append(new TranslatableText("debug.prefix").setStyle(new Style().setColor(Formatting.YELLOW).setBold(true)))
                    .append(" ")
                    .append(new TranslatableText(string, objects))
            );
    }

    private void sendDebugWarning(String string, Object... objects) {
        this.minecraft
            .gui
            .getChat()
            .addMessage(
                new LiteralText("")
                    .append(new TranslatableText("debug.prefix").setStyle(new Style().setColor(Formatting.RED).setBold(true)))
                    .append(" ")
                    .append(new TranslatableText(string, objects))
            );
    }

    private boolean handleDebugKeys(int i) {
        if (this.debugCrashKeyTime > 0L && this.debugCrashKeyTime < Utils.getTimeMillis() - 100L) {
            return true;
        }

        switch (i) {
            case 65:
                this.minecraft.worldRenderer.reload();
                this.sendDebugInfo("debug.reload_chunks.message");
                return true;
            case 66:
                boolean bl = !this.minecraft.getEntityRenderDispatcher().shouldRenderHitboxes();
                this.minecraft.getEntityRenderDispatcher().setRenderHitboxes(bl);
                this.sendDebugInfo(bl ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
                return true;
            case 67:
                if (this.minecraft.player.hasReducedDebugInfo()) {
                    return false;
                }

                this.sendDebugInfo("debug.copy_location.message");
                this.setClipboard(
                    String.format(
                        Locale.ROOT,
                        "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f",
                        this.minecraft.player.world.dimension.getType().getKey(),
                        this.minecraft.player.x,
                        this.minecraft.player.y,
                        this.minecraft.player.z,
                        this.minecraft.player.yaw,
                        this.minecraft.player.pitch
                    )
                );
                return true;
            case 68:
                if (this.minecraft.gui != null) {
                    this.minecraft.gui.getChat().clear(false);
                }

                return true;
            case 69:
            case 74:
            case 75:
            case 76:
            case 77:
            case 79:
            case 82:
            case 83:
            default:
                return false;
            case 70:
                this.minecraft.options.set(GameOptions.Option.RENDER_DISTANCE, Screen.isShiftDown() ? -1 : 1);
                this.sendDebugInfo("debug.cycle_renderdistance.message", this.minecraft.options.viewDistance);
                return true;
            case 71:
                boolean bl2 = this.minecraft.debugRenderer.toggleRenderChunkBorders();
                this.sendDebugInfo(bl2 ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
                return true;
            case 72:
                this.minecraft.options.advancedItemTooltips = !this.minecraft.options.advancedItemTooltips;
                this.sendDebugInfo(this.minecraft.options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
                this.minecraft.options.save();
                return true;
            case 73:
                if (!this.minecraft.player.hasReducedDebugInfo()) {
                    String string = this.copyCommand(this.minecraft.player.getPermissions() >= 2);
                    if (string != null) {
                        this.setClipboard(string);
                    }
                }

                return true;
            case 78:
                if (this.minecraft.player.getPermissions() < 2) {
                    this.sendDebugInfo("debug.creative_spectator.error");
                } else if (this.minecraft.player.isCreative()) {
                    this.minecraft.player.sendChat("/gamemode spectator");
                } else if (this.minecraft.player.isSpectator()) {
                    this.minecraft.player.sendChat("/gamemode creative");
                }

                return true;
            case 80:
                this.minecraft.options.pauseOnUnfocus = !this.minecraft.options.pauseOnUnfocus;
                this.minecraft.options.save();
                this.sendDebugInfo(this.minecraft.options.pauseOnUnfocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
                return true;
            case 81:
                this.sendDebugInfo("debug.help.message");
                ChatGui chatGui = this.minecraft.gui.getChat();
                chatGui.addMessage(new TranslatableText("debug.reload_chunks.help"));
                chatGui.addMessage(new TranslatableText("debug.show_hitboxes.help"));
                chatGui.addMessage(new TranslatableText("debug.copy_location.help"));
                chatGui.addMessage(new TranslatableText("debug.clear_chat.help"));
                chatGui.addMessage(new TranslatableText("debug.cycle_renderdistance.help"));
                chatGui.addMessage(new TranslatableText("debug.chunk_boundaries.help"));
                chatGui.addMessage(new TranslatableText("debug.advanced_tooltips.help"));
                chatGui.addMessage(new TranslatableText("debug.inspect.help"));
                chatGui.addMessage(new TranslatableText("debug.creative_spectator.help"));
                chatGui.addMessage(new TranslatableText("debug.pause_focus.help"));
                chatGui.addMessage(new TranslatableText("debug.help.help"));
                chatGui.addMessage(new TranslatableText("debug.reload_resourcepacks.help"));
                return true;
            case 84:
                this.sendDebugInfo("debug.reload_resourcepacks.message");
                this.minecraft.reloadResources();
                return true;
        }
    }

    @Nullable
    private String copyCommand(boolean bl) {
        if (this.minecraft.crosshairTarget == null) {
            return null;
        }

        switch (this.minecraft.crosshairTarget.type) {
            case BLOCK:
                BlockPos blockPos = this.minecraft.crosshairTarget.getPos();
                BlockState blockState = this.minecraft.player.world.getBlockState(blockPos);
                NbtCompound nbtCompound = null;
                if (bl) {
                    BlockEntity blockEntity = this.minecraft.player.world.getBlockEntity(blockPos);
                    if (blockEntity != null) {
                        nbtCompound = blockEntity.writeNbt(new NbtCompound());
                        nbtCompound.remove("x");
                        nbtCompound.remove("y");
                        nbtCompound.remove("z");
                        nbtCompound.remove("id");
                    }
                }

                String string = BlockStateParser.serialize(blockState, nbtCompound);
                String string2 = String.format(Locale.ROOT, "/setblock %d %d %d %s", blockPos.getX(), blockPos.getY(), blockPos.getZ(), string);
                this.sendDebugInfo("debug.inspect.block");
                return string2;
            case ENTITY:
                Entity entity = this.minecraft.crosshairTarget.entity;
                if (entity == null) {
                    return null;
                }

                Identifier identifier = EntityType.REGISTRY.getKey(entity.getType());
                String string4;
                if (bl) {
                    NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                    nbtCompound2.remove("UUIDMost");
                    nbtCompound2.remove("UUIDLeast");
                    nbtCompound2.remove("Pos");
                    nbtCompound2.remove("Dimension");
                    String string3 = nbtCompound2.getDisplayText().getString();
                    string4 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f %s", identifier.toString(), entity.x, entity.y, entity.z, string3);
                } else {
                    string4 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f", identifier.toString(), entity.x, entity.y, entity.z);
                }

                this.sendDebugInfo("debug.inspect.entity");
                return string4;
            default:
                return null;
        }
    }

    public void keyPress(long l, int i, int j, int k, int m) {
        if (l == this.minecraft.window.getWindow()) {
            if (this.debugCrashKeyTime > 0L) {
                if (!InputConstants.getKey(67) || !InputConstants.getKey(292)) {
                    this.debugCrashKeyTime = -1L;
                }
            } else if (InputConstants.getKey(67) && InputConstants.getKey(292)) {
                this.handledDebugKey = true;
                this.debugCrashKeyTime = Utils.getTimeMillis();
                this.debugCrashKeyReportedTime = Utils.getTimeMillis();
                this.debugCrashKeyReportedCount = 0L;
            }

            GuiEventListener guiEventListener = this.minecraft.screen;
            if (k == 1
                && (!(this.minecraft.screen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)guiEventListener).time <= Utils.getTimeMillis() - 20L)
                )
             {
                if (this.minecraft.options.fullscreenKey.matches(i, j)) {
                    this.minecraft.window.toggleFullscreen();
                    return;
                }

                if (this.minecraft.options.screenshotKey.matches(i, j)) {
                    if (Screen.isControlDown()) {
                    }

                    this.minecraft
                        .gui
                        .getChat()
                        .addMessage(
                            Screenshot.take(
                                this.minecraft.gameDir, this.minecraft.window.getWidth(), this.minecraft.window.getHeight(), this.minecraft.getRenderTarget()
                            )
                        );
                    return;
                }
            }

            if (guiEventListener != null) {
                boolean[] bls = new boolean[]{false};
                Screen.wrapScreenError(() -> {
                    if (k != 1 && (k != 2 || !this.sendRepeatsToGui)) {
                        if (k == 0) {
                            bls[0] = guiEventListener.keyReleased(i, j, m);
                        }
                    } else {
                        bls[0] = guiEventListener.keyPressed(i, j, m);
                    }
                }, "keyPressed event handler", guiEventListener.getClass().getCanonicalName());
                if (bls[0]) {
                    return;
                }
            }

            if (this.minecraft.screen == null || this.minecraft.screen.passEvents) {
                InputConstants.Key key = InputConstants.getKey(i, j);
                if (k == 0) {
                    KeyBinding.set(key, false);
                    if (i == 292) {
                        if (this.handledDebugKey) {
                            this.handledDebugKey = false;
                        } else {
                            this.minecraft.options.debugEnabled = !this.minecraft.options.debugEnabled;
                            this.minecraft.options.debugProfilerEnabled = this.minecraft.options.debugEnabled && Screen.isShiftDown();
                            this.minecraft.options.debugTpsEnabled = this.minecraft.options.debugEnabled && Screen.isAltDown();
                        }
                    }
                } else {
                    if (i == 66 && Screen.isControlDown()) {
                        this.minecraft.options.set(GameOptions.Option.NARRATOR, 1);
                        if (guiEventListener instanceof ChatOptionsScreen) {
                            ((ChatOptionsScreen)guiEventListener).updateNarratorButtonText();
                        }
                    }

                    if (i == 293 && this.minecraft.gameRenderer != null) {
                        this.minecraft.gameRenderer.disableShader();
                    }

                    boolean bl = false;
                    if (this.minecraft.screen == null) {
                        if (i == 256) {
                            this.minecraft.pauseGame();
                        }

                        bl = InputConstants.getKey(292) && this.handleDebugKeys(i);
                        this.handledDebugKey |= bl;
                        if (i == 290) {
                            this.minecraft.options.hideGui = !this.minecraft.options.hideGui;
                        }
                    }

                    if (bl) {
                        KeyBinding.set(key, false);
                    } else {
                        KeyBinding.set(key, true);
                        KeyBinding.click(key);
                    }

                    if (this.minecraft.options.debugProfilerEnabled) {
                        if (i == 48) {
                            this.minecraft.selectProfilerChartSection(0);
                        }

                        for (int n = 0; n < 9; n++) {
                            if (i == 49 + n) {
                                this.minecraft.selectProfilerChartSection(n + 1);
                            }
                        }
                    }
                }
            }
        }
    }

    private void charTyped(long l, int i, int j) {
        if (l == this.minecraft.window.getWindow()) {
            GuiEventListener guiEventListener = this.minecraft.screen;
            if (guiEventListener != null) {
                if (Character.charCount(i) == 1) {
                    Screen.wrapScreenError(
                        () -> guiEventListener.charTyped((char)i, j), "charTyped event handler", guiEventListener.getClass().getCanonicalName()
                    );
                } else {
                    for (char c : Character.toChars(i)) {
                        Screen.wrapScreenError(
                            () -> guiEventListener.charTyped(c, j), "charTyped event handler", guiEventListener.getClass().getCanonicalName()
                        );
                    }
                }
            }
        }
    }

    public void setSendRepeatsToGui(boolean bl) {
        this.sendRepeatsToGui = bl;
    }

    public void setup(long l) {
        GLFW.glfwSetKeyCallback(l, this::keyPress);
        GLFW.glfwSetCharModsCallback(l, this::charTyped);
    }

    public String getClipboard() {
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback((i, l) -> {
            if (i != 65545) {
                this.minecraft.window.defaultErrorCallback(i, l);
            }
        });
        String string = GLFW.glfwGetClipboardString(this.minecraft.window.getWindow());
        GLFW.glfwSetErrorCallback(gLFWErrorCallback).free();
        return string == null ? "" : string;
    }

    public void setClipboard(String string) {
        GLFW.glfwSetClipboardString(this.minecraft.window.getWindow(), string);
    }

    public void tick() {
        if (this.debugCrashKeyTime > 0L) {
            long l = Utils.getTimeMillis();
            long m = 10000L - (l - this.debugCrashKeyTime);
            long n = l - this.debugCrashKeyReportedTime;
            if (m < 0L) {
                throw new CrashException(new CrashReport("Manually triggered debug crash", new Throwable()));
            }

            if (n >= 1000L) {
                if (this.debugCrashKeyReportedCount == 0L) {
                    this.sendDebugInfo("debug.crash.message");
                } else {
                    this.sendDebugWarning("debug.crash.warning", MathHelper.ceil((float)m / 1000.0F));
                }

                this.debugCrashKeyReportedTime = l;
                this.debugCrashKeyReportedCount++;
            }
        }
    }
}

