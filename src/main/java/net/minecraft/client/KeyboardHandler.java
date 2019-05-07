package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.options.Option;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_10306359;
import net.minecraft.unmapped.C_33807222;
import net.minecraft.unmapped.C_46399375;
import net.minecraft.unmapped.C_90515743;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class KeyboardHandler {
    private final Minecraft minecraft;
    private boolean sendRepeatsToGui;
    private final C_10306359 f_48978195 = new C_10306359();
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
                Option.RENDER_DISTANCE
                    .m_61639644(
                        this.minecraft.options,
                        MathHelper.clamp(
                            this.minecraft.options.viewDistance + (Screen.isShiftDown() ? -1 : 1),
                            Option.RENDER_DISTANCE.getMinValue(),
                            Option.RENDER_DISTANCE.getMaxValue()
                        )
                    );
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
                } else {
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
                chatGui.addMessage(new TranslatableText("debug.pause.help"));
                return true;
            case 84:
                this.sendDebugInfo("debug.reload_resourcepacks.message");
                this.minecraft.reloadResources();
                return true;
        }
    }

    private void copyCommand(boolean bl, boolean bl2) {
        HitResult hitResult = this.minecraft.crosshairTarget;
        if (hitResult != null) {
            switch (hitResult.getType()) {
                case BLOCK:
                    BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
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
                    Entity entity = ((EntityHitResult)hitResult).getEntity();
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

        StringBuilder stringBuilder = new StringBuilder(BlockStateParser.serialize(blockState));
        if (nbtCompound != null) {
            stringBuilder.append(nbtCompound);
        }

        String string = String.format(Locale.ROOT, "/setblock %d %d %d %s", blockPos.getX(), blockPos.getY(), blockPos.getZ(), stringBuilder);
        this.setClipboard(string);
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
                if (!InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 67)
                    || !InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 292)) {
                    this.debugCrashKeyTime = -1L;
                }
            } else if (InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 67)
                && InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 292)) {
                this.handledDebugKey = true;
                this.debugCrashKeyTime = Utils.getTimeMillis();
                this.debugCrashKeyReportedTime = Utils.getTimeMillis();
                this.debugCrashKeyReportedCount = 0L;
            }

            C_90515743 c_90515743 = this.minecraft.screen;
            if (k == 1
                && (!(this.minecraft.screen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)c_90515743).time <= Utils.getTimeMillis() - 20L)) {
                if (this.minecraft.options.fullscreenKey.matches(i, j)) {
                    this.minecraft.window.toggleFullscreen();
                    this.minecraft.options.fullscreen = this.minecraft.window.isFullscreen();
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
                        text -> this.minecraft.execute(() -> this.minecraft.gui.getChat().addMessage(text))
                    );
                    return;
                }
            }

            boolean bl = c_90515743 == null
                || !(c_90515743.m_47978329() instanceof TextFieldWidget)
                || !((TextFieldWidget)c_90515743.m_47978329()).m_37613718();
            if (k != 0 && i == 66 && Screen.isControlDown() && bl) {
                Option.NARRATOR.m_43844856(this.minecraft.options, 1);
                if (c_90515743 instanceof ChatOptionsScreen) {
                    ((ChatOptionsScreen)c_90515743).updateNarratorButtonText();
                }

                if (c_90515743 instanceof C_33807222) {
                    ((C_33807222)c_90515743).m_19845886();
                }
            }

            if (c_90515743 != null) {
                boolean[] bls = new boolean[]{false};
                Screen.wrapScreenError(() -> {
                    if (k != 1 && (k != 2 || !this.sendRepeatsToGui)) {
                        if (k == 0) {
                            bls[0] = c_90515743.keyReleased(i, j, m);
                        }
                    } else {
                        bls[0] = c_90515743.keyPressed(i, j, m);
                    }
                }, "keyPressed event handler", c_90515743.getClass().getCanonicalName());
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
                    if (i == 293 && this.minecraft.gameRenderer != null) {
                        this.minecraft.gameRenderer.disableShader();
                    }

                    boolean bl2 = false;
                    if (this.minecraft.screen == null) {
                        if (i == 256) {
                            boolean bl3 = InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 292);
                            this.minecraft.m_83094703(bl3);
                        }

                        bl2 = InputConstants.getKey(Minecraft.getInstance().window.getWindow(), 292) && this.handleDebugKeys(i);
                        this.handledDebugKey |= bl2;
                        if (i == 290) {
                            this.minecraft.options.hideGui = !this.minecraft.options.hideGui;
                        }
                    }

                    if (bl2) {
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
            if (guiEventListener != null && this.minecraft.m_45915379() == null) {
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
        InputConstants.m_80190490(l, this::keyPress, this::charTyped);
    }

    public String getClipboard() {
        return this.f_48978195.m_42617832(this.minecraft.window.getWindow(), (i, l) -> {
            if (i != 65545) {
                this.minecraft.window.defaultErrorCallback(i, l);
            }
        });
    }

    public void setClipboard(String string) {
        this.f_48978195.m_36248683(this.minecraft.window.getWindow(), string);
    }

    public void tick() {
        if (this.debugCrashKeyTime > 0L) {
            long l = Utils.getTimeMillis();
            long m = 10000L - (l - this.debugCrashKeyTime);
            long n = l - this.debugCrashKeyReportedTime;
            if (m < 0L) {
                if (Screen.isControlDown()) {
                    C_46399375.m_16611480();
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

