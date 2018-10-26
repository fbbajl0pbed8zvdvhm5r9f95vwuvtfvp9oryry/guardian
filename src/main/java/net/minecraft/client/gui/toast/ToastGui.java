package net.minecraft.client.gui.toast;

import com.google.common.collect.Queues;
import java.util.Arrays;
import java.util.Deque;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ToastGui extends GuiElement {
    private final Minecraft minecraft;
    private final ToastGui.ToastInstance<?>[] toasts = new ToastGui.ToastInstance[5];
    private final Deque<Toast> queue = Queues.newArrayDeque();

    public ToastGui(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render() {
        if (!this.minecraft.options.hideGui) {
            Lighting.turnOff();

            for (int i = 0; i < this.toasts.length; i++) {
                ToastGui.ToastInstance<?> toastInstance = this.toasts[i];
                if (toastInstance != null && toastInstance.render(this.minecraft.window.getGuiScaledWidth(), i)) {
                    this.toasts[i] = null;
                }

                if (this.toasts[i] == null && !this.queue.isEmpty()) {
                    this.toasts[i] = new ToastGui.ToastInstance(this.queue.removeFirst());
                }
            }
        }
    }

    @Nullable
    public <T extends Toast> T get(Class<? extends T> class_, Object object) {
        for (ToastGui.ToastInstance<?> toastInstance : this.toasts) {
            if (toastInstance != null && class_.isAssignableFrom(toastInstance.getToast().getClass()) && toastInstance.getToast().getToken().equals(object)) {
                return (T)toastInstance.getToast();
            }
        }

        for (Toast toast : this.queue) {
            if (class_.isAssignableFrom(toast.getClass()) && toast.getToken().equals(object)) {
                return (T)toast;
            }
        }

        return null;
    }

    public void clear() {
        Arrays.fill(this.toasts, null);
        this.queue.clear();
    }

    public void add(Toast toast) {
        this.queue.add(toast);
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    @Environment(EnvType.CLIENT)
    class ToastInstance<T extends Toast> {
        private final T toast;
        private long time = -1L;
        private long visibleTime = -1L;
        private Toast.Visibility visibility = Toast.Visibility.SHOW;

        private ToastInstance(T toast) {
            this.toast = toast;
        }

        public T getToast() {
            return this.toast;
        }

        private float getVisibility(long l) {
            float f = MathHelper.clamp((float)(l - this.time) / 600.0F, 0.0F, 1.0F);
            f *= f;
            return this.visibility == Toast.Visibility.HIDE ? 1.0F - f : f;
        }

        public boolean render(int i, int j) {
            long l = Utils.getTimeMillis();
            if (this.time == -1L) {
                this.time = l;
                this.visibility.playSound(ToastGui.this.minecraft.getSoundManager());
            }

            if (this.visibility == Toast.Visibility.SHOW && l - this.time <= 600L) {
                this.visibleTime = l;
            }

            GlStateManager.m_55305366();
            GlStateManager.m_36201038(i - 160.0F * this.getVisibility(l), j * 32, 500 + j);
            Toast.Visibility visibility = this.toast.render(ToastGui.this, l - this.visibleTime);
            GlStateManager.m_23590488();
            if (visibility != this.visibility) {
                this.time = l - (int)((1.0F - this.getVisibility(l)) * 600.0F);
                this.visibility = visibility;
                this.visibility.playSound(ToastGui.this.minecraft.getSoundManager());
            }

            return this.visibility == Toast.Visibility.HIDE && l - this.time > 600L;
        }
    }
}

