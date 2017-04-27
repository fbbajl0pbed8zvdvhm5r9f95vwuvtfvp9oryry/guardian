package net.minecraft.client.gui.screen;

import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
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
public class CommandBlockScreen extends Screen implements CommandSuggestionsConsumer {
    private TextFieldWidget input;
    private TextFieldWidget output;
    private final CommandBlockBlockEntity commandBlock;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;
    private ButtonWidget toggleOutputButton;
    private ButtonWidget modeButton;
    private ButtonWidget toggleConditionalButton;
    private ButtonWidget toggleRedstoneTriggeredButton;
    private boolean trackOutput;
    private CommandBlockBlockEntity.Mode mode = CommandBlockBlockEntity.Mode.REDSTONE;
    private CommandSuggestions suggestions;
    private boolean conditional;
    private boolean auto;

    public CommandBlockScreen(CommandBlockBlockEntity commandBlockBlockEntity) {
        this.commandBlock = commandBlockBlockEntity;
    }

    @Override
    public void tick() {
        this.input.tick();
    }

    @Override
    public void init() {
        final CommandExecutor commandExecutor = this.commandBlock.getCommandExecutor();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 4 - 150, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.done")));
        this.cancelButton = this.addButton(new ButtonWidget(1, this.width / 2 + 4, this.height / 4 + 120 + 12, 150, 20, I18n.translate("gui.cancel")));
        this.toggleOutputButton = this.addButton(new ButtonWidget(4, this.width / 2 + 150 - 20, 135, 20, 20, "O"));
        this.modeButton = this.addButton(new ButtonWidget(5, this.width / 2 - 50 - 100 - 4, 165, 100, 20, I18n.translate("advMode.mode.sequence")));
        this.toggleConditionalButton = this.addButton(new ButtonWidget(6, this.width / 2 - 50, 165, 100, 20, I18n.translate("advMode.mode.unconditional")));
        this.toggleRedstoneTriggeredButton = this.addButton(
            new ButtonWidget(7, this.width / 2 + 50 + 4, 165, 100, 20, I18n.translate("advMode.mode.redstoneTriggered"))
        );
        this.input = new TextFieldWidget(2, this.textRenderer, this.width / 2 - 150, 50, 300, 20);
        this.input.setMaxLength(32500);
        this.input.setFocused(true);
        this.output = new TextFieldWidget(3, this.textRenderer, this.width / 2 - 150, 135, 276, 20);
        this.output.setMaxLength(32500);
        this.output.setEditable(false);
        this.output.setText("-");
        this.doneButton.active = false;
        this.toggleOutputButton.active = false;
        this.modeButton.active = false;
        this.toggleConditionalButton.active = false;
        this.toggleRedstoneTriggeredButton.active = false;
        this.suggestions = new CommandSuggestions(this.input, true) {
            @Nullable
            @Override
            public BlockPos getTargetPos() {
                return commandExecutor.getCommandSourceBlockPos();
            }
        };
    }

    public void update() {
        CommandExecutor commandExecutor = this.commandBlock.getCommandExecutor();
        this.input.setText(commandExecutor.getCommand());
        this.trackOutput = commandExecutor.trackOutput();
        this.mode = this.commandBlock.getMode();
        this.conditional = this.commandBlock.isConditional();
        this.auto = this.commandBlock.isAuto();
        this.updateToggleOutputButton();
        this.updateModeButton();
        this.updateConditional();
        this.updateRedstoneTriggered();
        this.doneButton.active = true;
        this.toggleOutputButton.active = true;
        this.modeButton.active = true;
        this.toggleConditionalButton.active = true;
        this.toggleRedstoneTriggeredButton.active = true;
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            CommandExecutor commandExecutor = this.commandBlock.getCommandExecutor();
            if (buttonWidget.id == 1) {
                commandExecutor.setTrackOutput(this.trackOutput);
                this.minecraft.openScreen(null);
            } else if (buttonWidget.id == 0) {
                PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
                commandExecutor.writeInfo(packetByteBuf);
                packetByteBuf.writeString(this.input.getText());
                packetByteBuf.writeBoolean(commandExecutor.trackOutput());
                packetByteBuf.writeString(this.mode.name());
                packetByteBuf.writeBoolean(this.conditional);
                packetByteBuf.writeBoolean(this.auto);
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|AutoCmd", packetByteBuf));
                if (!commandExecutor.trackOutput()) {
                    commandExecutor.setLastOutput(null);
                }

                this.minecraft.openScreen(null);
            } else if (buttonWidget.id == 4) {
                commandExecutor.setTrackOutput(!commandExecutor.trackOutput());
                this.updateToggleOutputButton();
            } else if (buttonWidget.id == 5) {
                this.updateMode();
                this.updateModeButton();
            } else if (buttonWidget.id == 6) {
                this.conditional = !this.conditional;
                this.updateConditional();
            } else if (buttonWidget.id == 7) {
                this.auto = !this.auto;
                this.updateRedstoneTriggered();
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
            k += l * this.textRenderer.fontHeight + 1;
            this.drawString(this.textRenderer, I18n.translate("advMode.previousOutput"), this.width / 2 - 150, k, 10526880);
            this.output.render();
        }

        super.render(i, j, f);
    }

    private void updateToggleOutputButton() {
        CommandExecutor commandExecutor = this.commandBlock.getCommandExecutor();
        if (commandExecutor.trackOutput()) {
            this.toggleOutputButton.message = "O";
            if (commandExecutor.getLastOutput() != null) {
                this.output.setText(commandExecutor.getLastOutput().getString());
            }
        } else {
            this.toggleOutputButton.message = "X";
            this.output.setText("-");
        }
    }

    private void updateModeButton() {
        switch (this.mode) {
            case SEQUENCE:
                this.modeButton.message = I18n.translate("advMode.mode.sequence");
                break;
            case AUTO:
                this.modeButton.message = I18n.translate("advMode.mode.auto");
                break;
            case REDSTONE:
                this.modeButton.message = I18n.translate("advMode.mode.redstone");
        }
    }

    private void updateMode() {
        switch (this.mode) {
            case SEQUENCE:
                this.mode = CommandBlockBlockEntity.Mode.AUTO;
                break;
            case AUTO:
                this.mode = CommandBlockBlockEntity.Mode.REDSTONE;
                break;
            case REDSTONE:
                this.mode = CommandBlockBlockEntity.Mode.SEQUENCE;
        }
    }

    private void updateConditional() {
        if (this.conditional) {
            this.toggleConditionalButton.message = I18n.translate("advMode.mode.conditional");
        } else {
            this.toggleConditionalButton.message = I18n.translate("advMode.mode.unconditional");
        }
    }

    private void updateRedstoneTriggered() {
        if (this.auto) {
            this.toggleRedstoneTriggeredButton.message = I18n.translate("advMode.mode.autoexec.bat");
        } else {
            this.toggleRedstoneTriggeredButton.message = I18n.translate("advMode.mode.redstoneTriggered");
        }
    }

    @Override
    public void accept(String... strings) {
        this.suggestions.acceptSuggestions(strings);
    }
}

