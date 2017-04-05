package net.minecraft.client.gui.toast;

import com.google.common.collect.Queues;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.advancement.FrameType;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ToastGui extends GuiElement {
    private static final Identifier TOASTS_LOCATION = new Identifier("textures/gui/toasts.png");
    private final Minecraft minecraft;
    private final ToastGui.ToastInstance[] toasts = new ToastGui.ToastInstance[5];
    private final Deque<ToastGui.ToastInstance> queue = Queues.newArrayDeque();

    public ToastGui(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(Window window) {
        for (int i = 0; i < this.toasts.length; i++) {
            ToastGui.ToastInstance toastInstance = this.toasts[i];
            if (toastInstance != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(window.getWidth() - 160, i * 32, i);
                if (toastInstance.render()) {
                    this.toasts[i] = null;
                }

                GlStateManager.popMatrix();
            } else if (!this.queue.isEmpty()) {
                this.toasts[i] = this.queue.removeFirst();
            }
        }
    }

    public void addAdvancement(Advancement advancement) {
        this.queue(new ToastGui.AdvancementToast(advancement));
    }

    public void m_73419595() {
        if (!this.m_93102790()) {
            this.queue(new ToastGui.RecipeToast());
        }
    }

    public void clear() {
        for (int i = 0; i < this.toasts.length; i++) {
            this.toasts[i] = null;
        }

        this.queue.clear();
    }

    private void queue(ToastGui.ToastInstance toastInstance) {
        for (int i = 0; i < this.toasts.length; i++) {
            if (this.toasts[i] == null) {
                this.toasts[i] = toastInstance;
                return;
            }
        }

        this.queue.add(toastInstance);
    }

    private boolean m_93102790() {
        for (ToastGui.ToastInstance toastInstance : this.toasts) {
            if (toastInstance instanceof ToastGui.RecipeToast) {
                return true;
            }
        }

        for (ToastGui.ToastInstance toastInstance2 : this.queue) {
            if (toastInstance2 instanceof ToastGui.RecipeToast) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    abstract class AbstractToast implements ToastGui.ToastInstance {
        protected long animationTime = -1L;

        private AbstractToast() {
        }

        protected long getAnimationTime() {
            long l = Minecraft.getTime();
            if (this.animationTime == -1L) {
                this.animationTime = l;
            }

            return l - this.animationTime;
        }
    }

    @Environment(EnvType.CLIENT)
    class AdvancementToast extends ToastGui.AbstractToast {
        private final Advancement advancement;

        private AdvancementToast(Advancement advancement) {
            this.advancement = advancement;
        }

        @Override
        public boolean render() {
            ToastGui.this.minecraft.getTextureManager().bind(ToastGui.TOASTS_LOCATION);
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            long l = this.getAnimationTime();
            float f = MathHelper.clamp(l < 500L ? (float)l / 500.0F : (float)(5000L - l) / 500.0F, 0.0F, 1.0F);
            int i = (int)(Math.pow(1.0F - f, 2.0) * 160.0);
            AdvancementInfo advancementInfo = this.advancement.getInfo();
            ToastGui.this.drawTexture(i, 0, 0, 0, 160, 32);
            if (advancementInfo != null) {
                int j = advancementInfo.getFrameType() == FrameType.CHALLENGE ? -30465 : -256;
                ToastGui.this.minecraft.textRenderer.draw(I18n.translate("advancements.toast." + advancementInfo.getFrameType().getKey()), i + 30, 7, j);
                ToastGui.this.minecraft.textRenderer.draw(advancementInfo.getTitle().getFormattedString(), i + 30, 18, -1);
                Lighting.turnOnGui();
                ToastGui.this.minecraft.getItemRenderer().m_70263149(null, new ItemStack(advancementInfo.getIcon()), i + 8, 8);
                return l >= 5000L;
            } else {
                return true;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class RecipeToast extends ToastGui.AbstractToast {
        private RecipeToast() {
        }

        @Override
        public boolean render() {
            ToastGui.this.minecraft.getTextureManager().bind(ToastGui.TOASTS_LOCATION);
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            long l = this.getAnimationTime();
            float f = MathHelper.clamp(l < 500L ? (float)l / 500.0F : (float)(5000L - l) / 500.0F, 0.0F, 1.0F);
            int i = (int)(Math.pow(1.0F - f, 2.0) * 160.0);
            ToastGui.this.drawTexture(i, 0, 0, 32, 160, 32);
            int j = -11534256;
            ToastGui.this.minecraft.textRenderer.draw(I18n.translate("recipe.toast.title"), i + 30, 7, -11534256);
            ToastGui.this.minecraft.textRenderer.draw(I18n.translate("recipe.toast.description"), i + 30, 18, -16777216);
            Lighting.turnOnGui();
            ToastGui.this.minecraft.getItemRenderer().m_70263149(null, new ItemStack(Blocks.CRAFTING_TABLE), i + 8, 8);
            return l >= 5000L;
        }
    }

    @Environment(EnvType.CLIENT)
    interface ToastInstance {
        boolean render();
    }
}

