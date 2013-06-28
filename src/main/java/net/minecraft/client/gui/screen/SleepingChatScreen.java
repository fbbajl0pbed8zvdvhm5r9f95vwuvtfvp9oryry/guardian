package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

@Environment(EnvType.CLIENT)
public class SleepingChatScreen extends ChatScreen {
    @Override
    public void init() {
        super.init();
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height - 40, I18n.method_5933("multiplayer.stopSleeping")));
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.stopSleeping();
        } else if (var2 == 28) {
            String var3 = this.chatField.getText().trim();
            if (var3.length() > 0) {
                this.client.field_3805.method_1262(var3);
            }

            this.chatField.setText("");
            this.client.inGameHud.getChatHud().resetScroll();
        } else {
            super.keyPressed(var1, var2);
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
        ClientLoopbackPlayNetworkHandler var1 = this.client.field_3805.field_1667;
        var1.sendPacket(new ClientCommandC2SPacket(this.client.field_3805, 3));
    }
}

