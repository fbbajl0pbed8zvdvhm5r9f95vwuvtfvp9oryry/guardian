package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class AdvancementCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "advancement";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.advancement.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.advancement.usage");
        }

        AdvancementCommand.Action action = AdvancementCommand.Action.byId(strings[0]);
        if (action != null) {
            if (strings.length < 3) {
                throw action.commandUsageException();
            }

            ServerPlayerEntity serverPlayerEntity = parsePlayer(minecraftServer, commandSource, strings[1]);
            AdvancementCommand.Mode mode = AdvancementCommand.Mode.byId(strings[2]);
            if (mode == null) {
                throw action.commandUsageException();
            }

            this.run(minecraftServer, commandSource, strings, serverPlayerEntity, action, mode);
        } else {
            if (!"test".equals(strings[0])) {
                throw new IncorrectUsageException("commands.advancement.usage");
            }

            if (strings.length == 3) {
                this.test(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]));
            } else {
                if (strings.length != 4) {
                    throw new IncorrectUsageException("commands.advancement.test.usage");
                }

                this.test(commandSource, parsePlayer(minecraftServer, commandSource, strings[1]), parseAdvancement(minecraftServer, strings[2]), strings[3]);
            }
        }
    }

    private void run(
        MinecraftServer minecraftServer,
        CommandSource commandSource,
        String[] strings,
        ServerPlayerEntity serverPlayerEntity,
        AdvancementCommand.Action action,
        AdvancementCommand.Mode mode
    ) throws CommandException {
        if (mode == AdvancementCommand.Mode.EVERYTHING) {
            if (strings.length == 3) {
                int i = action.run(serverPlayerEntity, minecraftServer.getAdvancements().getAll());
                if (i == 0) {
                    throw mode.commandFailedException(action, serverPlayerEntity.getName());
                }

                mode.sendSuccess(commandSource, this, action, serverPlayerEntity.getName(), i);
            } else {
                throw mode.commandUsageException(action);
            }
        } else {
            if (strings.length < 4) {
                throw mode.commandUsageException(action);
            }

            Advancement advancement = parseAdvancement(minecraftServer, strings[3]);
            if (mode == AdvancementCommand.Mode.ONLY && strings.length == 5) {
                String string = strings[4];
                if (!advancement.getCriteria().keySet().contains(string)) {
                    throw new CommandException("commands.advancement.criterionNotFound", advancement.getId(), strings[4]);
                }

                if (!action.runCriterion(serverPlayerEntity, advancement, string)) {
                    throw new CommandException(action.translationKey + ".criterion.failed", advancement.getId(), serverPlayerEntity.getName(), string);
                }

                sendSuccess(commandSource, this, action.translationKey + ".criterion.success", advancement.getId(), serverPlayerEntity.getName(), string);
            } else {
                if (strings.length != 4) {
                    throw mode.commandUsageException(action);
                }

                List<Advancement> list = this.collectAdvancements(advancement, mode);
                int j = action.run(serverPlayerEntity, list);
                if (j == 0) {
                    throw mode.commandFailedException(action, advancement.getId(), serverPlayerEntity.getName());
                }

                mode.sendSuccess(commandSource, this, action, advancement.getId(), serverPlayerEntity.getName(), j);
            }
        }
    }

    private void collectAdvancements(Advancement advancement, List<Advancement> list) {
        for (Advancement advancement2 : advancement.getChildren()) {
            list.add(advancement2);
            this.collectAdvancements(advancement2, list);
        }
    }

    private List<Advancement> collectAdvancements(Advancement advancement, AdvancementCommand.Mode mode) {
        List<Advancement> list = Lists.newArrayList();
        if (mode.parents) {
            for (Advancement advancement2 = advancement.getParent(); advancement2 != null; advancement2 = advancement2.getParent()) {
                list.add(advancement2);
            }
        }

        list.add(advancement);
        if (mode.children) {
            this.collectAdvancements(advancement, list);
        }

        return list;
    }

    private void test(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) throws CommandException {
        PlayerAdvancements playerAdvancements = serverPlayerEntity.getAdvancements();
        CriterionProgress criterionProgress = playerAdvancements.getProgress(advancement).getCriterion(string);
        if (criterionProgress == null) {
            throw new CommandException("commands.advancement.criterionNotFound", advancement.getId(), string);
        }

        if (!criterionProgress.isComplete()) {
            throw new CommandException("commands.advancement.test.criterion.notDone", serverPlayerEntity.getName(), advancement.getId(), string);
        }

        sendSuccess(commandSource, this, "commands.advancement.test.criterion.success", serverPlayerEntity.getName(), advancement.getId(), string);
    }

    private void test(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, Advancement advancement) throws CommandException {
        AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
        if (!advancementProgress.isComplete()) {
            throw new CommandException("commands.advancement.test.advancement.notDone", serverPlayerEntity.getName(), advancement.getId());
        }

        sendSuccess(commandSource, this, "commands.advancement.test.advancement.success", serverPlayerEntity.getName(), advancement.getId());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "grant", "revoke", "test");
        }

        AdvancementCommand.Action action = AdvancementCommand.Action.byId(strings[0]);
        if (action != null) {
            if (strings.length == 2) {
                return suggestMatching(strings, minecraftServer.getPlayerNames());
            }

            if (strings.length == 3) {
                return suggestMatching(strings, AdvancementCommand.Mode.IDS);
            }

            AdvancementCommand.Mode mode = AdvancementCommand.Mode.byId(strings[2]);
            if (mode != null && mode != AdvancementCommand.Mode.EVERYTHING) {
                if (strings.length == 4) {
                    return suggestMatching(strings, this.getAllAdvancements(minecraftServer));
                }

                if (strings.length == 5 && mode == AdvancementCommand.Mode.ONLY) {
                    Advancement advancement = minecraftServer.getAdvancements().get(new Identifier(strings[3]));
                    if (advancement != null) {
                        return suggestMatching(strings, advancement.getCriteria().keySet());
                    }
                }
            }
        }

        if ("test".equals(strings[0])) {
            if (strings.length == 2) {
                return suggestMatching(strings, minecraftServer.getPlayerNames());
            }

            if (strings.length == 3) {
                return suggestMatching(strings, this.getAllAdvancements(minecraftServer));
            }

            if (strings.length == 4) {
                Advancement advancement2 = minecraftServer.getAdvancements().get(new Identifier(strings[2]));
                if (advancement2 != null) {
                    return suggestMatching(strings, advancement2.getCriteria().keySet());
                }
            }
        }

        return Collections.emptyList();
    }

    private List<String> getAllAdvancements(MinecraftServer minecraftServer) {
        List<String> list = Lists.newArrayList();

        for (Advancement advancement : minecraftServer.getAdvancements().getAll()) {
            list.add(advancement.getId().toString());
        }

        return list;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return strings.length > 1 && ("grant".equals(strings[0]) || "revoke".equals(strings[0]) || "test".equals(strings[0])) && i == 1;
    }

    public static Advancement parseAdvancement(MinecraftServer minecraftServer, String string) throws CommandException {
        Advancement advancement = minecraftServer.getAdvancements().get(new Identifier(string));
        if (advancement == null) {
            throw new CommandException("commands.advancement.advancementNotFound", string);
        } else {
            return advancement;
        }
    }

    enum Action {
        GRANT("grant") {
            @Override
            protected boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
                if (advancementProgress.isComplete()) {
                    return false;
                }

                for (String string : advancementProgress.getIncompleteCriteria()) {
                    serverPlayerEntity.getAdvancements().award(advancement, string);
                }

                return true;
            }

            @Override
            protected boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) {
                return serverPlayerEntity.getAdvancements().award(advancement, string);
            }
        },
        REVOKE("revoke") {
            @Override
            protected boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
                if (!advancementProgress.hasProgress()) {
                    return false;
                }

                for (String string : advancementProgress.getCompleteCriteria()) {
                    serverPlayerEntity.getAdvancements().revoke(advancement, string);
                }

                return true;
            }

            @Override
            protected boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) {
                return serverPlayerEntity.getAdvancements().revoke(advancement, string);
            }
        };

        final String id;
        final String translationKey;

        Action(String string) {
            this.id = string;
            this.translationKey = "commands.advancement." + string;
        }

        @Nullable
        static AdvancementCommand.Action byId(String string) {
            for (AdvancementCommand.Action action : values()) {
                if (action.id.equals(string)) {
                    return action;
                }
            }

            return null;
        }

        CommandException commandUsageException() {
            return new CommandException(this.translationKey + ".usage");
        }

        public int run(ServerPlayerEntity serverPlayerEntity, Iterable<Advancement> iterable) {
            int i = 0;

            for (Advancement advancement : iterable) {
                if (this.run(serverPlayerEntity, advancement)) {
                    i++;
                }
            }

            return i;
        }

        protected abstract boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement);

        protected abstract boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string);
    }

    enum Mode {
        ONLY("only", false, false),
        THROUGH("through", true, true),
        FROM("from", false, true),
        UNTIL("until", true, false),
        EVERYTHING("everything", true, true);

        static final String[] IDS = new String[values().length];
        final String id;
        final boolean parents;
        final boolean children;

        Mode(String string, boolean bl, boolean bl2) {
            this.id = string;
            this.parents = bl;
            this.children = bl2;
        }

        CommandException commandFailedException(AdvancementCommand.Action action, Object... objects) {
            return new CommandException(action.translationKey + "." + this.id + ".failed", objects);
        }

        CommandException commandUsageException(AdvancementCommand.Action action) {
            return new CommandException(action.translationKey + "." + this.id + ".usage");
        }

        void sendSuccess(CommandSource commandSource, AdvancementCommand advancementCommand, AdvancementCommand.Action action, Object... objects) {
            AbstractCommand.sendSuccess(commandSource, advancementCommand, action.translationKey + "." + this.id + ".success", objects);
        }

        @Nullable
        static AdvancementCommand.Mode byId(String string) {
            for (AdvancementCommand.Mode mode : values()) {
                if (mode.id.equals(string)) {
                    return mode;
                }
            }

            return null;
        }

        static {
            for (int i = 0; i < values().length; i++) {
                IDS[i] = values()[i].id;
            }
        }
    }
}

