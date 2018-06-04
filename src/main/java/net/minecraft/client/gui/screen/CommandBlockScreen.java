package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.server.command.source.CommandExecutor;

@Environment(EnvType.CLIENT)
public class CommandBlockScreen extends CommandBlockMinecartScreen {
    private final CommandBlockBlockEntity commandBlock;
    private ButtonWidget modeButton;
    private ButtonWidget toggleConditionalButton;
    private ButtonWidget toggleRedstoneTriggeredButton;
    private CommandBlockBlockEntity.Mode mode = CommandBlockBlockEntity.Mode.REDSTONE;
    private boolean conditional;
    private boolean auto;

    public CommandBlockScreen(CommandBlockBlockEntity commandBlockBlockEntity) {
        this.commandBlock = commandBlockBlockEntity;
    }

    @Override
    CommandExecutor getCommandExecutor() {
        return this.commandBlock.getCommandExecutor();
    }

    @Override
    int getPrevY() {
        return 135;
    }

    @Override
    protected void init() {
        super.init();
        this.modeButton = this.addButton(new ButtonWidget(5, this.width / 2 - 50 - 100 - 4, 165, 100, 20, I18n.translate("advMode.mode.sequence")) {
            @Override
            public void click(double d, double e) {
                CommandBlockScreen.this.updateMode();
                CommandBlockScreen.this.updateModeButton();
            }
        });
        this.toggleConditionalButton = this.addButton(new ButtonWidget(6, this.width / 2 - 50, 165, 100, 20, I18n.translate("advMode.mode.unconditional")) {
            @Override
            public void click(double d, double e) {
                CommandBlockScreen.this.conditional = !CommandBlockScreen.this.conditional;
                CommandBlockScreen.this.updateConditional();
            }
        });
        this.toggleRedstoneTriggeredButton = this.addButton(
            new ButtonWidget(7, this.width / 2 + 50 + 4, 165, 100, 20, I18n.translate("advMode.mode.redstoneTriggered")) {
                @Override
                public void click(double d, double e) {
                    CommandBlockScreen.this.auto = !CommandBlockScreen.this.auto;
                    CommandBlockScreen.this.updateRedstoneTriggered();
                }
            }
        );
        this.doneButton.active = false;
        this.toggleOutputButton.active = false;
        this.modeButton.active = false;
        this.toggleConditionalButton.active = false;
        this.toggleRedstoneTriggeredButton.active = false;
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
    public void resize(Minecraft minecraft, int i, int j) {
        super.resize(minecraft, i, j);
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
    protected void syncSettingsToServer(CommandExecutor commandExecutor, PacketByteBuf packetByteBuf) {
        commandExecutor.writeInfo(packetByteBuf);
        packetByteBuf.writeString(this.input.getText());
        packetByteBuf.writeBoolean(commandExecutor.trackOutput());
        packetByteBuf.writeString(this.mode.name());
        packetByteBuf.writeBoolean(this.conditional);
        packetByteBuf.writeBoolean(this.auto);
        this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|AutoCmd", packetByteBuf));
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
}

