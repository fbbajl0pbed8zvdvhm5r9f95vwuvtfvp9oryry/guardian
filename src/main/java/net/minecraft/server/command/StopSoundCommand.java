package net.minecraft.server.command;

import io.netty.buffer.Unpooled;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public class StopSoundCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "stopsound";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.stopsound.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings.length <= 3) {
            int i = 0;
            ServerPlayerEntity serverPlayerEntity = parsePlayer(minecraftServer, commandSource, strings[i++]);
            String string = "";
            String string2 = "";
            if (strings.length >= 2) {
                String string3 = strings[i++];
                SoundCategory soundCategory = SoundCategory.byName(string3);
                if (soundCategory == null) {
                    throw new CommandException("commands.stopsound.unknownSoundSource", string3);
                }

                string = soundCategory.getName();
            }

            if (strings.length == 3) {
                string2 = strings[i++];
            }

            PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
            packetByteBuf.writeString(string);
            packetByteBuf.writeString(string2);
            serverPlayerEntity.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|StopSound", packetByteBuf));
            if (string.isEmpty() && string2.isEmpty()) {
                sendSuccess(commandSource, this, "commands.stopsound.success.all", serverPlayerEntity.getName());
            } else if (string2.isEmpty()) {
                sendSuccess(commandSource, this, "commands.stopsound.success.soundSource", string, serverPlayerEntity.getName());
            } else {
                sendSuccess(commandSource, this, "commands.stopsound.success.individualSound", string2, string, serverPlayerEntity.getName());
            }
        } else {
            throw new IncorrectUsageException(this.getUsage(commandSource));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else if (strings.length == 2) {
            return suggestMatching(strings, SoundCategory.getNames());
        } else {
            return strings.length == 3 ? suggestMatching(strings, SoundEvent.REGISTRY.keySet()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

