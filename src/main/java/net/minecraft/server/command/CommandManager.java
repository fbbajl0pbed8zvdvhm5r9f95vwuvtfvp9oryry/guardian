package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.command.BanCommand;
import net.minecraft.server.dedicated.command.BanIpCommand;
import net.minecraft.server.dedicated.command.BanListCommand;
import net.minecraft.server.dedicated.command.DeOpCommand;
import net.minecraft.server.dedicated.command.OpCommand;
import net.minecraft.server.dedicated.command.PardonCommand;
import net.minecraft.server.dedicated.command.PardonIpCommand;
import net.minecraft.server.dedicated.command.SaveAllCommand;
import net.minecraft.server.dedicated.command.SaveOffCommand;
import net.minecraft.server.dedicated.command.SaveOnCommand;
import net.minecraft.server.dedicated.command.StopCommand;
import net.minecraft.server.dedicated.command.WhitelistCommand;

public class CommandManager extends CommandRegistry implements CommandProvider {
    public CommandManager() {
        this.registerCommand(new TimeCommand());
        this.registerCommand(new GameModeCommand());
        this.registerCommand(new DefaultGameModeCommand());
        this.registerCommand(new KillCommand());
        this.registerCommand(new ToggleDownfallCommand());
        this.registerCommand(new ExperienceCommand());
        this.registerCommand(new TeleportCommand());
        this.registerCommand(new GiveCommand());
        this.registerCommand(new MeCommand());
        this.registerCommand(new SeedCommand());
        this.registerCommand(new HelpCommand());
        this.registerCommand(new DebugCommand());
        this.registerCommand(new MessageCommand());
        if (MinecraftServer.getServer().isDedicated()) {
            this.registerCommand(new OpCommand());
            this.registerCommand(new DeOpCommand());
            this.registerCommand(new StopCommand());
            this.registerCommand(new SaveAllCommand());
            this.registerCommand(new SaveOffCommand());
            this.registerCommand(new SaveOnCommand());
            this.registerCommand(new BanIpCommand());
            this.registerCommand(new PardonIpCommand());
            this.registerCommand(new BanCommand());
            this.registerCommand(new BanListCommand());
            this.registerCommand(new PardonCommand());
            this.registerCommand(new KickCommand());
            this.registerCommand(new ListCommand());
            this.registerCommand(new SayCommand());
            this.registerCommand(new WhitelistCommand());
        } else {
            this.registerCommand(new PublishCommand());
        }

        AbstractCommand.setCommandProvider(this);
    }

    @Override
    public void method_2767(CommandSource var1, int var2, String var3, Object... var4) {
        for (ServerPlayerEntity var6 : MinecraftServer.getServer().getPlayerManager().players) {
            if (var6 != var1 && MinecraftServer.getServer().getPlayerManager().canCheat(var6.username)) {
                var6.method_3331("§7§o[" + var1.getUsername() + ": " + var6.translate(var3, var4) + "]");
            }
        }

        if (var1 != MinecraftServer.getServer()) {
            MinecraftServer.field_3848.info("[" + var1.getUsername() + ": " + MinecraftServer.getServer().translate(var3, var4) + "]");
        }

        if ((var2 & 1) != 1) {
            var1.method_3331(var1.translate(var3, var4));
        }
    }
}

