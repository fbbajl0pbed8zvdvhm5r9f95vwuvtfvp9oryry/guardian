package net.minecraft.client.gui.toast;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementInfo;
import net.minecraft.advancement.FrameType;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class AdvancementToast implements Toast {
    private final Advancement advancement;

    public AdvancementToast(Advancement advancement) {
        this.advancement = advancement;
    }

    @Override
    public Toast.Visibility render(ToastGui toastGui, long l) {
        toastGui.getMinecraft().getTextureManager().bind(TOASTS_LOCATION);
        GlStateManager.color3f(1.0F, 1.0F, 1.0F);
        AdvancementInfo advancementInfo = this.advancement.getInfo();
        toastGui.drawTexture(0, 0, 0, 0, 160, 32);
        if (advancementInfo != null) {
            int i = advancementInfo.getFrameType() == FrameType.CHALLENGE ? -30465 : -256;
            toastGui.getMinecraft().textRenderer.draw(I18n.translate("advancements.toast." + advancementInfo.getFrameType().getKey()), 30, 7, i);
            toastGui.getMinecraft().textRenderer.draw(advancementInfo.getTitle().getFormattedString(), 30, 18, -1);
            Lighting.turnOnGui();
            toastGui.getMinecraft().getItemRenderer().renderGuiItem(null, new ItemStack(advancementInfo.getIcon()), 8, 8);
            return l >= 5000L ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
        } else {
            return Toast.Visibility.HIDE;
        }
    }
}

