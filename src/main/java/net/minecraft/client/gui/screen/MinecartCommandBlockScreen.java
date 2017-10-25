package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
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
        this.doneButton.active = !this.input.getText().trim().isEmpty();
        this.input.setText(this.getCommandExecutor().getCommand());
    }

    @Override
    protected void syncSettingsToServer(CommandExecutor commandExecutor, PacketByteBuf packetByteBuf) {
        packetByteBuf.writeByte(commandExecutor.getType());
        commandExecutor.writeInfo(packetByteBuf);
        packetByteBuf.writeString(this.input.getText());
        packetByteBuf.writeBoolean(commandExecutor.trackOutput());
        this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|AdvCmd", packetByteBuf));
    }
}

