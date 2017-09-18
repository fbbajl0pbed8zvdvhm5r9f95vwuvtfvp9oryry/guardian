package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancement.AdvancementFile;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.SimpleAdvancement;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class AchievementCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "advancement";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource source) {
        return "commands.advancement.usage";
    }

    @Override
    public void method_3279(MinecraftServer minecraftServer, CommandSource commandSource, String[] args) throws CommandException {
        if (args.length < 1) {
            throw new IncorrectUsageException("commands.advancement.usage");
        }

        AchievementCommand.class_3293 enum_ = AchievementCommand.class_3293.method_14656(args[0]);
        if (enum_ != null) {
            if (args.length < 3) {
                throw enum_.method_14655();
            }

            ServerPlayerEntity serverPlayerEntity = method_4639(minecraftServer, commandSource, args[1]);
            AchievementCommand.class_3294 enum_2 = AchievementCommand.class_3294.method_14663(args[2]);
            if (enum_2 == null) {
                throw enum_.method_14655();
            }

            this.method_14653(minecraftServer, commandSource, args, serverPlayerEntity, enum_, enum_2);
        } else {
            if (!"test".equals(args[0])) {
                throw new IncorrectUsageException("commands.advancement.usage");
            }

            if (args.length == 3) {
                this.method_14648(commandSource, method_4639(minecraftServer, commandSource, args[1]), method_14654(minecraftServer, args[2]));
            } else {
                if (args.length != 4) {
                    throw new IncorrectUsageException("commands.advancement.test.usage");
                }

                this.method_14649(commandSource, method_4639(minecraftServer, commandSource, args[1]), method_14654(minecraftServer, args[2]), args[3]);
            }
        }
    }

    private void method_14653(
        MinecraftServer minecraftServer,
        CommandSource commandSource,
        String[] strings,
        ServerPlayerEntity serverPlayerEntity,
        AchievementCommand.class_3293 enum_,
        AchievementCommand.class_3294 enum_2
    ) throws CommandException {
        if (enum_2 == AchievementCommand.class_3294.EVERYTHING) {
            if (strings.length == 3) {
                int i = enum_.method_14659(serverPlayerEntity, minecraftServer.method_14910().method_14940());
                if (i == 0) {
                    throw enum_2.method_14662(enum_, serverPlayerEntity.getTranslationKey());
                }

                enum_2.method_14660(commandSource, this, enum_, serverPlayerEntity.getTranslationKey(), i);
            } else {
                throw enum_2.method_14661(enum_);
            }
        } else {
            if (strings.length < 4) {
                throw enum_2.method_14661(enum_);
            }

            SimpleAdvancement simpleAdvancement = method_14654(minecraftServer, strings[3]);
            if (enum_2 == AchievementCommand.class_3294.ONLY && strings.length == 5) {
                String string = strings[4];
                if (!simpleAdvancement.getCriteria().keySet().contains(string)) {
                    throw new CommandException("commands.advancement.criterionNotFound", simpleAdvancement.getIdentifier(), strings[4]);
                }

                if (!enum_.method_14658(serverPlayerEntity, simpleAdvancement, string)) {
                    throw new CommandException(
                        enum_.field_16114 + ".criterion.failed", simpleAdvancement.getIdentifier(), serverPlayerEntity.getTranslationKey(), string
                    );
                }

                run(
                    commandSource,
                    this,
                    enum_.field_16114 + ".criterion.success",
                    simpleAdvancement.getIdentifier(),
                    serverPlayerEntity.getTranslationKey(),
                    string
                );
            } else {
                if (strings.length != 4) {
                    throw enum_2.method_14661(enum_);
                }

                List<SimpleAdvancement> list = this.method_14650(simpleAdvancement, enum_2);
                int j = enum_.method_14659(serverPlayerEntity, list);
                if (j == 0) {
                    throw enum_2.method_14662(enum_, simpleAdvancement.getIdentifier(), serverPlayerEntity.getTranslationKey());
                }

                enum_2.method_14660(commandSource, this, enum_, simpleAdvancement.getIdentifier(), serverPlayerEntity.getTranslationKey(), j);
            }
        }
    }

    private void method_14651(SimpleAdvancement simpleAdvancement, List<SimpleAdvancement> list) {
        for (SimpleAdvancement simpleAdvancement2 : simpleAdvancement.getChildren()) {
            list.add(simpleAdvancement2);
            this.method_14651(simpleAdvancement2, list);
        }
    }

    private List<SimpleAdvancement> method_14650(SimpleAdvancement simpleAdvancement, AchievementCommand.class_3294 enum_) {
        List<SimpleAdvancement> list = Lists.newArrayList();
        if (enum_.field_16123) {
            for (SimpleAdvancement simpleAdvancement2 = simpleAdvancement.getParent();
                simpleAdvancement2 != null;
                simpleAdvancement2 = simpleAdvancement2.getParent()
            ) {
                list.add(simpleAdvancement2);
            }
        }

        list.add(simpleAdvancement);
        if (enum_.field_16124) {
            this.method_14651(simpleAdvancement, list);
        }

        return list;
    }

    private void method_14649(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement, String string) throws CommandException {
        AdvancementFile advancementFile = serverPlayerEntity.getAdvancementFile();
        CriterionProgress criterionProgress = advancementFile.method_14923(simpleAdvancement).getCriteria(string);
        if (criterionProgress == null) {
            throw new CommandException("commands.advancement.criterionNotFound", simpleAdvancement.getIdentifier(), string);
        }

        if (!criterionProgress.hasBeenObtained()) {
            throw new CommandException(
                "commands.advancement.test.criterion.notDone", serverPlayerEntity.getTranslationKey(), simpleAdvancement.getIdentifier(), string
            );
        }

        run(
            commandSource,
            this,
            "commands.advancement.test.criterion.success",
            serverPlayerEntity.getTranslationKey(),
            simpleAdvancement.getIdentifier(),
            string
        );
    }

    private void method_14648(CommandSource commandSource, ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement) throws CommandException {
        AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancementFile().method_14923(simpleAdvancement);
        if (!advancementProgress.method_14833()) {
            throw new CommandException(
                "commands.advancement.test.advancement.notDone", serverPlayerEntity.getTranslationKey(), simpleAdvancement.getIdentifier()
            );
        }

        run(commandSource, this, "commands.advancement.test.advancement.success", serverPlayerEntity.getTranslationKey(), simpleAdvancement.getIdentifier());
    }

    @Override
    public List<String> method_10738(MinecraftServer server, CommandSource source, String[] strings, @Nullable BlockPos pos) {
        if (strings.length == 1) {
            return method_2894(strings, "grant", "revoke", "test");
        }

        AchievementCommand.class_3293 enum_ = AchievementCommand.class_3293.method_14656(strings[0]);
        if (enum_ != null) {
            if (strings.length == 2) {
                return method_2894(strings, server.getPlayerNames());
            }

            if (strings.length == 3) {
                return method_2894(strings, AchievementCommand.class_3294.field_16121);
            }

            AchievementCommand.class_3294 enum_2 = AchievementCommand.class_3294.method_14663(strings[2]);
            if (enum_2 != null && enum_2 != AchievementCommand.class_3294.EVERYTHING) {
                if (strings.length == 4) {
                    return method_10708(strings, this.method_14652(server));
                }

                if (strings.length == 5 && enum_2 == AchievementCommand.class_3294.ONLY) {
                    SimpleAdvancement simpleAdvancement = server.method_14910().method_14938(new Identifier(strings[3]));
                    if (simpleAdvancement != null) {
                        return method_10708(strings, simpleAdvancement.getCriteria().keySet());
                    }
                }
            }
        }

        if ("test".equals(strings[0])) {
            if (strings.length == 2) {
                return method_2894(strings, server.getPlayerNames());
            }

            if (strings.length == 3) {
                return method_10708(strings, this.method_14652(server));
            }

            if (strings.length == 4) {
                SimpleAdvancement simpleAdvancement2 = server.method_14910().method_14938(new Identifier(strings[2]));
                if (simpleAdvancement2 != null) {
                    return method_10708(strings, simpleAdvancement2.getCriteria().keySet());
                }
            }
        }

        return Collections.emptyList();
    }

    private List<Identifier> method_14652(MinecraftServer minecraftServer) {
        List<Identifier> list = Lists.newArrayList();

        for (SimpleAdvancement simpleAdvancement : minecraftServer.method_14910().method_14940()) {
            list.add(simpleAdvancement.getIdentifier());
        }

        return list;
    }

    @Override
    public boolean isUsernameAtIndex(String[] args, int index) {
        return args.length > 1 && ("grant".equals(args[0]) || "revoke".equals(args[0]) || "test".equals(args[0])) && index == 1;
    }

    public static SimpleAdvancement method_14654(MinecraftServer minecraftServer, String string) throws CommandException {
        SimpleAdvancement simpleAdvancement = minecraftServer.method_14910().method_14938(new Identifier(string));
        if (simpleAdvancement == null) {
            throw new CommandException("commands.advancement.advancementNotFound", string);
        } else {
            return simpleAdvancement;
        }
    }

    enum class_3293 {
        GRANT("grant") {
            @Override
            protected boolean method_14657(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancementFile().method_14923(simpleAdvancement);
                if (advancementProgress.method_14833()) {
                    return false;
                }

                for (String string : advancementProgress.method_14845()) {
                    serverPlayerEntity.getAdvancementFile().method_14919(simpleAdvancement, string);
                }

                return true;
            }

            @Override
            protected boolean method_14658(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement, String string) {
                return serverPlayerEntity.getAdvancementFile().method_14919(simpleAdvancement, string);
            }
        },
        REVOKE("revoke") {
            @Override
            protected boolean method_14657(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancementFile().method_14923(simpleAdvancement);
                if (!advancementProgress.method_14838()) {
                    return false;
                }

                for (String string : advancementProgress.method_14846()) {
                    serverPlayerEntity.getAdvancementFile().method_14924(simpleAdvancement, string);
                }

                return true;
            }

            @Override
            protected boolean method_14658(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement, String string) {
                return serverPlayerEntity.getAdvancementFile().method_14924(simpleAdvancement, string);
            }
        };

        final String field_16113;
        final String field_16114;

        class_3293(String string) {
            this.field_16113 = string;
            this.field_16114 = "commands.advancement." + string;
        }

        @Nullable
        static AchievementCommand.class_3293 method_14656(String string) {
            for (AchievementCommand.class_3293 enum_ : values()) {
                if (enum_.field_16113.equals(string)) {
                    return enum_;
                }
            }

            return null;
        }

        CommandException method_14655() {
            return new CommandException(this.field_16114 + ".usage");
        }

        public int method_14659(ServerPlayerEntity serverPlayerEntity, Iterable<SimpleAdvancement> iterable) {
            int i = 0;

            for (SimpleAdvancement simpleAdvancement : iterable) {
                if (this.method_14657(serverPlayerEntity, simpleAdvancement)) {
                    i++;
                }
            }

            return i;
        }

        protected abstract boolean method_14657(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement);

        protected abstract boolean method_14658(ServerPlayerEntity serverPlayerEntity, SimpleAdvancement simpleAdvancement, String string);
    }

    enum class_3294 {
        ONLY("only", false, false),
        THROUGH("through", true, true),
        FROM("from", false, true),
        UNTIL("until", true, false),
        EVERYTHING("everything", true, true);

        static final String[] field_16121 = new String[values().length];
        final String field_16122;
        final boolean field_16123;
        final boolean field_16124;

        class_3294(String string, boolean bl, boolean bl2) {
            this.field_16122 = string;
            this.field_16123 = bl;
            this.field_16124 = bl2;
        }

        CommandException method_14662(AchievementCommand.class_3293 enum_, Object... objects) {
            return new CommandException(enum_.field_16114 + "." + this.field_16122 + ".failed", objects);
        }

        CommandException method_14661(AchievementCommand.class_3293 enum_) {
            return new CommandException(enum_.field_16114 + "." + this.field_16122 + ".usage");
        }

        void method_14660(CommandSource commandSource, AchievementCommand achievementCommand, AchievementCommand.class_3293 enum_, Object... objects) {
            AbstractCommand.run(commandSource, achievementCommand, enum_.field_16114 + "." + this.field_16122 + ".success", objects);
        }

        @Nullable
        static AchievementCommand.class_3294 method_14663(String string) {
            for (AchievementCommand.class_3294 enum_ : values()) {
                if (enum_.field_16122.equals(string)) {
                    return enum_;
                }
            }

            return null;
        }

        static {
            for (int i = 0; i < values().length; i++) {
                field_16121[i] = values()[i].field_16122;
            }
        }
    }
}

