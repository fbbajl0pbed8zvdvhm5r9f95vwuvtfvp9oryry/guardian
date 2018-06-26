package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.network.packet.c2s.play.CommandBlockMinecartC2SPacket;
import net.minecraft.server.command.source.CommandExecutor;

@Environment(EnvType.CLIENT)
public class MinecartCommandBlockScreen extends CommandBlockMinecartScreen {
    private final CommandExecutor commandExecutor;

    public MinecartCommandBlockScreen(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @Override
    public CommandExecutor getCommandExecutor() {
        return this.commandExecutor;
    }

    @Override
    int getPrevY() {
        return 150;
    }

    @Override
    protected void init() {
        super.init();
        this.trackOutput = this.getCommandExecutor().trackOutput();
        this.updateToggleOutputButton();
        this.input.setText(this.getCommandExecutor().getCommand());
    }

    @Override
    protected void syncSettingsToServer(CommandExecutor commandExecutor) {
        if (commandExecutor instanceof CommandBlockMinecartEntity.CommandBlockExecutor) {
            CommandBlockMinecartEntity.CommandBlockExecutor commandBlockExecutor = (CommandBlockMinecartEntity.CommandBlockExecutor)commandExecutor;
            this.minecraft
                .getNetworkHandler()
                .sendPacket(
                    new CommandBlockMinecartC2SPacket(commandBlockExecutor.getMinecart().getNetworkId(), this.input.getText(), commandExecutor.trackOutput())
                );
        }
    }
}

