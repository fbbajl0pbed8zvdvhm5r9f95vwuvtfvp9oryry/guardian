package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SummonCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "summon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.summon.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.summon.usage");
        }

        String string = strings[0];
        BlockPos blockPos = commandSource.getCommandSourceBlockPos();
        Vec3d vec3d = commandSource.getCommandSourcePos();
        double d = vec3d.x;
        double e = vec3d.y;
        double f = vec3d.z;
        if (strings.length >= 4) {
            d = parseCoordinate(d, strings[1], true);
            e = parseCoordinate(e, strings[2], false);
            f = parseCoordinate(f, strings[3], true);
            blockPos = new BlockPos(d, e, f);
        }

        World world = commandSource.getCommandSourceWorld();
        if (!world.isChunkLoaded(blockPos)) {
            throw new CommandException("commands.summon.outOfWorld");
        }

        if ("LightningBolt".equals(string)) {
            world.addGlobalEntity(new LightningBoltEntity(world, d, e, f, false));
            sendSuccess(commandSource, this, "commands.summon.success");
        } else {
            NbtCompound nbtCompound = new NbtCompound();
            boolean bl = false;
            if (strings.length >= 5) {
                Text text = parseText(commandSource, strings, 4);

                try {
                    nbtCompound = SnbtParser.parse(text.getString());
                    bl = true;
                } catch (NbtException nbtException) {
                    throw new CommandException("commands.summon.tagError", nbtException.getMessage());
                }
            }

            nbtCompound.putString("id", string);

            Entity entity;
            try {
                entity = Entities.create(nbtCompound, world);
            } catch (RuntimeException runtimeException) {
                throw new CommandException("commands.summon.failed");
            }

            if (entity == null) {
                throw new CommandException("commands.summon.failed");
            }

            entity.setPositionAndAngles(d, e, f, entity.yaw, entity.pitch);
            if (!bl && entity instanceof MobEntity) {
                ((MobEntity)entity).initialize(world.getLocalDifficulty(new BlockPos(entity)), null);
            }

            if (!world.addEntity(entity)) {
                throw new CommandException("commands.summon.failed");
            }

            Entity entity2 = entity;

            for (NbtCompound nbtCompound2 = nbtCompound;
                entity2 != null && nbtCompound2.contains("Riding", 10);
                nbtCompound2 = nbtCompound2.getCompound("Riding")
            ) {
                Entity entity3 = Entities.create(nbtCompound2.getCompound("Riding"), world);
                if (entity3 != null) {
                    entity3.setPositionAndAngles(d, e, f, entity3.yaw, entity3.pitch);
                    world.addEntity(entity3);
                    entity2.startRiding(entity3);
                }

                entity2 = entity3;
            }

            sendSuccess(commandSource, this, "commands.summon.success");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, Entities.getKeys());
        } else {
            return strings.length > 1 && strings.length <= 4 ? suggestCoordinate(strings, 1, blockPos) : null;
        }
    }
}

