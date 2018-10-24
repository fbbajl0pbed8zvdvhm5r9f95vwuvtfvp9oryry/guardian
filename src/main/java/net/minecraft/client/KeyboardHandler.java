package net.minecraft.client;

import java.nio.Buffer;
import java.nio.ByteBuffer;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.dimension.DimensionType;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class KeyboardHandler {
    private final Minecraft minecraft;
    private boolean sendRepeatsToGui;
    private long debugCrashKeyTime = -1L;
    private long debugCrashKeyReportedTime = -1L;
    private long debugCrashKeyReportedCount = -1L;
    private boolean handledDebugKey;
    private final ByteBuffer clipboardBuffer = ByteBuffer.allocateDirect(1024);

    public KeyboardHandler(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private void sendDebugInfo(String string, Object... objects) {
        this.minecraft
            .gui
            .getChat()
            .addMessage(
                new LiteralText("")
                    .append(new TranslatableText("debug.prefix").setFormatting(Formatting.YELLOW, Formatting.BOLD))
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
                    .append(new TranslatableText("debug.prefix").setFormatting(Formatting.RED, Formatting.BOLD))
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
                        DimensionType.getKey(this.minecraft.player.world.dimension.getType()),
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
                    this.copyCommand(this.minecraft.player.hasPermissions(2), !Screen.isShiftDown());
                }

                return true;
            case 78:
                if (!this.minecraft.player.hasPermissions(2)) {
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

    private void copyCommand(boolean bl, boolean bl2) {
        if (this.minecraft.crosshairTarget != null) {
            switch (this.minecraft.crosshairTarget.type) {
                case BLOCK:
                    BlockPos blockPos = this.minecraft.crosshairTarget.getPos();
                    BlockState blockState = this.minecraft.player.world.getBlockState(blockPos);
                    if (bl) {
                        if (bl2) {
                            this.minecraft.player.networkHandler.getDebugQueryHandler().queryBlockEntityNbt(blockPos, nbtCompound -> {
                                this.copySetBlockCommand(blockState, blockPos, nbtCompound);
                                this.sendDebugInfo("debug.inspect.server.block");
                            });
                        } else {
                            BlockEntity blockEntity = this.minecraft.player.world.getBlockEntity(blockPos);
                            NbtCompound nbtCompound = blockEntity != null ? blockEntity.writeNbt(new NbtCompound()) : null;
                            this.copySetBlockCommand(blockState, blockPos, nbtCompound);
                            this.sendDebugInfo("debug.inspect.client.block");
                        }
                    } else {
                        this.copySetBlockCommand(blockState, blockPos, null);
                        this.sendDebugInfo("debug.inspect.client.block");
                    }
                    break;
                case ENTITY:
                    Entity entity = this.minecraft.crosshairTarget.entity;
                    if (entity == null) {
                        return;
                    }

                    Identifier identifier = Registry.ENTITY_TYPE.getKey(entity.getType());
                    Vec3d vec3d = new Vec3d(entity.x, entity.y, entity.z);
                    if (bl) {
                        if (bl2) {
                            this.minecraft.player.networkHandler.getDebugQueryHandler().queryEntityNbt(entity.getNetworkId(), nbtCompound -> {
                                this.copySummonEntityCommand(identifier, vec3d, nbtCompound);
                                this.sendDebugInfo("debug.inspect.server.entity");
                            });
                        } else {
                            NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                            this.copySummonEntityCommand(identifier, vec3d, nbtCompound2);
                            this.sendDebugInfo("debug.inspect.client.entity");
                        }
                    } else {
                        this.copySummonEntityCommand(identifier, vec3d, null);
                        this.sendDebugInfo("debug.inspect.client.entity");
                    }
            }
        }
    }

    private void copySetBlockCommand(BlockState blockState, BlockPos blockPos, @Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null) {
            nbtCompound.remove("x");
            nbtCompound.remove("y");
            nbtCompound.remove("z");
            nbtCompound.remove("id");
        }

        String string = BlockStateParser.serialize(blockState, nbtCompound);
        String string2 = String.format(Locale.ROOT, "/setblock %d %d %d %s", blockPos.getX(), blockPos.getY(), blockPos.getZ(), string);
        this.setClipboard(string2);
    }

    private void copySummonEntityCommand(Identifier identifier, Vec3d vec3d, @Nullable NbtCompound nbtCompound) {
        String string2;
        if (nbtCompound != null) {
            nbtCompound.remove("UUIDMost");
            nbtCompound.remove("UUIDLeast");
            nbtCompound.remove("Pos");
            nbtCompound.remove("Dimension");
            String string = nbtCompound.getDisplayText().getString();
            string2 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f %s", identifier.toString(), vec3d.x, vec3d.y, vec3d.z, string);
        } else {
            string2 = String.format(Locale.ROOT, "/summon %s %.2f %.2f %.2f", identifier.toString(), vec3d.x, vec3d.y, vec3d.z);
        }

        this.setClipboard(string2);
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

                    Screenshot.take(
                        this.minecraft.gameDir,
                        this.minecraft.window.getWidth(),
                        this.minecraft.window.getHeight(),
                        this.minecraft.getRenderTarget(),
                        text -> this.minecraft.submitAsync(() -> this.minecraft.gui.getChat().addMessage(text))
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

    private void setClipboard(ByteBuffer byteBuffer, String string) {
        MemoryUtil.memUTF8(string, true, byteBuffer);
        GLFW.glfwSetClipboardString(this.minecraft.window.getWindow(), byteBuffer);
    }

    public void setClipboard(String string) {
        int i = MemoryUtil.memLengthUTF8(string, true);
        if (i < this.clipboardBuffer.capacity()) {
            this.setClipboard(this.clipboardBuffer, string);
            ((Buffer)this.clipboardBuffer).clear();
        } else {
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(i);
            this.setClipboard(byteBuffer, string);
        }
    }

    public void tick() {
        if (this.debugCrashKeyTime > 0L) {
            long l = Utils.getTimeMillis();
            long m = 10000L - (l - this.debugCrashKeyTime);
            long n = l - this.debugCrashKeyReportedTime;
            if (m < 0L) {
                if (Screen.isControlDown()) {
                    MemoryUtil.memSet(0L, 0, 1L);
                }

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

