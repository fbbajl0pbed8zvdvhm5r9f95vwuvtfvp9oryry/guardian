package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket__Action;

@Environment(EnvType.CLIENT)
public class SleepingChatScreen extends ChatScreen {
    @Override
    public void init() {
        super.init();
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height - 40, I18n.translate("multiplayer.stopSleeping")));
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.stopSleeping();
        } else if (var2 != 28 && var2 != 156) {
            super.keyPressed(var1, var2);
        } else {
            String var3 = this.chatField.getText().trim();
            if (!var3.isEmpty()) {
                this.minecraft.player.sendChat(var3);
            }

            this.chatField.setText("");
            this.minecraft.gui.getChat().resetScroll();
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 1) {
            this.stopSleeping();
        } else {
            super.buttonClicked(var1);
        }
    }

    private void stopSleeping() {
        ClientPlayNetworkHandler var1 = this.minecraft.player.networkHandler;
        var1.sendPacket(new PlayerMovementActionC2SPacket(this.minecraft.player, PlayerMovementActionC2SPacket__Action.STOP_SLEEPING));
    }
}

