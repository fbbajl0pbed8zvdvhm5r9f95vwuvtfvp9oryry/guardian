package net.minecraft.client.gui.toast;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.advancement.FrameType;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class AdvancementToast implements Toast {
    private final Advancement advancement;
    private boolean hasPlayedSound;

    public AdvancementToast(Advancement advancement) {
        this.advancement = advancement;
    }

    @Override
    public Toast.Visibility render(ToastGui toastGui, long l) {
        toastGui.getMinecraft().getTextureManager().bind(TOASTS_LOCATION);
        GlStateManager.m_38257475(1.0F, 1.0F, 1.0F);
        AdvancementInfo advancementInfo = this.advancement.getInfo();
        toastGui.drawTexture(0, 0, 0, 0, 160, 32);
        if (advancementInfo != null) {
            List<String> list = toastGui.getMinecraft().textRenderer.split(advancementInfo.getTitle().getFormattedString(), 125);
            int i = advancementInfo.getFrameType() == FrameType.CHALLENGE ? 16746751 : 16776960;
            if (list.size() == 1) {
                toastGui.getMinecraft()
                    .textRenderer
                    .draw(I18n.translate("advancements.toast." + advancementInfo.getFrameType().getKey()), 30.0F, 7.0F, i | 0xFF000000);
                toastGui.getMinecraft().textRenderer.draw(advancementInfo.getTitle().getFormattedString(), 30.0F, 18.0F, -1);
            } else {
                int j = 1500;
                float f = 300.0F;
                if (l < 1500L) {
                    int k = MathHelper.floor(MathHelper.clamp((float)(1500L - l) / 300.0F, 0.0F, 1.0F) * 255.0F) << 24 | 67108864;
                    toastGui.getMinecraft()
                        .textRenderer
                        .draw(I18n.translate("advancements.toast." + advancementInfo.getFrameType().getKey()), 30.0F, 11.0F, i | k);
                } else {
                    int m = MathHelper.floor(MathHelper.clamp((float)(l - 1500L) / 300.0F, 0.0F, 1.0F) * 252.0F) << 24 | 67108864;
                    int n = 16 - list.size() * toastGui.getMinecraft().textRenderer.fontHeight / 2;

                    for (String string : list) {
                        toastGui.getMinecraft().textRenderer.draw(string, 30.0F, n, 16777215 | m);
                        n += toastGui.getMinecraft().textRenderer.fontHeight;
                    }
                }
            }

            if (!this.hasPlayedSound && l > 0L) {
                this.hasPlayedSound = true;
                if (advancementInfo.getFrameType() == FrameType.CHALLENGE) {
                    toastGui.getMinecraft().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
                }
            }

            Lighting.turnOnGui();
            toastGui.getMinecraft().getItemRenderer().renderGuiItem(null, advancementInfo.getIcon(), 8, 8);
            return l >= 5000L ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
        } else {
            return Toast.Visibility.HIDE;
        }
    }
}

