package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Language;

@Environment(EnvType.CLIENT)
public class SleepingChatScreen extends ChatScreen {
    @Override
    public void init() {
        super.init();
        Language var1 = Language.getInstance();
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, this.height - 40, var1.translate("multiplayer.stopSleeping")));
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 1) {
            this.stopSleeping();
        } else if (var2 == 28) {
            String var3 = this.chatField.getText().trim();
            if (var3.length() > 0) {
                this.mc.playerEntity.method_1262(var3);
            }

            this.chatField.setText("");
            this.mc.inGameHud.getChatHud().resetScroll();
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
        ClientLoopbackPlayNetworkHandler var1 = this.mc.playerEntity.field_1667;
        var1.sendPacket(new ClientCommandC2SPacket(this.mc.playerEntity, 3));
    }
}

