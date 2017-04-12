package net.minecraft.client.gui.toast;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.advancement.FrameType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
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

    public void addRecipe(Recipe recipe) {
        for (ToastGui.ToastInstance toastInstance : this.toasts) {
            if (toastInstance instanceof ToastGui.RecipeToast) {
                ((ToastGui.RecipeToast)toastInstance).addIcon(recipe.getResult());
                return;
            }
        }

        for (ToastGui.ToastInstance toastInstance2 : this.queue) {
            if (toastInstance2 instanceof ToastGui.RecipeToast) {
                ((ToastGui.RecipeToast)toastInstance2).addIcon(recipe.getResult());
                return;
            }
        }

        this.queue(new ToastGui.RecipeToast(recipe.getResult()));
    }

    public void m_7759424(ToastGui.Type type, Text text, @Nullable Text text2) {
        for (ToastGui.ToastInstance toastInstance : this.toasts) {
            if (toastInstance instanceof ToastGui.C_1910882) {
                ToastGui.C_1910882 c_1910882 = (ToastGui.C_1910882)toastInstance;
                if (c_1910882.m_1009762() == type) {
                    c_1910882.m_9292210(text, text2);
                }

                return;
            }
        }

        for (ToastGui.ToastInstance toastInstance2 : this.queue) {
            if (toastInstance2 instanceof ToastGui.C_1910882) {
                ToastGui.C_1910882 c_19108822 = (ToastGui.C_1910882)toastInstance2;
                if (c_19108822.m_1009762() == type) {
                    c_19108822.m_9292210(text, text2);
                }

                return;
            }
        }

        this.queue(new ToastGui.C_1910882(type, text, text2));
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

        protected void updateAnimationTime() {
            long l = Minecraft.getTime();
            if (this.animationTime != -1L && l - this.animationTime > 500L) {
                this.animationTime = l - 500L;
            }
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
            float f = MathHelper.clamp((float)(l < 500L ? l : 5000L - l) / 500.0F, 0.0F, 1.0F);
            int i = (int)(Math.pow(1.0F - f, 2.0) * 160.0);
            AdvancementInfo advancementInfo = this.advancement.getInfo();
            ToastGui.this.drawTexture(i, 0, 0, 0, 160, 32);
            if (advancementInfo != null) {
                int j = advancementInfo.getFrameType() == FrameType.CHALLENGE ? -30465 : -256;
                ToastGui.this.minecraft.textRenderer.draw(I18n.translate("advancements.toast." + advancementInfo.getFrameType().getKey()), i + 30, 7, j);
                ToastGui.this.minecraft.textRenderer.draw(advancementInfo.getTitle().getFormattedString(), i + 30, 18, -1);
                Lighting.turnOnGui();
                ToastGui.this.minecraft.getItemRenderer().renderGuiItem(null, new ItemStack(advancementInfo.getIcon()), i + 8, 8);
                return l >= 5000L;
            } else {
                return true;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_1910882 extends ToastGui.AbstractToast {
        private final ToastGui.Type f_2729474;
        private String f_6190887;
        private String f_9190072;
        private int f_4137225;

        public C_1910882(ToastGui.Type type, Text text, Text text2) {
            this.f_2729474 = type;
            this.f_6190887 = text.getString();
            this.f_4137225 = ToastGui.this.minecraft.textRenderer.getWidth(this.f_6190887);
            this.f_9190072 = text2 == null ? null : text2.getString();
        }

        @Override
        public boolean render() {
            ToastGui.this.minecraft.getTextureManager().bind(ToastGui.TOASTS_LOCATION);
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            long l = this.getAnimationTime();
            float f = MathHelper.clamp((float)(l < 500L ? l : 5000L - l) / 500.0F, 0.0F, 1.0F);
            int i = (int)(Math.pow(1.0F - f, 2.0) * 160.0);
            ToastGui.this.drawTexture(i, 0, 0, 64, 160, 32);
            if (this.f_9190072 == null) {
                ToastGui.this.minecraft.textRenderer.draw(this.f_6190887, i + 18, 12, -256);
            } else {
                ToastGui.this.minecraft.textRenderer.draw(this.f_6190887, i + 18, 7, -256);
                ToastGui.this.minecraft.textRenderer.draw(this.f_9190072, i + 18, 18, -1);
            }

            return l >= 5000L;
        }

        public void m_9292210(Text text, @Nullable Text text2) {
            this.f_6190887 = text.getString();
            this.f_4137225 = ToastGui.this.minecraft.textRenderer.getWidth(this.f_6190887);
            this.f_9190072 = text2 == null ? null : text2.getString();
            this.updateAnimationTime();
        }

        public ToastGui.Type m_1009762() {
            return this.f_2729474;
        }
    }

    @Environment(EnvType.CLIENT)
    class RecipeToast extends ToastGui.AbstractToast {
        private final List<ItemStack> icons = Lists.newArrayList();

        public RecipeToast(ItemStack itemStack) {
            this.icons.add(itemStack);
        }

        @Override
        public boolean render() {
            ToastGui.this.minecraft.getTextureManager().bind(ToastGui.TOASTS_LOCATION);
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            long l = this.getAnimationTime();
            float f = MathHelper.clamp((float)(l < 500L ? l : 5000L - l) / 500.0F, 0.0F, 1.0F);
            int i = (int)(Math.pow(1.0F - f, 2.0) * 160.0);
            ToastGui.this.drawTexture(i, 0, 0, 32, 160, 32);
            int j = -11534256;
            ToastGui.this.minecraft.textRenderer.draw(I18n.translate("recipe.toast.title"), i + 30, 7, -11534256);
            ToastGui.this.minecraft.textRenderer.draw(I18n.translate("recipe.toast.description"), i + 30, 18, -16777216);
            Lighting.turnOnGui();
            ToastGui.this.minecraft.getItemRenderer().renderGuiItem(null, this.icons.get((int)(l / (5000 / this.icons.size()) % this.icons.size())), i + 8, 8);
            return l >= 5000L;
        }

        public void addIcon(ItemStack itemStack) {
            if (this.icons.add(itemStack)) {
                this.updateAnimationTime();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    interface ToastInstance {
        boolean render();
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        NARRATOR_TOGGLE;
    }
}

