package net.minecraft.client.gui.components.toasts;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.unlocks.PlayerUnlocksScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public class LevelUpToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/advancement");
    public static final int DISPLAY_TIME = 5000;
    private int level;
    private Toast.Visibility visibility;

    public LevelUpToast(int i) {
        this.level = i;
        this.visibility = Toast.Visibility.SHOW;
    }

    @Override
    public Toast.Visibility getWantedVisibility() {
        return this.visibility;
    }

    @Override
    public void update(ToastManager toastManager, long l) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        if (localPlayer != null) {
            this.level = localPlayer.experienceLevel;
        }

        if (this.visibility == Toast.Visibility.SHOW) {
            if (minecraft.screen instanceof PlayerUnlocksScreen) {
                this.visibility = Toast.Visibility.HIDE;
            } else {
                this.visibility = l >= 5000.0 * toastManager.getNotificationDisplayTimeMultiplier() ? Toast.Visibility.HIDE : Toast.Visibility.SHOW;
            }
        }
    }

    @Override
    public int width() {
        return 240;
    }

    @Override
    public void render(GuiGraphics guiGraphics, Font font, long l) {
        guiGraphics.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        guiGraphics.drawString(font, Component.translatableEscape("level.gained", this.level), 30, 7, -256, false);
        guiGraphics.drawString(font, Component.translatable("level.unlock_hint", Component.keybind("key.unlocks")), 30, 18, -1, false);
        guiGraphics.renderFakeItem(Items.EXPERIENCE_BOTTLE.getDefaultInstance(), 8, 8);
    }
}

