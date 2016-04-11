package net.minecraft.server.command.source;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandResults {
    private static final int TYPE_COUNT = CommandResults.Type.values().length;
    private static final String[] EMPTY = new String[TYPE_COUNT];
    private String[] lastSourceByType = EMPTY;
    private String[] lastObjectiveByType = EMPTY;

    public void add(MinecraftServer minecraftServer, final CommandSource commandSource, CommandResults.Type type, int i) {
        String string = this.lastSourceByType[type.getId()];
        if (string != null) {
            CommandSource commandSource2 = new CommandSource() {
                @Override
                public String getName() {
                    return commandSource.getName();
                }

                @Override
                public Text getDisplayName() {
                    return commandSource.getDisplayName();
                }

                @Override
                public void sendMessage(Text text) {
                    commandSource.sendMessage(text);
                }

                @Override
                public boolean canUseCommand(int i, String stringx) {
                    return true;
                }

                @Override
                public BlockPos getCommandSourceBlockPos() {
                    return commandSource.getCommandSourceBlockPos();
                }

                @Override
                public Vec3d getCommandSourcePos() {
                    return commandSource.getCommandSourcePos();
                }

                @Override
                public World getCommandSourceWorld() {
                    return commandSource.getCommandSourceWorld();
                }

                @Override
                public Entity asEntity() {
                    return commandSource.asEntity();
                }

                @Override
                public boolean sendCommandSuccessToOps() {
                    return commandSource.sendCommandSuccessToOps();
                }

                @Override
                public void addResult(CommandResults.Type type, int ix) {
                    commandSource.addResult(type, ix);
                }

                @Override
                public MinecraftServer getServer() {
                    return commandSource.getServer();
                }
            };

            String string2;
            try {
                string2 = AbstractCommand.parseEntityName(minecraftServer, commandSource2, string);
            } catch (EntityNotFoundException entityNotFoundException) {
                return;
            }

            String string3 = this.lastObjectiveByType[type.getId()];
            if (string3 != null) {
                Scoreboard scoreboard = commandSource.getCommandSourceWorld().getScoreboard();
                ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string3);
                if (scoreboardObjective != null) {
                    if (scoreboard.hasScore(string2, scoreboardObjective)) {
                        ScoreboardScore scoreboardScore = scoreboard.getScore(string2, scoreboardObjective);
                        scoreboardScore.set(i);
                    }
                }
            }
        }
    }

    public void readNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CommandStats", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("CommandStats");

            for (CommandResults.Type type : CommandResults.Type.values()) {
                String string = type.getName() + "Name";
                String string2 = type.getName() + "Objective";
                if (nbtCompound2.contains(string, 8) && nbtCompound2.contains(string2, 8)) {
                    String string3 = nbtCompound2.getString(string);
                    String string4 = nbtCompound2.getString(string2);
                    updateSourceAndObjective(this, type, string3, string4);
                }
            }
        }
    }

    public void writeNbt(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();

        for (CommandResults.Type type : CommandResults.Type.values()) {
            String string = this.lastSourceByType[type.getId()];
            String string2 = this.lastObjectiveByType[type.getId()];
            if (string != null && string2 != null) {
                nbtCompound2.putString(type.getName() + "Name", string);
                nbtCompound2.putString(type.getName() + "Objective", string2);
            }
        }

        if (!nbtCompound2.isEmpty()) {
            nbtCompound.put("CommandStats", nbtCompound2);
        }
    }

    public static void updateSourceAndObjective(CommandResults commandResults, CommandResults.Type type, @Nullable String string, @Nullable String string2) {
        if (string != null && !string.isEmpty() && string2 != null && !string2.isEmpty()) {
            if (commandResults.lastSourceByType == EMPTY || commandResults.lastObjectiveByType == EMPTY) {
                commandResults.lastSourceByType = new String[TYPE_COUNT];
                commandResults.lastObjectiveByType = new String[TYPE_COUNT];
            }

            commandResults.lastSourceByType[type.getId()] = string;
            commandResults.lastObjectiveByType[type.getId()] = string2;
        } else {
            clearSourceAndObjective(commandResults, type);
        }
    }

    private static void clearSourceAndObjective(CommandResults commandResults, CommandResults.Type type) {
        if (commandResults.lastSourceByType != EMPTY && commandResults.lastObjectiveByType != EMPTY) {
            commandResults.lastSourceByType[type.getId()] = null;
            commandResults.lastObjectiveByType[type.getId()] = null;
            boolean bl = true;

            for (CommandResults.Type type2 : CommandResults.Type.values()) {
                if (commandResults.lastSourceByType[type2.getId()] != null && commandResults.lastObjectiveByType[type2.getId()] != null) {
                    bl = false;
                    break;
                }
            }

            if (bl) {
                commandResults.lastSourceByType = EMPTY;
                commandResults.lastObjectiveByType = EMPTY;
            }
        }
    }

    public void copy(CommandResults commandResults) {
        for (CommandResults.Type type : CommandResults.Type.values()) {
            updateSourceAndObjective(this, type, commandResults.lastSourceByType[type.getId()], commandResults.lastObjectiveByType[type.getId()]);
        }
    }

    public enum Type {
        SUCCESS_COUNT(0, "SuccessCount"),
        AFFECTED_BLOCKS(1, "AffectedBlocks"),
        AFFECTED_ENTITIES(2, "AffectedEntities"),
        AFFECTED_ITEMS(3, "AffectedItems"),
        QUERY_RESULT(4, "QueryResult");

        final int id;
        final String name;

        Type(int i, String string) {
            this.id = i;
            this.name = string;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        public static String[] getNames() {
            String[] strings = new String[values().length];
            int i = 0;

            for (CommandResults.Type type : values()) {
                strings[i++] = type.getName();
            }

            return strings;
        }

        @Nullable
        public static CommandResults.Type byName(String string) {
            for (CommandResults.Type type : values()) {
                if (type.getName().equals(string)) {
                    return type;
                }
            }

            return null;
        }
    }
}

