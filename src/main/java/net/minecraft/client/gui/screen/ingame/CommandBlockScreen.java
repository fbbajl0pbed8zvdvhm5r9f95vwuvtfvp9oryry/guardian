package net.minecraft.client.gui.screen.ingame;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CommandBlockScreen extends Screen {
    private TextFieldWidget input;
    private final CommandBlockBlockEntity field_5119;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;

    public CommandBlockScreen(CommandBlockBlockEntity var1) {
        this.field_5119 = var1;
    }

    @Override
    public void tick() {
        this.input.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("gui.done")));
        this.buttons.add(this.cancelButton = new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.input = new TextFieldWidget(this.textRenderer, this.width / 2 - 150, 60, 300, 20);
        this.input.setMaxLength(32767);
        this.input.setFocused(true);
        this.input.setText(this.field_5119.method_4208());
        this.doneButton.active = this.input.getText().trim().length() > 0;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.mc.openScreen(null);
            } else if (var1.id == 0) {
                String var2 = "MC|AdvCdm";
                ByteArrayOutputStream var3 = new ByteArrayOutputStream();
                DataOutputStream var4 = new DataOutputStream(var3);

                try {
                    var4.writeInt(this.field_5119.x);
                    var4.writeInt(this.field_5119.y);
                    var4.writeInt(this.field_5119.z);
                    Packet.putString(this.input.getText(), var4);
                    this.mc.method_2960().sendPacket(new CustomPayloadC2SPacket(var2, var3.toByteArray()));
                } catch (Exception var6) {
                    var6.printStackTrace();
                }

                this.mc.openScreen(null);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.input.keyPressed(var1, var2);
        this.doneButton.active = this.input.getText().trim().length() > 0;
        if (var2 == 28 || var1 == '\r') {
            this.buttonClicked(this.doneButton);
        } else if (var2 == 1) {
            this.buttonClicked(this.cancelButton);
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.input.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("advMode.setCommand"), this.width / 2, this.height / 4 - 60 + 20, 16777215);
        this.drawWithShadow(this.textRenderer, var4.translate("advMode.command"), this.width / 2 - 150, 47, 10526880);
        this.drawWithShadow(this.textRenderer, var4.translate("advMode.nearestPlayer"), this.width / 2 - 150, 97, 10526880);
        this.drawWithShadow(this.textRenderer, var4.translate("advMode.randomPlayer"), this.width / 2 - 150, 108, 10526880);
        this.drawWithShadow(this.textRenderer, var4.translate("advMode.allPlayers"), this.width / 2 - 150, 119, 10526880);
        this.input.render();
        super.render(var1, var2, var3);
    }
}

