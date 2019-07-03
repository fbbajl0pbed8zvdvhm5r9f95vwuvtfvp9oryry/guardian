package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.unmapped.C_46399375;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MouseHandler {
    private final Minecraft minecraft;
    private boolean isLeftPressed;
    private boolean isMiddlePressed;
    private boolean isRightPressed;
    private double xpos;
    private double ypos;
    private int fakeRightMouse;
    private int activeButton = -1;
    private boolean ignoreFirstMove = true;
    private int clickDepth;
    private double mousePressedTime;
    private final SmoothUtil smoothTurnX = new SmoothUtil();
    private final SmoothUtil smoothTurnY = new SmoothUtil();
    private double accumulatedDX;
    private double accumulatedDY;
    private double accumulatedScroll;
    private double lastMouseEventTime = Double.MIN_VALUE;
    private boolean mouseGrabbed;

    public MouseHandler(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private void onPress(long l, int i, int j, int k) {
        if (l == this.minecraft.window.getWindow()) {
            boolean bl = j == 1;
            if (Minecraft.IS_MAC && i == 0) {
                if (bl) {
                    if ((k & 2) == 2) {
                        i = 1;
                        this.fakeRightMouse++;
                    }
                } else if (this.fakeRightMouse > 0) {
                    i = 1;
                    this.fakeRightMouse--;
                }
            }

            int m = i;
            if (bl) {
                if (this.minecraft.options.touchscreen && this.clickDepth++ > 0) {
                    return;
                }

                this.activeButton = m;
                this.mousePressedTime = C_46399375.m_92937822();
            } else if (this.activeButton != -1) {
                if (this.minecraft.options.touchscreen && --this.clickDepth > 0) {
                    return;
                }

                this.activeButton = -1;
            }

            boolean[] bls = new boolean[]{false};
            if (this.minecraft.overlay == null) {
                if (this.minecraft.screen == null) {
                    if (!this.mouseGrabbed && bl) {
                        this.grabMouse();
                    }
                } else {
                    double d = this.xpos * this.minecraft.window.getGuiScaledWidth() / this.minecraft.window.getScreenWidth();
                    double e = this.ypos * this.minecraft.window.getGuiScaledHeight() / this.minecraft.window.getScreenHeight();
                    if (bl) {
                        Screen.wrapScreenError(
                            () -> bls[0] = this.minecraft.screen.mouseClicked(d, e, m),
                            "mouseClicked event handler",
                            this.minecraft.screen.getClass().getCanonicalName()
                        );
                    } else {
                        Screen.wrapScreenError(
                            () -> bls[0] = this.minecraft.screen.mouseReleased(d, e, m),
                            "mouseReleased event handler",
                            this.minecraft.screen.getClass().getCanonicalName()
                        );
                    }
                }
            }

            if (!bls[0] && (this.minecraft.screen == null || this.minecraft.screen.passEvents) && this.minecraft.overlay == null) {
                if (m == 0) {
                    this.isLeftPressed = bl;
                } else if (m == 2) {
                    this.isMiddlePressed = bl;
                } else if (m == 1) {
                    this.isRightPressed = bl;
                }

                KeyBinding.set(InputConstants.Type.MOUSE.getOrCreate(m), bl);
                if (bl) {
                    if (this.minecraft.player.isSpectator() && m == 2) {
                        this.minecraft.gui.getSpectatorGui().mouseMiddleClicked();
                    } else {
                        KeyBinding.click(InputConstants.Type.MOUSE.getOrCreate(m));
                    }
                }
            }
        }
    }

    private void onScroll(long l, double d, double e) {
        if (l == Minecraft.getInstance().window.getWindow()) {
            double f = (this.minecraft.options.f_59695100 ? Math.signum(e) : e) * this.minecraft.options.discreteMouseScroll;
            if (this.minecraft.overlay == null) {
                if (this.minecraft.screen != null) {
                    double g = this.xpos * this.minecraft.window.getGuiScaledWidth() / this.minecraft.window.getScreenWidth();
                    double h = this.ypos * this.minecraft.window.getGuiScaledHeight() / this.minecraft.window.getScreenHeight();
                    this.minecraft.screen.mouseScrolled(g, h, f);
                } else if (this.minecraft.player != null) {
                    if (this.accumulatedScroll != 0.0 && Math.signum(f) != Math.signum(this.accumulatedScroll)) {
                        this.accumulatedScroll = 0.0;
                    }

                    this.accumulatedScroll += f;
                    float i = (int)this.accumulatedScroll;
                    if (i == 0.0F) {
                        return;
                    }

                    this.accumulatedScroll -= i;
                    if (this.minecraft.player.isSpectator()) {
                        if (this.minecraft.gui.getSpectatorGui().isMenuActive()) {
                            this.minecraft.gui.getSpectatorGui().mouseScrolled(-i);
                        } else {
                            float j = MathHelper.clamp(this.minecraft.player.abilities.getFlySpeed() + i * 0.005F, 0.0F, 0.2F);
                            this.minecraft.player.abilities.setFlySpeed(j);
                        }
                    } else {
                        this.minecraft.player.inventory.scrollInHotbar(i);
                    }
                }
            }
        }
    }

    public void setup(long l) {
        InputConstants.m_78949407(l, this::onMove, this::onPress, this::onScroll);
    }

    private void onMove(long l, double d, double e) {
        if (l == Minecraft.getInstance().window.getWindow()) {
            if (this.ignoreFirstMove) {
                this.xpos = d;
                this.ypos = e;
                this.ignoreFirstMove = false;
            }

            GuiEventListener guiEventListener = this.minecraft.screen;
            if (guiEventListener != null && this.minecraft.overlay == null) {
                double f = d * this.minecraft.window.getGuiScaledWidth() / this.minecraft.window.getScreenWidth();
                double g = e * this.minecraft.window.getGuiScaledHeight() / this.minecraft.window.getScreenHeight();
                Screen.wrapScreenError(() -> guiEventListener.mouseMoved(f, g), "mouseMoved event handler", guiEventListener.getClass().getCanonicalName());
                if (this.activeButton != -1 && this.mousePressedTime > 0.0) {
                    double h = (d - this.xpos) * this.minecraft.window.getGuiScaledWidth() / this.minecraft.window.getScreenWidth();
                    double i = (e - this.ypos) * this.minecraft.window.getGuiScaledHeight() / this.minecraft.window.getScreenHeight();
                    Screen.wrapScreenError(
                        () -> guiEventListener.mouseDragged(f, g, this.activeButton, h, i),
                        "mouseDragged event handler",
                        guiEventListener.getClass().getCanonicalName()
                    );
                }
            }

            this.minecraft.m_04248554().push("mouse");
            if (this.isMouseGrabbed() && this.minecraft.isFullscreen()) {
                this.accumulatedDX = this.accumulatedDX + (d - this.xpos);
                this.accumulatedDY = this.accumulatedDY + (e - this.ypos);
            }

            this.turnPlayer();
            this.xpos = d;
            this.ypos = e;
            this.minecraft.m_04248554().pop();
        }
    }

    public void turnPlayer() {
        double d = C_46399375.m_92937822();
        double e = d - this.lastMouseEventTime;
        this.lastMouseEventTime = d;
        if (this.isMouseGrabbed() && this.minecraft.isFullscreen()) {
            double f = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            double g = f * f * f * 8.0;
            double j;
            double k;
            if (this.minecraft.options.smoothCamera) {
                double h = this.smoothTurnX.smooth(this.accumulatedDX * g, e * g);
                double i = this.smoothTurnY.smooth(this.accumulatedDY * g, e * g);
                j = h;
                k = i;
            } else {
                this.smoothTurnX.reset();
                this.smoothTurnY.reset();
                j = this.accumulatedDX * g;
                k = this.accumulatedDY * g;
            }

            this.accumulatedDX = 0.0;
            this.accumulatedDY = 0.0;
            int n = 1;
            if (this.minecraft.options.invertMouseY) {
                n = -1;
            }

            this.minecraft.getTutorial().onMouseInput(j, k);
            if (this.minecraft.player != null) {
                this.minecraft.player.updateLocalPlayerCamera(j, k * n);
            }
        } else {
            this.accumulatedDX = 0.0;
            this.accumulatedDY = 0.0;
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
        if (this.minecraft.isFullscreen()) {
            if (!this.mouseGrabbed) {
                if (!Minecraft.IS_MAC) {
                    KeyBinding.setAll();
                }

                this.mouseGrabbed = true;
                this.xpos = this.minecraft.window.getScreenWidth() / 2;
                this.ypos = this.minecraft.window.getScreenHeight() / 2;
                InputConstants.m_97434089(this.minecraft.window.getWindow(), 212995, this.xpos, this.ypos);
                this.minecraft.openScreen(null);
                this.minecraft.attackCooldown = 10000;
                this.ignoreFirstMove = true;
            }
        }
    }

    public void releaseMouse() {
        if (this.mouseGrabbed) {
            this.mouseGrabbed = false;
            this.xpos = this.minecraft.window.getScreenWidth() / 2;
            this.ypos = this.minecraft.window.getScreenHeight() / 2;
            InputConstants.m_97434089(this.minecraft.window.getWindow(), 212993, this.xpos, this.ypos);
        }
    }
}

