package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;

@Environment(EnvType.CLIENT)
public class SleepingChatScreen extends ChatScreen {
    @Override
    public void init() {
        super.init();
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height - 40, I18n.translate("multiplayer.stopSleeping")));
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 1) {
            this.stopSleeping();
        } else if (i != 28 && i != 156) {
            super.keyPressed(c, i);
        } else {
            String string = this.chatField.getText().trim();
            if (!string.isEmpty()) {
                this.minecraft.player.sendChat(string);
            }

            this.chatField.setText("");
            this.minecraft.gui.getChat().resetScroll();
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.id == 1) {
            this.stopSleeping();
        } else {
            super.buttonClicked(buttonWidget);
        }
    }

    private void stopSleeping() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.player.networkHandler;
        clientPlayNetworkHandler.sendPacket(new PlayerMovementActionC2SPacket(this.minecraft.player, PlayerMovementActionC2SPacket.Action.STOP_SLEEPING));
    }
}

