package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.render.platform.InputConstants;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class MouseHandler {
    private final Minecraft minecraft;
    private boolean isLeftPressed;
    private boolean isMiddlePressed;
    private boolean isRightPressed;
    private double xpos;
    private double ypos;
    private int activeButton = -1;
    private boolean ignoreFirstMove = true;
    private int clickDepth;
    private double mousePressedTime;
    private final SmoothUtil smoothTurnX = new SmoothUtil();
    private final SmoothUtil smoothTurnY = new SmoothUtil();
    private double accumulatedDY;
    private double accumulatedDX;
    private double f_28367335;
    private double f_45223725;
    private double lastMouseEventTime = Double.MIN_VALUE;
    private boolean mouseGrabbed;

    public MouseHandler(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private void onPress(long l, int i, int j, int k) {
        if (l == this.minecraft.window.getWindow()) {
            boolean bl = j == 1;
            if (bl) {
                if (this.minecraft.options.touchscreen && this.clickDepth++ > 0) {
                    return;
                }

                this.activeButton = i;
                this.mousePressedTime = GLFW.glfwGetTime();
            } else if (this.activeButton != -1) {
                if (this.minecraft.options.touchscreen && --this.clickDepth > 0) {
                    return;
                }

                this.activeButton = -1;
            }

            boolean[] bls = new boolean[]{false};
            if (this.minecraft.screen == null) {
                if (!this.mouseGrabbed && bl) {
                    this.grabMouse();
                }
            } else {
                double d = this.xpos * this.minecraft.screen.width / this.minecraft.window.getScreenWidth();
                double e = this.ypos * this.minecraft.screen.height / this.minecraft.window.getScreenHeight();
                if (bl) {
                    this.minecraft.screen.wrapScreenError(() -> bls[0] = this.minecraft.screen.mouseClicked(d, e, i), "mouseClicked event handler");
                } else {
                    this.minecraft.screen.wrapScreenError(() -> bls[0] = this.minecraft.screen.mouseReleased(d, e, i), "mouseReleased event handler");
                }
            }

            if (!bls[0] && (this.minecraft.screen == null || this.minecraft.screen.passEvents)) {
                if (i == 0) {
                    this.isLeftPressed = bl;
                } else if (i == 2) {
                    this.isMiddlePressed = bl;
                } else if (i == 1) {
                    this.isRightPressed = bl;
                }

                KeyBinding.set(InputConstants.Type.MOUSE.getOrCreate(i), bl);
                if (bl) {
                    if (this.minecraft.player.isSpectator() && i == 2) {
                        this.minecraft.gui.getSpectatorGui().mouseMiddleClicked();
                    } else {
                        KeyBinding.click(InputConstants.Type.MOUSE.getOrCreate(i));
                    }
                }
            }
        }
    }

    private void onScroll(long l, double d, double e) {
        if (l == Minecraft.getInstance().window.getWindow()) {
            double f = e;
            if (this.minecraft.screen != null) {
                this.minecraft.screen.mouseScrolled(f);
            } else if (this.minecraft.player != null) {
                if (this.minecraft.player.isSpectator()) {
                    f = f < 0.0 ? -1.0 : 1.0;
                    if (this.minecraft.gui.getSpectatorGui().isMenuActive()) {
                        this.minecraft.gui.getSpectatorGui().mouseScrolled(-f);
                    } else {
                        double g = MathHelper.clamp(this.minecraft.player.abilities.getFlySpeed() + f * 0.005F, 0.0, 0.2F);
                        this.minecraft.player.abilities.setFlySpeed(g);
                    }
                } else {
                    this.minecraft.player.inventory.scrollInHotbar(f);
                }
            }
        }
    }

    public void setup(long l) {
        GLFW.glfwSetCursorPosCallback(l, this::onMove);
        GLFW.glfwSetMouseButtonCallback(l, this::onPress);
        GLFW.glfwSetScrollCallback(l, this::onScroll);
    }

    private void onMove(long l, double d, double e) {
        if (l == Minecraft.getInstance().window.getWindow()) {
            if (this.ignoreFirstMove) {
                this.xpos = d;
                this.ypos = e;
                this.ignoreFirstMove = false;
            }

            if (this.activeButton != -1 && this.mousePressedTime > 0.0 && this.minecraft.screen != null) {
                double f = d * this.minecraft.screen.width / this.minecraft.window.getScreenWidth();
                double g = e * this.minecraft.screen.height / this.minecraft.window.getScreenHeight();
                double h = (d - this.xpos) * this.minecraft.screen.width / this.minecraft.window.getScreenWidth();
                double i = (e - this.ypos) * this.minecraft.screen.height / this.minecraft.window.getScreenHeight();
                this.minecraft.screen.wrapScreenError(() -> this.minecraft.screen.mouseDragged(f, g, this.activeButton, h, i), "mouseDragged event handler");
            }

            this.minecraft.profiler.push("mouse");
            if (this.isMouseGrabbed() && this.minecraft.isFullscreen()) {
                double j = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
                double k = j * j * j * 8.0;
                double m = d - this.xpos;
                double n = e - this.ypos;
                double o = m * k;
                double p = n * k;
                this.minecraft.getTutorial().onMouseInput(m, n);
                int q = 1;
                if (this.minecraft.options.invertMouseY) {
                    q = -1;
                }

                double r = GLFW.glfwGetTime();
                double s = r - this.lastMouseEventTime;
                this.lastMouseEventTime = r;
                if (this.minecraft.options.smoothCamera) {
                    this.accumulatedDY += o;
                    this.accumulatedDX += p;
                    o = this.f_28367335 * s;
                    p = this.f_45223725 * s;
                } else {
                    this.accumulatedDY = 0.0;
                    this.accumulatedDX = 0.0;
                }

                this.minecraft.player.updateLocalPlayerCamera(o, p * q);
            }

            this.xpos = d;
            this.ypos = e;
            this.minecraft.profiler.pop();
        }
    }

    public void turnPlayer() {
        if (this.minecraft.options.smoothCamera) {
            double d = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            double e = d * d * d * 8.0;
            this.f_28367335 = this.smoothTurnX.smooth(this.accumulatedDY, 0.05F * e);
            this.f_45223725 = this.smoothTurnY.smooth(this.accumulatedDX, 0.05F * e);
            this.lastMouseEventTime = 0.0;
            this.accumulatedDY = 0.0;
            this.accumulatedDX = 0.0;
        } else {
            this.f_28367335 = 0.0;
            this.f_45223725 = 0.0;
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
        }
    }

    public boolean isLeftPressed() {
        return this.isLeftPressed;
    }

    public boolean isRightPressed() {
        return this.isRightPressed;
    }

    public double xpos() {
        return this.xpos;
    }

    public double ypos() {
        return this.ypos;
    }

    public void setIgnoreFirstMove() {
        this.ignoreFirstMove = true;
    }

    public boolean isMouseGrabbed() {
        return this.mouseGrabbed;
    }

    public void grabMouse() {
        if (this.minecraft.focussed) {
            if (!this.mouseGrabbed) {
                if (!Minecraft.IS_MAC) {
                    KeyBinding.setAll();
                }

                this.mouseGrabbed = true;
                GLFW.glfwSetInputMode(this.minecraft.window.getWindow(), 208897, 212995);
                this.xpos = this.minecraft.window.getScreenWidth() / 2;
                this.ypos = this.minecraft.window.getScreenHeight() / 2;
                GLFW.glfwSetCursorPos(this.minecraft.window.getWindow(), this.xpos, this.ypos);
                this.minecraft.openScreen(null);
                this.minecraft.attackCooldown = 10000;
            }
        }
    }

    public void releaseMouse() {
        if (this.mouseGrabbed) {
            this.mouseGrabbed = false;
            GLFW.glfwSetInputMode(this.minecraft.window.getWindow(), 208897, 212993);
            GLFW.glfwSetCursorPos(this.minecraft.window.getWindow(), this.minecraft.window.getScreenWidth() / 2, this.minecraft.window.getScreenHeight() / 2);
        }
    }
}

