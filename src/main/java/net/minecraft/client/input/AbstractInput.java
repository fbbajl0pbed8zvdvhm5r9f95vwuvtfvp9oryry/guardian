package net.minecraft.client.input;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;

@Environment(EnvType.CLIENT)
public interface AbstractInput {
    int field_62593 = -1;

    int getKeycode();

    int modifiers();

    default boolean isEnterOrSpace() {
        return this.getKeycode() == InputUtil.GLFW_KEY_ENTER
            || this.getKeycode() == InputUtil.GLFW_KEY_SPACE
            || this.getKeycode() == InputUtil.GLFW_KEY_KP_ENTER;
    }

    default boolean isEnter() {
        return this.getKeycode() == InputUtil.GLFW_KEY_ENTER || this.getKeycode() == InputUtil.GLFW_KEY_KP_ENTER;
    }

    default boolean isEscape() {
        return this.getKeycode() == InputUtil.GLFW_KEY_ESCAPE;
    }

    default boolean isLeft() {
        return this.getKeycode() == InputUtil.GLFW_KEY_LEFT;
    }

    default boolean isRight() {
        return this.getKeycode() == InputUtil.GLFW_KEY_RIGHT;
    }

    default boolean isUp() {
        return this.getKeycode() == InputUtil.GLFW_KEY_UP;
    }

    default boolean isDown() {
        return this.getKeycode() == InputUtil.GLFW_KEY_DOWN;
    }

    default boolean isTab() {
        return this.getKeycode() == InputUtil.GLFW_KEY_TAB;
    }

    default int asNumber() {
        int i = this.getKeycode() - InputUtil.GLFW_KEY_0;
        return i >= 0 && i <= 9 ? i : -1;
    }

    default boolean hasAlt() {
        return (this.modifiers() & 4) != 0;
    }

    default boolean hasShift() {
        return (this.modifiers() & 1) != 0;
    }

    default boolean hasCtrl() {
        return (this.modifiers() & SystemKeycodes.CTRL_MOD) != 0;
    }

    default boolean isSelectAll() {
        return this.getKeycode() == InputUtil.GLFW_KEY_A && this.hasCtrl() && !this.hasShift() && !this.hasAlt();
    }

    default boolean isCopy() {
        return this.getKeycode() == InputUtil.GLFW_KEY_C && this.hasCtrl() && !this.hasShift() && !this.hasAlt();
    }

    default boolean isPaste() {
        return this.getKeycode() == InputUtil.GLFW_KEY_V && this.hasCtrl() && !this.hasShift() && !this.hasAlt();
    }

    default boolean isCut() {
        return this.getKeycode() == InputUtil.GLFW_KEY_X && this.hasCtrl() && !this.hasShift() && !this.hasAlt();
    }
}

