package net.minecraft.client.gui.toast;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class SystemToast implements Toast {
    private final SystemToast.Type type;
    private String title;
    private String description;
    private long animationTime;
    private boolean changed;

    public SystemToast(SystemToast.Type type, Text text, @Nullable Text text2) {
        this.type = type;
        this.title = text.getString();
        this.description = text2 == null ? null : text2.getString();
    }

    @Override
    public Toast.Visibility render(ToastGui toastGui, long l) {
        if (this.changed) {
            this.animationTime = l;
            this.changed = false;
        }

        toastGui.getMinecraft().getTextureManager().bind(TOASTS_LOCATION);
        GlStateManager.m_38257475(1.0F, 1.0F, 1.0F);
        toastGui.drawTexture(0, 0, 0, 64, 160, 32);
        if (this.description == null) {
            toastGui.getMinecraft().textRenderer.draw(this.title, 18.0F, 12.0F, -256);
        } else {
            toastGui.getMinecraft().textRenderer.draw(this.title, 18.0F, 7.0F, -256);
            toastGui.getMinecraft().textRenderer.draw(this.description, 18.0F, 18.0F, -1);
        }

        return l - this.animationTime < 5000L ? Toast.Visibility.SHOW : Toast.Visibility.HIDE;
    }

    public void reset(Text text, @Nullable Text text2) {
        this.title = text.getString();
        this.description = text2 == null ? null : text2.getString();
        this.changed = true;
    }

    public SystemToast.Type getToken() {
        return this.type;
    }

    public static void addOrUpdate(ToastGui toastGui, SystemToast.Type type, Text text, @Nullable Text text2) {
        SystemToast systemToast = toastGui.get(SystemToast.class, type);
        if (systemToast == null) {
            toastGui.add(new SystemToast(type, text, text2));
        } else {
            systemToast.reset(text, text2);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        TUTORIAL_HINT,
        NARRATOR_TOGGLE,
        WORLD_BACKUP;
    }
}

