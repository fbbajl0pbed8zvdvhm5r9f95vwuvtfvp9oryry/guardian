package net.minecraft.client.gui.screen;

import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.command.CommandSuggestions;
import net.minecraft.client.command.CommandSuggestionsConsumer;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class CommandBlockMinecartScreen extends Screen implements CommandSuggestionsConsumer {
    private TextFieldWidget input;
    private TextFieldWidget output;
    private final CommandExecutor executor;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;
    private ButtonWidget toggleOutputButton;
    private boolean trackOutput;
    private CommandSuggestions suggestions;

    public CommandBlockMinecartScreen(CommandExecutor commandExecutor) {
        this.executor = commandExecutor;
    }

    @Override
    public void tick() {
        this.input.tick();
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.done")));
        this.cancelButton = this.addButton(new ButtonWidget(1, this.width / 2 + 4, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.cancel")));
        this.toggleOutputButton = this.addButton(new ButtonWidget(4, this.width / 2 + 150 - 20, 150, 20, 20, "O"));
        this.input = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 150, 50, 300, 20);
        this.input.setMaxLength(32500);
        this.input.setFocused(true);
        this.input.setText(this.executor.getCommand());
        this.output = new TextFieldWidget(3, this.textRenderer, this.width / 2 - 150, 150, 276, 20);
        this.output.setMaxLength(32500);
        this.output.setEditable(false);
        this.output.setText("-");
        this.trackOutput = this.executor.trackOutput();
        this.updateToggleOutputButton();
        this.doneButton.active = !this.input.getText().trim().isEmpty();
        this.suggestions = new CommandSuggestions(this.input, true) {
            @Nullable
            @Override
            public BlockPos getTargetPos() {
                return CommandBlockMinecartScreen.this.executor.getCommandSourceBlockPos();
            }
        };
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 1) {
                this.executor.setTrackOutput(this.trackOutput);
                this.minecraft.openScreen(null);
            } else if (buttonWidget.id == 0) {
                PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
                packetByteBuf.writeByte(this.executor.getType());
                this.executor.writeInfo(packetByteBuf);
                packetByteBuf.writeString(this.input.getText());
                packetByteBuf.writeBoolean(this.executor.trackOutput());
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|AdvCmd", packetByteBuf));
                if (!this.executor.trackOutput()) {
                    this.executor.setLastOutput(null);
                }

                this.minecraft.openScreen(null);
            } else if (buttonWidget.id == 4) {
                this.executor.setTrackOutput(!this.executor.trackOutput());
                this.updateToggleOutputButton();
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        this.suggestions.keyPressed();
        if (i == 15) {
            this.suggestions.useSuggestion();
        } else {
            this.suggestions.invalidate();
        }

        this.input.keyPressed(c, i);
        this.output.keyPressed(c, i);
        this.doneButton.active = !this.input.getText().trim().isEmpty();
        if (i == 28 || i == 156) {
            this.buttonClicked(this.doneButton);
        } else if (i == 1) {
            this.buttonClicked(this.cancelButton);
        }
    }

    @Override
    protected void mouseClicked(int i, int j, int k) {
        super.mouseClicked(i, j, k);
        this.input.mouseClicked(i, j, k);
        this.output.mouseClicked(i, j, k);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("advMode.setCommand"), this.width / 2, 20, 16777215);
        this.drawString(this.textRenderer, I18n.translate("advMode.command"), this.width / 2 - 150, 37, 10526880);
        this.input.render();
        int k = 75;
        int l = 0;
        this.drawString(this.textRenderer, I18n.translate("advMode.nearestPlayer"), this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.randomPlayer"), this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.allPlayers"), this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.allEntities"), this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, I18n.translate("advMode.self"), this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        this.drawString(this.textRenderer, "", this.width / 2 - 150, k + l++ * this.textRenderer.fontHeight, 10526880);
        if (!this.output.getText().isEmpty()) {
            k += l * this.textRenderer.fontHeight + 16;
            this.drawString(this.textRenderer, I18n.translate("advMode.previousOutput"), this.width / 2 - 150, k, 10526880);
            this.output.render();
        }

        super.render(i, j, f);
    }

    private void updateToggleOutputButton() {
        if (this.executor.trackOutput()) {
            this.toggleOutputButton.message = "O";
            if (this.executor.getLastOutput() != null) {
                this.output.setText(this.executor.getLastOutput().getString());
            }
        } else {
            this.toggleOutputButton.message = "X";
            this.output.setText("-");
        }
    }

    @Override
    public void accept(String... strings) {
        this.suggestions.acceptSuggestions(strings);
    }
}

