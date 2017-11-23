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
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(1, this.width / 2 - 100, this.height - 40, I18n.translate("multiplayer.stopSleeping")) {
            @Override
            public void click(double d, double e) {
                SleepingChatScreen.this.stopSleeping();
            }
        });
    }

    @Override
    public void close() {
        this.stopSleeping();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.stopSleeping();
        } else if (i == 257 || i == 335) {
            String string = this.chatField.getText().trim();
            if (!string.isEmpty()) {
                this.minecraft.player.sendChat(string);
            }

            this.chatField.setText("");
            this.minecraft.gui.getChat().resetScroll();
            return true;
        }

        return super.keyPressed(i, j, k);
    }

    private void stopSleeping() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.player.networkHandler;
        clientPlayNetworkHandler.sendPacket(new PlayerMovementActionC2SPacket(this.minecraft.player, PlayerMovementActionC2SPacket.Action.STOP_SLEEPING));
    }
}

