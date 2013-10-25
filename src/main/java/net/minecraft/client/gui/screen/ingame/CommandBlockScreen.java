package net.minecraft.client.gui.screen.ingame;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.CommandBlockExecutor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CommandBlockScreen extends Screen {
    private static final Logger LOGGER = LogManager.getLogger();
    private TextFieldWidget input;
    private TextFieldWidget output;
    private final CommandBlockExecutor executor;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;

    public CommandBlockScreen(CommandBlockExecutor var1) {
        this.executor = var1;
    }

    @Override
    public void method_21936() {
        this.input.tick();
    }

    @Override
    public void method_21947() {
        Keyboard.enableRepeatEvents(true);
        this.field_22537.clear();
        this.field_22537
            .add(this.doneButton = new ButtonWidget(0, this.field_22535 / 2 - 4 - 150, this.field_22536 / 4 + 120 + 12, 150, 20, I18n.translate("gui.done")));
        this.field_22537
            .add(this.cancelButton = new ButtonWidget(1, this.field_22535 / 2 + 4, this.field_22536 / 4 + 120 + 12, 150, 20, I18n.translate("gui.cancel")));
        this.input = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 150, 50, 300, 20);
        this.input.setMaxLength(32767);
        this.input.setFocused(true);
        this.input.setText(this.executor.getCommand());
        this.output = new TextFieldWidget(this.field_22540, this.field_22535 / 2 - 150, 135, 300, 20);
        this.output.setMaxLength(32767);
        this.output.setEditable(false);
        this.output.setText(this.executor.getCommand());
        if (this.executor.getLastOutput() != null) {
            this.output.setText(this.executor.getLastOutput().asUnformattedString());
        }

        this.doneButton.field_22511 = this.input.getText().trim().length() > 0;
    }

    @Override
    public void method_21933() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.field_22511) {
            if (var1.id == 1) {
                this.field_22534.setScreen(null);
            } else if (var1.id == 0) {
                PacketByteBuf var2 = new PacketByteBuf(Unpooled.buffer());

                try {
                    var2.writeByte(this.executor.getType());
                    this.executor.writeEntityId(var2);
                    var2.method_7423(this.input.getText());
                    this.field_22534.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|AdvCdm", var2));
                } catch (Exception var7) {
                    LOGGER.error("Couldn't send command block info", var7);
                } finally {
                    var2.release();
                }

                this.field_22534.setScreen(null);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        this.input.keyPressed(var1, var2);
        this.output.keyPressed(var1, var2);
        this.doneButton.field_22511 = this.input.getText().trim().length() > 0;
        if (var2 == 28 || var2 == 156) {
            this.method_21930(this.doneButton);
        } else if (var2 == 1) {
            this.method_21930(this.cancelButton);
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.input.mouseClicked(var1, var2, var3);
        this.output.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("advMode.setCommand"), this.field_22535 / 2, 20, 16777215);
        this.method_21884(this.field_22540, I18n.translate("advMode.command"), this.field_22535 / 2 - 150, 37, 10526880);
        this.input.render();
        int var4 = 75;
        int var5 = 0;
        this.method_21884(
            this.field_22540, I18n.translate("advMode.nearestPlayer"), this.field_22535 / 2 - 150, var4 + var5++ * this.field_22540.fontHeight, 10526880
        );
        this.method_21884(
            this.field_22540, I18n.translate("advMode.randomPlayer"), this.field_22535 / 2 - 150, var4 + var5++ * this.field_22540.fontHeight, 10526880
        );
        this.method_21884(
            this.field_22540, I18n.translate("advMode.allPlayers"), this.field_22535 / 2 - 150, var4 + var5++ * this.field_22540.fontHeight, 10526880
        );
        if (this.output.getText().length() > 0) {
            var4 += var5 * this.field_22540.fontHeight + 20;
            this.method_21884(this.field_22540, I18n.translate("advMode.previousOutput"), this.field_22535 / 2 - 150, var4, 10526880);
            this.output.render();
        }

        super.method_21925(var1, var2, var3);
    }
}

