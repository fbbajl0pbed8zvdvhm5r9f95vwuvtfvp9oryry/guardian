package net.minecraft.server.command;

import com.google.common.base.Functions;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.primitives.Doubles;
import com.google.gson.JsonParseException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.Property;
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
import net.minecraft.server.command.exception.InvalidBlockStateException;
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
    private static final Splitter BLOCK_STATE_PROPERTY_SPLITTER = Splitter.on(',');
    private static final Splitter BLOCK_STATE_PROPERTY_VALUE_SPLITTER = Splitter.on('=').limit(2);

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

    public static NbtCompound getEntityNbt(Entity entity) {
        NbtCompound nbtCompound = entity.writeNbtWithoutId(new NbtCompound());
        if (entity instanceof PlayerEntity) {
            ItemStack itemStack = ((PlayerEntity)entity).inventory.getSelectedItem();
            if (!itemStack.isEmpty()) {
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
            throw new InvalidNumberException("commands.generic.num.tooSmall", String.format("%.2f", f), String.format("%.2f", d));
        } else if (f > e) {
            throw new InvalidNumberException("commands.generic.num.tooBig", String.format("%.2f", f), String.format("%.2f", e));
        } else {
            return f;
        }
    }

    public static boolean parseBoolean(String string) throws CommandException {
        if ("true".equals(string) || "1".equals(string)) {
            return true;
        } else if (!"false".equals(string) && !"0".equals(string)) {
            throw new CommandException("commands.generic.boolean.invalid", string);
        } else {
            return false;
        }
    }

    public static ServerPlayerEntity asPlayer(CommandSource commandSource) throws PlayerNotFoundException {
        if (commandSource instanceof ServerPlayerEntity) {
            return (ServerPlayerEntity)commandSource;
        } else {
            throw new PlayerNotFoundException("commands.generic.player.unspecified");
        }
    }

    public static List<ServerPlayerEntity> parsePlayers(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        List<ServerPlayerEntity> list = TargetSelector.selectPlayers(commandSource, string);
        return list.isEmpty() ? Lists.newArrayList(parsePlayerOrDefault(minecraftServer, null, string)) : list;
    }

    public static ServerPlayerEntity parsePlayer(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        return parsePlayerOrDefault(minecraftServer, TargetSelector.selectFirstPlayer(commandSource, string), string);
    }

    private static ServerPlayerEntity parsePlayerOrDefault(MinecraftServer minecraftServer, @Nullable ServerPlayerEntity serverPlayerEntity, String string) throws CommandException {
        if (serverPlayerEntity == null) {
            try {
                serverPlayerEntity = minecraftServer.getPlayerManager().get(UUID.fromString(string));
            } catch (IllegalArgumentException var4) {
            }
        }

        if (serverPlayerEntity == null) {
            serverPlayerEntity = minecraftServer.getPlayerManager().get(string);
        }

        if (serverPlayerEntity == null) {
            throw new PlayerNotFoundException("commands.generic.player.notFound", string);
        } else {
            return serverPlayerEntity;
        }
    }

    public static Entity parseEntity(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        return parseEntity(minecraftServer, commandSource, string, Entity.class);
    }

    public static <T extends Entity> T parseEntity(MinecraftServer minecraftServer, CommandSource commandSource, String string, Class<? extends T> class_) throws CommandException {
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
                if (string.split("-").length == 5) {
                    throw new EntityNotFoundException("commands.generic.entity.invalidUuid", string);
                }
            }
        }

        if (entity != null && class_.isAssignableFrom(entity.getClass())) {
            return (T)entity;
        } else {
            throw new EntityNotFoundException(string);
        }
    }

    public static List<Entity> parseEntities(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        return TargetSelector.isValid(string)
            ? TargetSelector.select(commandSource, string, Entity.class)
            : Lists.newArrayList(parseEntity(minecraftServer, commandSource, string));
    }

    public static String parsePlayerName(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        try {
            return parsePlayer(minecraftServer, commandSource, string).getName();
        } catch (CommandException commandException) {
            if (TargetSelector.isValid(string)) {
                throw commandException;
            } else {
                return string;
            }
        }
    }

    public static String parseEntityName(MinecraftServer minecraftServer, CommandSource commandSource, String string) throws CommandException {
        try {
            return parsePlayer(minecraftServer, commandSource, string).getName();
        } catch (PlayerNotFoundException playerNotFoundException) {
            try {
                return parseEntity(minecraftServer, commandSource, string).getUuidString();
            } catch (EntityNotFoundException entityNotFoundException) {
                if (TargetSelector.isValid(string)) {
                    throw entityNotFoundException;
                } else {
                    return string;
                }
            }
        }
    }

    public static Text parseText(CommandSource commandSource, String[] strings, int i) throws CommandException {
        return parseText(commandSource, strings, i, false);
    }

    public static Text parseText(CommandSource commandSource, String[] strings, int i, boolean bl) throws CommandException {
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
                        throw new PlayerNotFoundException("commands.generic.selector.notFound", strings[j]);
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
                throw new InvalidNumberException("commands.generic.num.tooSmall", String.format("%.2f", f), i);
            }

            if (f > j) {
                throw new InvalidNumberException("commands.generic.num.tooBig", String.format("%.2f", f), j);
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
                throw new InvalidNumberException("commands.generic.num.tooSmall", String.format("%.2f", e), i);
            }

            if (e > j) {
                throw new InvalidNumberException("commands.generic.num.tooBig", String.format("%.2f", e), j);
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
            return Block.REGISTRY.get(identifier);
        }
    }

    public static BlockState parseBlockState(Block block, String string) throws InvalidNumberException, InvalidBlockStateException {
        try {
            int i = Integer.parseInt(string);
            if (i < 0) {
                throw new InvalidNumberException("commands.generic.num.tooSmall", i, 0);
            } else if (i > 15) {
                throw new InvalidNumberException("commands.generic.num.tooBig", i, 15);
            } else {
                return block.getStateFromMetadata(Integer.parseInt(string));
            }
        } catch (RuntimeException var7) {
            try {
                Map<Property<?>, Comparable<?>> map = parseProperties(block, string);
                BlockState blockState = block.defaultState();

                for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                    blockState = setPropertyValue(blockState, entry.getKey(), entry.getValue());
                }

                return blockState;
            } catch (RuntimeException runtimeException) {
                throw new InvalidBlockStateException("commands.generic.blockstate.invalid", string, Block.REGISTRY.getKey(block));
            }
        }
    }

    private static <T extends Comparable<T>> BlockState setPropertyValue(BlockState blockState, Property<T> property, Comparable<?> comparable) {
        return blockState.set(property, comparable);
    }

    public static Predicate<BlockState> parseBlockStatePredicate(final Block block, String string) throws InvalidBlockStateException {
        if (!"*".equals(string) && !"-1".equals(string)) {
            try {
                final int i = Integer.parseInt(string);
                return new Predicate<BlockState>() {
                    public boolean apply(@Nullable BlockState blockState) {
                        return i == blockState.getBlock().getMetadataFromState(blockState);
                    }
                };
            } catch (RuntimeException var3) {
                final Map<Property<?>, Comparable<?>> map = parseProperties(block, string);
                return new Predicate<BlockState>() {
                    public boolean apply(@Nullable BlockState blockState) {
                        if (blockState != null && block == blockState.getBlock()) {
                            for (Entry<Property<?>, Comparable<?>> entry : map.entrySet()) {
                                if (!blockState.get(entry.getKey()).equals(entry.getValue())) {
                                    return false;
                                }
                            }

                            return true;
                        } else {
                            return false;
                        }
                    }
                };
            }
        } else {
            return Predicates.alwaysTrue();
        }
    }

    private static Map<Property<?>, Comparable<?>> parseProperties(Block block, String string) throws InvalidBlockStateException {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap();
        if ("default".equals(string)) {
            return block.defaultState().values();
        }

        StateDefinition stateDefinition = block.stateDefinition();
        Iterator var4 = BLOCK_STATE_PROPERTY_SPLITTER.split(string).iterator();

        while (true) {
            if (!var4.hasNext()) {
                return map;
            }

            String string2 = (String)var4.next();
            Iterator<String> iterator = BLOCK_STATE_PROPERTY_VALUE_SPLITTER.split(string2).iterator();
            if (!iterator.hasNext()) {
                break;
            }

            Property<?> property = stateDefinition.getProperty(iterator.next());
            if (property == null || !iterator.hasNext()) {
                break;
            }

            Comparable<?> comparable = parsePropertyValue((Property<Comparable<?>>)property, iterator.next());
            if (comparable == null) {
                break;
            }

            map.put(property, comparable);
        }

        throw new InvalidBlockStateException("commands.generic.blockstate.invalid", string, Block.REGISTRY.getKey(block));
    }

    @Nullable
    private static <T extends Comparable<T>> T parsePropertyValue(Property<T> property, String string) {
        return property.getValue(string).orNull();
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
                return Collections.emptyList();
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

