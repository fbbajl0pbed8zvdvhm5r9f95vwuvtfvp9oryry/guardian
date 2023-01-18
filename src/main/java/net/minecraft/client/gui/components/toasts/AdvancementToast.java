package net.minecraft.client.gui.components.toasts;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.FrameType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class AdvancementToast implements Toast {
    public static final int DISPLAY_TIME = 5000;
    private final Advancement advancement;
    private boolean playedSound;

    public AdvancementToast(Advancement advancement) {
        this.advancement = advancement;
    }

    public Toast.Visibility render(PoseStack poseStack, ToastComponent toastComponent, long l) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TEXTURE);
        DisplayInfo displayInfo = this.advancement.getDisplay();
        toastComponent.blit(poseStack, 0, 0, 0, 0, this.width(), this.height());
        if (displayInfo != null) {
            List<FormattedCharSequence> list = toastComponent.getMinecraft().font.split(displayInfo.getTitle(), 125);
            int i = displayInfo.getFrame() == FrameType.CHALLENGE ? 16746751 : 16776960;
            if (list.size() == 1) {
                toastComponent.getMinecraft().font.draw(poseStack, displayInfo.getFrame().getDisplayName(), 30.0F, 7.0F, i | -16777216);
                toastComponent.getMinecraft().font.draw(poseStack, (FormattedCharSequence)((FormattedCharSequence)list.get(0)), 30.0F, 18.0F, -1);
            } else {
                int j = true;
                float f = 300.0F;
                int m;
                if (l < 1500L) {
                    m = Mth.floor(Mth.clamp((float)(1500L - l) / 300.0F, 0.0F, 1.0F) * 255.0F) << 24 | 67108864;
                    toastComponent.getMinecraft().font.draw(poseStack, displayInfo.getFrame().getDisplayName(), 30.0F, 11.0F, i | m);
                } else {
                    m = Mth.floor(Mth.clamp((float)(l - 1500L) / 300.0F, 0.0F, 1.0F) * 252.0F) << 24 | 67108864;
                    int var10000 = this.height() / 2;
                    int var10001 = list.size();
                    Objects.requireNonNull(toastComponent.getMinecraft().font);
                    int n = var10000 - var10001 * 9 / 2;

                    for(Iterator var12 = list.iterator(); var12.hasNext(); n += 9) {
                        FormattedCharSequence formattedCharSequence = (FormattedCharSequence)var12.next();
                        toastComponent.getMinecraft().font.draw(poseStack, formattedCharSequence, 30.0F, (float)n, 16777215 | m);
                        Objects.requireNonNull(toastComponent.getMinecraft().font);
                    }
                }
            }

            if (!this.playedSound && l > 0L) {
                this.playedSound = true;
                if (displayInfo.getFrame() == FrameType.CHALLENGE) {
                    toastComponent.getMinecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
                }
            }

            toastComponent.getMinecraft().getItemRenderer().renderAndDecorateFakeItem(displayInfo.getIcon(), 8, 8);
            return (double)l >= 5000.0 * toastComponent.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
        } else {
            return Toast.Visibility.HIDE;
        }
    }
}

