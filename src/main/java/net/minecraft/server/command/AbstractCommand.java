package net.minecraft.server.command;

import com.google.common.base.Functions;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import com.google.gson.JsonParseException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandSyntaxException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.handler.CommandListener;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.exception.ExceptionUtils;

public abstract class AbstractCommand implements Command {
    private static CommandListener listener;

    protected static CommandSyntaxException jsonException(JsonParseException jsonParseException) {
        Throwable throwable = ExceptionUtils.getRootCause(jsonParseException);
        String string = "";
        if (throwable != null) {
            string = throwable.getMessage();
            if (string.contains("setLenient")) {
                string = string.substring(string.indexOf("to accept ") + 10);
            }
        }

        return new CommandSyntaxException("commands.tellraw.jsonException", string);
    }

    protected static NbtCompound getEntityNbt(Entity entity) {
        NbtCompound nbtCompound = new NbtCompound();
        entity.writeNbtWithoutId(nbtCompound);
        if (entity instanceof PlayerEntity) {
            ItemStack itemStack = ((PlayerEntity)entity).inventory.getSelectedItem();
            if (itemStack != null && itemStack.getItem() != null) {
                nbtCompound.put("SelectedItem", itemStack.writeNbt(new NbtCompound()));
            }
        }

        return nbtCompound;
    }

    public int getRequiredPermissionLevel() {
        return 4;
    }

    @Override
    public List<String> getAliases() {
        return Collections.emptyList();
    }

    @Override
    public boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource) {
        return commandSource.canUseCommand(this.getRequiredPermissionLevel(), this.getName());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return Collections.emptyList();
    }

    public static int parseInt(String string) throws InvalidNumberException {
        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidNumberException("commands.generic.num.invalid", string);
        }
    }

    public static int parseInt(String string, int i) throws InvalidNumberException {
        return parseInt(string, i, Integer.MAX_VALUE);
    }

    public static int parseInt(String string, int i, int j) throws InvalidNumberException {
        int k = parseInt(string);
        if (k < i) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", k, i);
        } else if (k > j) {
            throw new InvalidNumberException("commands.generic.num.tooBig", k, j);
        } else {
            return k;
        }
    }

    public static long parseLong(String string) throws InvalidNumberException {
        try {
            return Long.parseLong(string);
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidNumberException("commands.generic.num.invalid", string);
        }
    }

    public static long parseLong(String string, long l, long m) throws InvalidNumberException {
        long n = parseLong(string);
        if (n < l) {
            throw new InvalidNumberException("commands.generic.num.tooSmall", n, l);
        } else if (n > m) {
            throw new InvalidNumberException("commands.generic.num.tooBig", n, m);
        } else {
            return n;
        }
    }

    public static BlockPos parseBlockPos(CommandSource commandSource, String[] strings, int i, boolean bl) throws InvalidNumberException {
        BlockPos blockPos = commandSource.getCommandSourceBlockPos();
        return new BlockPos(
            parseCoordinate(blockPos.getX(), strings[i], -30000000, 30000000, bl),
            parseCoordinate(blockPos.getY(), strings[i + 1], 0, 256, false),
            parseCoordinate(blockPos.getZ(), strings[i + 2], -30000000, 30000000, bl)
        );
    }

    public static double parseDouble(String string) throws InvalidNumberException {
        try {
            double d = Double.parseDouble(string);
            if (!Doubles.isFinite(d)) {
                throw new InvalidNumberException("commands.generic.num.invalid", string);
            } else {
                return d;
            }
        } catch (NumberFormatException numberFormatException) {
            throw new InvalidNumberException("commands.generic.num.invalid", string);
        }
    }

    public static double parseDouble(String string, double d) throws InvalidNumberException {
        return parseDouble(string, d, Double.MAX_VALUE);
    }

    public static double parseDouble(String string, double d, double e) throws InvalidNumberException {
        double f = parseDouble(string);
        if (f < d) {
            throw new InvalidNumberException("commands.generic.double.tooSmall", f, d);
        } else if (f > e) {
            throw new InvalidNumberException("commands.generic.double.tooBig", f, e);
        } else {
            return f;
        }
    }

    public static boolean parseBoolean(String string) throws CommandException {
        if (string.equals("true") || string.equals("1")) {
            return true;
        } else if (!string.equals("false") && !string.equals("0")) {
            throw new CommandException("commands.generic.boolean.invalid", string);
        } else {
            return false;
        }
    }

    public static ServerPlayerEntity asPlayer(CommandSource commandSource) throws PlayerNotFoundException {
        if (commandSource instanceof ServerPlayerEntity) {
            return (ServerPlayerEntity)commandSource;
        } else {
            throw new PlayerNotFoundException("You must specify which player you wish to perform this action on.");
        }
    }

    public static ServerPlayerEntity parsePlayer(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws PlayerNotFoundException {
        ServerPlayerEntity serverPlayerEntity = TargetSelector.selectFirstPlayer(commandSource, string);
        if (serverPlayerEntity == null) {
            try {
                serverPlayerEntity = minecraftServer.getPlayerManager().get(UUID.fromString(string));
            } catch (IllegalArgumentException var5) {
            }
        }

        if (serverPlayerEntity == null) {
            serverPlayerEntity = minecraftServer.getPlayerManager().get(string);
        }

        if (serverPlayerEntity == null) {
            throw new PlayerNotFoundException();
        } else {
            return serverPlayerEntity;
        }
    }

    public static Entity parseEntity(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws EntityNotFoundException {
        return parseEntity(minecraftServer, commandSource, string, Entity.class);
    }

    public static <T extends Entity> T parseEntity(MinecraftServer minecraftServer, CommandSource commandSource, String string, Class<? extends T> class_) throws EntityNotFoundException {
        Entity entity = TargetSelector.selectFirst(commandSource, string, class_);
        if (entity == null) {
            entity = minecraftServer.getPlayerManager().get(string);
        }

        if (entity == null) {
            try {
                UUID uUID = UUID.fromString(string);
                entity = minecraftServer.getEntity(uUID);
                if (entity == null) {
                    entity = minecraftServer.getPlayerManager().get(uUID);
                }
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new EntityNotFoundException("commands.generic.entity.invalidUuid");
            }
        }

        if (entity != null && class_.isAssignableFrom(entity.getClass())) {
            return (T)entity;
        } else {
            throw new EntityNotFoundException();
        }
    }

    public static List<Entity> parseEntities(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws EntityNotFoundException {
        return TargetSelector.isValid(string)
            ? TargetSelector.select(commandSource, string, Entity.class)
            : Lists.newArrayList(parseEntity(minecraftServer, commandSource, string));
    }

    public static String parsePlayerName(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws PlayerNotFoundException {
        try {
            return parsePlayer(minecraftServer, commandSource, string).getName();
        } catch (PlayerNotFoundException playerNotFoundException) {
            if (string != null && !string.startsWith("@")) {
                return string;
            } else {
                throw playerNotFoundException;
            }
        }
    }

    public static String parseEntityName(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws EntityNotFoundException {
        try {
            return parsePlayer(minecraftServer, commandSource, string).getName();
        } catch (PlayerNotFoundException playerNotFoundException) {
            try {
                return parseEntity(minecraftServer, commandSource, string).getUuidString();
            } catch (EntityNotFoundException entityNotFoundException) {
                if (string != null && !string.startsWith("@")) {
                    return string;
                } else {
                    throw entityNotFoundException;
                }
            }
        }
    }

    public static Text parseText(CommandSource commandSource, String[] strings, int i) throws PlayerNotFoundException {
        return parseText(commandSource, strings, i, false);
    }

    public static Text parseText(CommandSource commandSource, String[] strings, int i, boolean bl) throws PlayerNotFoundException {
        Text text = new LiteralText("");

        for (int j = i; j < strings.length; j++) {
            if (j > i) {
                text.append(" ");
            }

            Text text2 = new LiteralText(strings[j]);
            if (bl) {
                Text text3 = TargetSelector.getSelectionAsText(commandSource, strings[j]);
                if (text3 == null) {
                    if (TargetSelector.isValid(strings[j])) {
                        throw new PlayerNotFoundException();
                    }
                } else {
                    text2 = text3;
                }
            }

            text.append(text2);
        }

        return text;
    }

    public static String parseString(String[] strings, int i) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int j = i; j < strings.length; j++) {
            if (j > i) {
                stringBuilder.append(" ");
            }

            String string = strings[j];
            stringBuilder.append(string);
        }

        return stringBuilder.toString();
    }

    public static AbstractCommand.Coordinate parseTeleportCoordinate(double d, String string, boolean bl) throws InvalidNumberException {
        return parseTeleportCoordinate(d, string, -30000000, 30000000, bl);
    }

    public static AbstractCommand.Coordinate parseTeleportCoordinate(double d, String string, int i, int j, boolean bl) throws InvalidNumberException {
        boolean bl2 = string.startsWith("~");
        if (bl2 && Double.isNaN(d)) {
            throw new InvalidNumberException("commands.generic.num.invalid", d);
        }

        double e = 0.0;
        if (!bl2 || string.length() > 1) {
            boolean bl3 = string.contains(".");
            if (bl2) {
                string = string.substring(1);
            }

            e += parseDouble(string);
            if (!bl3 && !bl2 && bl) {
                e += 0.5;
            }
        }

        double f = e + (bl2 ? d : 0.0);
        if (i != 0 || j != 0) {
            if (f < i) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", f, i);
            }

            if (f > j) {
                throw new InvalidNumberException("commands.generic.double.tooBig", f, j);
            }
        }

        return new AbstractCommand.Coordinate(f, e, bl2);
    }

    public static double parseCoordinate(double d, String string, boolean bl) throws InvalidNumberException {
        return parseCoordinate(d, string, -30000000, 30000000, bl);
    }

    public static double parseCoordinate(double d, String string, int i, int j, boolean bl) throws InvalidNumberException {
        boolean bl2 = string.startsWith("~");
        if (bl2 && Double.isNaN(d)) {
            throw new InvalidNumberException("commands.generic.num.invalid", d);
        }

        double e = bl2 ? d : 0.0;
        if (!bl2 || string.length() > 1) {
            boolean bl3 = string.contains(".");
            if (bl2) {
                string = string.substring(1);
            }

            e += parseDouble(string);
            if (!bl3 && !bl2 && bl) {
                e += 0.5;
            }
        }

        if (i != 0 || j != 0) {
            if (e < i) {
                throw new InvalidNumberException("commands.generic.double.tooSmall", e, i);
            }

            if (e > j) {
                throw new InvalidNumberException("commands.generic.double.tooBig", e, j);
            }
        }

        return e;
    }

    public static Item parseItem(CommandSource commandSource, String string) throws InvalidNumberException {
        Identifier identifier = new Identifier(string);
        Item item = Item.REGISTRY.get(identifier);
        if (item == null) {
            throw new InvalidNumberException("commands.give.item.notFound", identifier);
        } else {
            return item;
        }
    }

    public static Block parseBlock(CommandSource commandSource, String string) throws InvalidNumberException {
        Identifier identifier = new Identifier(string);
        if (!Block.REGISTRY.containsKey(identifier)) {
            throw new InvalidNumberException("commands.give.block.notFound", identifier);
        } else {
            Block block = Block.REGISTRY.get(identifier);
            if (block == null) {
                throw new InvalidNumberException("commands.give.block.notFound", identifier);
            } else {
                return block;
            }
        }
    }

    public static String listArgs(Object[] objects) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < objects.length; i++) {
            String string = objects[i].toString();
            if (i > 0) {
                if (i == objects.length - 1) {
                    stringBuilder.append(" and ");
                } else {
                    stringBuilder.append(", ");
                }
            }

            stringBuilder.append(string);
        }

        return stringBuilder.toString();
    }

    public static Text listText(List<Text> list) {
        Text text = new LiteralText("");

        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                if (i == list.size() - 1) {
                    text.append(" and ");
                } else if (i > 0) {
                    text.append(", ");
                }
            }

            text.append(list.get(i));
        }

        return text;
    }

    public static String listArgs(Collection<String> collection) {
        return listArgs(collection.toArray(new String[collection.size()]));
    }

    public static List<String> suggestCoordinate(String[] strings, int i, @Nullable BlockPos blockPos) {
        if (blockPos == null) {
            return Lists.newArrayList("~");
        }

        int j = strings.length - 1;
        String string;
        if (j == i) {
            string = Integer.toString(blockPos.getX());
        } else if (j == i + 1) {
            string = Integer.toString(blockPos.getY());
        } else {
            if (j != i + 2) {
                return Collections.emptyList();
            }

            string = Integer.toString(blockPos.getZ());
        }

        return Lists.newArrayList(string);
    }

    @Nullable
    public static List<String> suggestHorizontalCoordinate(String[] strings, int i, @Nullable BlockPos blockPos) {
        if (blockPos == null) {
            return Lists.newArrayList("~");
        }

        int j = strings.length - 1;
        String string;
        if (j == i) {
            string = Integer.toString(blockPos.getX());
        } else {
            if (j != i + 1) {
                return null;
            }

            string = Integer.toString(blockPos.getZ());
        }

        return Lists.newArrayList(string);
    }

    public static boolean doesStringStartWith(String string, String string2) {
        return string2.regionMatches(true, 0, string, 0, string.length());
    }

    public static List<String> suggestMatching(String[] strings, String... strings2) {
        return suggestMatching(strings, Arrays.asList(strings2));
    }

    public static List<String> suggestMatching(String[] strings, Collection<?> collection) {
        String string = strings[strings.length - 1];
        List<String> list = Lists.newArrayList();
        if (!collection.isEmpty()) {
            for (String string2 : Iterables.transform((Iterable<Object>)collection, Functions.toStringFunction())) {
                if (doesStringStartWith(string, string2)) {
                    list.add(string2);
                }
            }

            if (list.isEmpty()) {
                for (Object object : collection) {
                    if (object instanceof Identifier && doesStringStartWith(string, ((Identifier)object).getPath())) {
                        list.add(String.valueOf(object));
                    }
                }
            }
        }

        return list;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return false;
    }

    public static void sendSuccess(CommandSource commandSource, Command command, String string, Object... objects) {
        sendSuccess(commandSource, command, 0, string, objects);
    }

    public static void sendSuccess(CommandSource commandSource, Command command, int i, String string, Object... objects) {
        if (listener != null) {
            listener.sendSuccess(commandSource, command, i, string, objects);
        }
    }

    public static void setListener(CommandListener commandListener) {
        listener = commandListener;
    }

    public int compareTo(Command command) {
        return this.getName().compareTo(command.getName());
    }

    public static class Coordinate {
        private final double coordinate;
        private final double input;
        private final boolean relative;

        protected Coordinate(double d, double e, boolean bl) {
            this.coordinate = d;
            this.input = e;
            this.relative = bl;
        }

        public double getCoordinate() {
            return this.coordinate;
        }

        public double getInput() {
            return this.input;
        }

        public boolean isRelative() {
            return this.relative;
        }
    }
}

