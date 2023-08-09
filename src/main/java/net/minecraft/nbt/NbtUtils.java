package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.FluidState;
import org.slf4j.Logger;

public final class NbtUtils {
    private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR = Comparator.comparingInt((listTag) -> {
        return listTag.getInt(1);
    }).thenComparingInt((listTag) -> {
        return listTag.getInt(0);
    }).thenComparingInt((listTag) -> {
        return listTag.getInt(2);
    });
    private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.comparingDouble((listTag) -> {
        return listTag.getDouble(1);
    }).thenComparingDouble((listTag) -> {
        return listTag.getDouble(0);
    }).thenComparingDouble((listTag) -> {
        return listTag.getDouble(2);
    });
    public static final String SNBT_DATA_TAG = "data";
    private static final char PROPERTIES_START = '{';
    private static final char PROPERTIES_END = '}';
    private static final String ELEMENT_SEPARATOR = ",";
    private static final char KEY_VALUE_SEPARATOR = ':';
    private static final Splitter COMMA_SPLITTER = Splitter.on(",");
    private static final Splitter COLON_SPLITTER = Splitter.on(':').limit(2);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int INDENT = 2;
    private static final int NOT_FOUND = -1;

    private NbtUtils() {
    }

    @Nullable
    public static GameProfile readGameProfile(CompoundTag compoundTag) {
        UUID uUID = compoundTag.hasUUID("Id") ? compoundTag.getUUID("Id") : Util.NIL_UUID;
        String string = compoundTag.getString("Name");

        try {
            GameProfile gameProfile = new GameProfile(uUID, string);
            if (compoundTag.contains("Properties", 10)) {
                CompoundTag compoundTag2 = compoundTag.getCompound("Properties");
                Iterator var5 = compoundTag2.getAllKeys().iterator();

                while(var5.hasNext()) {
                    String string2 = (String)var5.next();
                    ListTag listTag = compoundTag2.getList(string2, 10);

                    for(int i = 0; i < listTag.size(); ++i) {
                        CompoundTag compoundTag3 = listTag.getCompound(i);
                        String string3 = compoundTag3.getString("Value");
                        if (compoundTag3.contains("Signature", 8)) {
                            gameProfile.getProperties().put(string2, new Property(string2, string3, compoundTag3.getString("Signature")));
                        } else {
                            gameProfile.getProperties().put(string2, new Property(string2, string3));
                        }
                    }
                }
            }

            return gameProfile;
        } catch (Throwable var11) {
            return null;
        }
    }

    public static CompoundTag writeGameProfile(CompoundTag compoundTag, GameProfile gameProfile) {
        if (!gameProfile.getName().isEmpty()) {
            compoundTag.putString("Name", gameProfile.getName());
        }

        if (!gameProfile.getId().equals(Util.NIL_UUID)) {
            compoundTag.putUUID("Id", gameProfile.getId());
        }

        if (!gameProfile.getProperties().isEmpty()) {
            CompoundTag compoundTag2 = new CompoundTag();
            Iterator var3 = gameProfile.getProperties().keySet().iterator();

            while(var3.hasNext()) {
                String string = (String)var3.next();
                ListTag listTag = new ListTag();

                CompoundTag compoundTag3;
                for(Iterator var6 = gameProfile.getProperties().get(string).iterator(); var6.hasNext(); listTag.add(compoundTag3)) {
                    Property property = (Property)var6.next();
                    compoundTag3 = new CompoundTag();
                    compoundTag3.putString("Value", property.value());
                    String string2 = property.signature();
                    if (string2 != null) {
                        compoundTag3.putString("Signature", string2);
                    }
                }

                compoundTag2.put(string, listTag);
            }

            compoundTag.put("Properties", compoundTag2);
        }

        return compoundTag;
    }

    @VisibleForTesting
    public static boolean compareNbt(@Nullable Tag tag, @Nullable Tag tag2, boolean bl) {
        if (tag == tag2) {
            return true;
        } else if (tag == null) {
            return true;
        } else if (tag2 == null) {
            return false;
        } else if (!tag.getClass().equals(tag2.getClass())) {
            return false;
        } else {
            Iterator var6;
            if (tag instanceof CompoundTag) {
                CompoundTag compoundTag = (CompoundTag)tag;
                CompoundTag compoundTag2 = (CompoundTag)tag2;
                var6 = compoundTag.getAllKeys().iterator();

                String string;
                Tag tag3;
                do {
                    if (!var6.hasNext()) {
                        return true;
                    }

                    string = (String)var6.next();
                    tag3 = compoundTag.get(string);
                } while(compareNbt(tag3, compoundTag2.get(string), bl));

                return false;
            } else {
                if (tag instanceof ListTag) {
                    ListTag listTag = (ListTag)tag;
                    if (bl) {
                        ListTag listTag2 = (ListTag)tag2;
                        if (listTag.isEmpty()) {
                            return listTag2.isEmpty();
                        }

                        var6 = listTag.iterator();

                        boolean bl2;
                        do {
                            if (!var6.hasNext()) {
                                return true;
                            }

                            Tag tag4 = (Tag)var6.next();
                            bl2 = false;
                            Iterator var9 = listTag2.iterator();

                            while(var9.hasNext()) {
                                Tag tag5 = (Tag)var9.next();
                                if (compareNbt(tag4, tag5, bl)) {
                                    bl2 = true;
                                    break;
                                }
                            }
                        } while(bl2);

                        return false;
                    }
                }

                return tag.equals(tag2);
            }
        }
    }

    public static IntArrayTag createUUID(UUID uUID) {
        return new IntArrayTag(UUIDUtil.uuidToIntArray(uUID));
    }

    public static UUID loadUUID(Tag tag) {
        if (tag.getType() != IntArrayTag.TYPE) {
            String var10002 = IntArrayTag.TYPE.getName();
            throw new IllegalArgumentException("Expected UUID-Tag to be of type " + var10002 + ", but found " + tag.getType().getName() + ".");
        } else {
            int[] is = ((IntArrayTag)tag).getAsIntArray();
            if (is.length != 4) {
                throw new IllegalArgumentException("Expected UUID-Array to be of length 4, but found " + is.length + ".");
            } else {
                return UUIDUtil.uuidFromIntArray(is);
            }
        }
    }

    public static BlockPos readBlockPos(CompoundTag compoundTag) {
        return new BlockPos(compoundTag.getInt("X"), compoundTag.getInt("Y"), compoundTag.getInt("Z"));
    }

    public static CompoundTag writeBlockPos(BlockPos blockPos) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("X", blockPos.getX());
        compoundTag.putInt("Y", blockPos.getY());
        compoundTag.putInt("Z", blockPos.getZ());
        return compoundTag;
    }

    public static BlockState readBlockState(HolderGetter<Block> holderGetter, CompoundTag compoundTag) {
        if (!compoundTag.contains("Name", 8)) {
            return Blocks.AIR.defaultBlockState();
        } else {
            ResourceLocation resourceLocation = new ResourceLocation(compoundTag.getString("Name"));
            Optional<? extends Holder<Block>> optional = holderGetter.get(ResourceKey.create(Registries.BLOCK, resourceLocation));
            if (optional.isEmpty()) {
                return Blocks.AIR.defaultBlockState();
            } else {
                Block block = (Block)((Holder)optional.get()).value();
                BlockState blockState = block.defaultBlockState();
                if (compoundTag.contains("Properties", 10)) {
                    CompoundTag compoundTag2 = compoundTag.getCompound("Properties");
                    StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
                    Iterator var8 = compoundTag2.getAllKeys().iterator();

                    while(var8.hasNext()) {
                        String string = (String)var8.next();
                        net.minecraft.world.level.block.state.properties.Property<?> property = stateDefinition.getProperty(string);
                        if (property != null) {
                            blockState = (BlockState)setValueHelper(blockState, property, string, compoundTag2, compoundTag);
                        }
                    }
                }

                return blockState;
            }
        }
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(S stateHolder, net.minecraft.world.level.block.state.properties.Property<T> property, String string, CompoundTag compoundTag, CompoundTag compoundTag2) {
        Optional<T> optional = property.getValue(compoundTag.getString(string));
        if (optional.isPresent()) {
            return (StateHolder)stateHolder.setValue(property, (Comparable)optional.get());
        } else {
            LOGGER.warn("Unable to read property: {} with value: {} for blockstate: {}", string, compoundTag.getString(string), compoundTag2);
            return stateHolder;
        }
    }

    public static CompoundTag writeBlockState(BlockState blockState) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).toString());
        ImmutableMap<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> immutableMap = blockState.getValues();
        if (!immutableMap.isEmpty()) {
            CompoundTag compoundTag2 = new CompoundTag();
            UnmodifiableIterator var4 = immutableMap.entrySet().iterator();

            while(var4.hasNext()) {
                Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> entry = (Map.Entry)var4.next();
                net.minecraft.world.level.block.state.properties.Property<?> property = (net.minecraft.world.level.block.state.properties.Property)entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, (Comparable)entry.getValue()));
            }

            compoundTag.put("Properties", compoundTag2);
        }

        return compoundTag;
    }

    public static CompoundTag writeFluidState(FluidState fluidState) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.FLUID.getKey(fluidState.getType()).toString());
        ImmutableMap<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> immutableMap = fluidState.getValues();
        if (!immutableMap.isEmpty()) {
            CompoundTag compoundTag2 = new CompoundTag();
            UnmodifiableIterator var4 = immutableMap.entrySet().iterator();

            while(var4.hasNext()) {
                Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> entry = (Map.Entry)var4.next();
                net.minecraft.world.level.block.state.properties.Property<?> property = (net.minecraft.world.level.block.state.properties.Property)entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, (Comparable)entry.getValue()));
            }

            compoundTag.put("Properties", compoundTag2);
        }

        return compoundTag;
    }

    private static <T extends Comparable<T>> String getName(net.minecraft.world.level.block.state.properties.Property<T> property, Comparable<?> comparable) {
        return property.getName(comparable);
    }

    public static String prettyPrint(Tag tag) {
        return prettyPrint(tag, false);
    }

    public static String prettyPrint(Tag tag, boolean bl) {
        return prettyPrint(new StringBuilder(), tag, 0, bl).toString();
    }

    public static StringBuilder prettyPrint(StringBuilder stringBuilder, Tag tag, int i, boolean bl) {
        int var9;
        int x;
        int o;
        int k;
        String string2;
        int r;
        switch (tag.getId()) {
            case 0:
                break;
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 8:
                stringBuilder.append(tag);
                break;
            case 7:
                ByteArrayTag byteArrayTag = (ByteArrayTag)tag;
                byte[] bs = byteArrayTag.getAsByteArray();
                o = bs.length;
                indent(i, stringBuilder).append("byte[").append(o).append("] {\n");
                if (!bl) {
                    indent(i + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                } else {
                    indent(i + 1, stringBuilder);

                    for(k = 0; k < bs.length; ++k) {
                        if (k != 0) {
                            stringBuilder.append(',');
                        }

                        if (k % 16 == 0 && k / 16 > 0) {
                            stringBuilder.append('\n');
                            if (k < bs.length) {
                                indent(i + 1, stringBuilder);
                            }
                        } else if (k != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%02X", bs[k] & 255));
                    }
                }

                stringBuilder.append('\n');
                indent(i, stringBuilder).append('}');
                break;
            case 9:
                ListTag listTag = (ListTag)tag;
                int l = listTag.size();
                int m = listTag.getElementType();
                string2 = m == 0 ? "undefined" : TagTypes.getType(m).getPrettyName();
                indent(i, stringBuilder).append("list<").append(string2).append(">[").append(l).append("] [");
                if (l != 0) {
                    stringBuilder.append('\n');
                }

                for(r = 0; r < l; ++r) {
                    if (r != 0) {
                        stringBuilder.append(",\n");
                    }

                    indent(i + 1, stringBuilder);
                    prettyPrint(stringBuilder, listTag.get(r), i + 1, bl);
                }

                if (l != 0) {
                    stringBuilder.append('\n');
                }

                indent(i, stringBuilder).append(']');
                break;
            case 10:
                CompoundTag compoundTag = (CompoundTag)tag;
                List<String> list = Lists.newArrayList((Iterable)compoundTag.getAllKeys());
                Collections.sort(list);
                indent(i, stringBuilder).append('{');
                if (stringBuilder.length() - stringBuilder.lastIndexOf("\n") > 2 * (i + 1)) {
                    stringBuilder.append('\n');
                    indent(i + 1, stringBuilder);
                }

                o = list.stream().mapToInt(String::length).max().orElse(0);
                string2 = Strings.repeat(" ", o);

                for(r = 0; r < list.size(); ++r) {
                    if (r != 0) {
                        stringBuilder.append(",\n");
                    }

                    String string3 = (String)list.get(r);
                    indent(i + 1, stringBuilder).append('"').append(string3).append('"').append(string2, 0, string2.length() - string3.length()).append(": ");
                    prettyPrint(stringBuilder, compoundTag.get(string3), i + 1, bl);
                }

                if (!list.isEmpty()) {
                    stringBuilder.append('\n');
                }

                indent(i, stringBuilder).append('}');
                break;
            case 11:
                IntArrayTag intArrayTag = (IntArrayTag)tag;
                int[] is = intArrayTag.getAsIntArray();
                o = 0;
                int[] var7 = is;
                r = is.length;

                for(var9 = 0; var9 < r; ++var9) {
                    x = var7[var9];
                    o = Math.max(o, String.format(Locale.ROOT, "%X", x).length());
                }

                k = is.length;
                indent(i, stringBuilder).append("int[").append(k).append("] {\n");
                if (!bl) {
                    indent(i + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                } else {
                    indent(i + 1, stringBuilder);

                    for(r = 0; r < is.length; ++r) {
                        if (r != 0) {
                            stringBuilder.append(',');
                        }

                        if (r % 16 == 0 && r / 16 > 0) {
                            stringBuilder.append('\n');
                            if (r < is.length) {
                                indent(i + 1, stringBuilder);
                            }
                        } else if (r != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + o + "X", is[r]));
                    }
                }

                stringBuilder.append('\n');
                indent(i, stringBuilder).append('}');
                break;
            case 12:
                LongArrayTag longArrayTag = (LongArrayTag)tag;
                long[] ls = longArrayTag.getAsLongArray();
                long u = 0L;
                long[] var8 = ls;
                var9 = ls.length;

                for(x = 0; x < var9; ++x) {
                    long v = var8[x];
                    u = Math.max(u, (long)String.format(Locale.ROOT, "%X", v).length());
                }

                long w = (long)ls.length;
                indent(i, stringBuilder).append("long[").append(w).append("] {\n");
                if (!bl) {
                    indent(i + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                } else {
                    indent(i + 1, stringBuilder);

                    for(x = 0; x < ls.length; ++x) {
                        if (x != 0) {
                            stringBuilder.append(',');
                        }

                        if (x % 16 == 0 && x / 16 > 0) {
                            stringBuilder.append('\n');
                            if (x < ls.length) {
                                indent(i + 1, stringBuilder);
                            }
                        } else if (x != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + u + "X", ls[x]));
                    }
                }

                stringBuilder.append('\n');
                indent(i, stringBuilder).append('}');
                break;
            default:
                stringBuilder.append("<UNKNOWN :(>");
        }

        return stringBuilder;
    }

    private static StringBuilder indent(int i, StringBuilder stringBuilder) {
        int j = stringBuilder.lastIndexOf("\n") + 1;
        int k = stringBuilder.length() - j;

        for(int l = 0; l < 2 * i - k; ++l) {
            stringBuilder.append(' ');
        }

        return stringBuilder;
    }

    public static Component toPrettyComponent(Tag tag) {
        return (new TextComponentTagVisitor("", 0)).visit(tag);
    }

    public static String structureToSnbt(CompoundTag compoundTag) {
        return (new SnbtPrinterTagVisitor()).visit(packStructureTemplate(compoundTag));
    }

    public static CompoundTag snbtToStructure(String string) throws CommandSyntaxException {
        return unpackStructureTemplate(TagParser.parseTag(string));
    }

    @VisibleForTesting
    static CompoundTag packStructureTemplate(CompoundTag compoundTag) {
        boolean bl = compoundTag.contains("palettes", 9);
        ListTag listTag2;
        if (bl) {
            listTag2 = compoundTag.getList("palettes", 9).getList(0);
        } else {
            listTag2 = compoundTag.getList("palette", 10);
        }

        Stream var10000 = listTag2.stream();
        Objects.requireNonNull(CompoundTag.class);
        ListTag listTag3 = (ListTag)var10000.map(CompoundTag.class::cast).map(NbtUtils::packBlockState).map(StringTag::valueOf).collect(Collectors.toCollection(ListTag::new));
        compoundTag.put("palette", listTag3);
        ListTag listTag8;
        ListTag listTag7;
        if (bl) {
            listTag8 = new ListTag();
            listTag7 = compoundTag.getList("palettes", 9);
            var10000 = listTag7.stream();
            Objects.requireNonNull(ListTag.class);
            var10000.map(ListTag.class::cast).forEach((listTag3x) -> {
                CompoundTag compoundTag = new CompoundTag();

                for(int i = 0; i < listTag3x.size(); ++i) {
                    compoundTag.putString(listTag3.getString(i), packBlockState(listTag3x.getCompound(i)));
                }

                listTag8.add(compoundTag);
            });
            compoundTag.put("palettes", listTag8);
        }

        if (compoundTag.contains("entities", 9)) {
            listTag8 = compoundTag.getList("entities", 10);
            var10000 = listTag8.stream();
            Objects.requireNonNull(CompoundTag.class);
            listTag7 = (ListTag)var10000.map(CompoundTag.class::cast).sorted(Comparator.comparing((compoundTagx) -> {
                return compoundTagx.getList("pos", 6);
            }, YXZ_LISTTAG_DOUBLE_COMPARATOR)).collect(Collectors.toCollection(ListTag::new));
            compoundTag.put("entities", listTag7);
        }

        var10000 = compoundTag.getList("blocks", 10).stream();
        Objects.requireNonNull(CompoundTag.class);
        listTag8 = (ListTag)var10000.map(CompoundTag.class::cast).sorted(Comparator.comparing((compoundTagx) -> {
            return compoundTagx.getList("pos", 3);
        }, YXZ_LISTTAG_INT_COMPARATOR)).peek((compoundTagx) -> {
            compoundTagx.putString("state", listTag3.getString(compoundTagx.getInt("state")));
        }).collect(Collectors.toCollection(ListTag::new));
        compoundTag.put("data", listTag8);
        compoundTag.remove("blocks");
        return compoundTag;
    }

    @VisibleForTesting
    static CompoundTag unpackStructureTemplate(CompoundTag compoundTag) {
        ListTag listTag = compoundTag.getList("palette", 8);
        Stream var10000 = listTag.stream();
        Objects.requireNonNull(StringTag.class);
        Map<String, Tag> map = (Map)var10000.map(StringTag.class::cast).map(StringTag::getAsString).collect(ImmutableMap.toImmutableMap(Function.identity(), NbtUtils::unpackBlockState));
        if (compoundTag.contains("palettes", 9)) {
            Stream var10002 = compoundTag.getList("palettes", 10).stream();
            Objects.requireNonNull(CompoundTag.class);
            compoundTag.put("palettes", (Tag)var10002.map(CompoundTag.class::cast).map((compoundTagx) -> {
                Stream var10000 = map.keySet().stream();
                Objects.requireNonNull(compoundTagx);
                return (ListTag)var10000.map(compoundTagx::getString).map(NbtUtils::unpackBlockState).collect(Collectors.toCollection(ListTag::new));
            }).collect(Collectors.toCollection(ListTag::new)));
            compoundTag.remove("palette");
        } else {
            compoundTag.put("palette", (Tag)map.values().stream().collect(Collectors.toCollection(ListTag::new)));
        }

        if (compoundTag.contains("data", 9)) {
            Object2IntMap<String> object2IntMap = new Object2IntOpenHashMap();
            object2IntMap.defaultReturnValue(-1);

            for(int i = 0; i < listTag.size(); ++i) {
                object2IntMap.put(listTag.getString(i), i);
            }

            ListTag listTag2 = compoundTag.getList("data", 10);

            for(int j = 0; j < listTag2.size(); ++j) {
                CompoundTag compoundTag2 = listTag2.getCompound(j);
                String string = compoundTag2.getString("state");
                int k = object2IntMap.getInt(string);
                if (k == -1) {
                    throw new IllegalStateException("Entry " + string + " missing from palette");
                }

                compoundTag2.putInt("state", k);
            }

            compoundTag.put("blocks", listTag2);
            compoundTag.remove("data");
        }

        return compoundTag;
    }

    @VisibleForTesting
    static String packBlockState(CompoundTag compoundTag) {
        StringBuilder stringBuilder = new StringBuilder(compoundTag.getString("Name"));
        if (compoundTag.contains("Properties", 10)) {
            CompoundTag compoundTag2 = compoundTag.getCompound("Properties");
            String string = (String)compoundTag2.getAllKeys().stream().sorted().map((stringx) -> {
                return stringx + ":" + compoundTag2.get(stringx).getAsString();
            }).collect(Collectors.joining(","));
            stringBuilder.append('{').append(string).append('}');
        }

        return stringBuilder.toString();
    }

    @VisibleForTesting
    static CompoundTag unpackBlockState(String string) {
        CompoundTag compoundTag = new CompoundTag();
        int i = string.indexOf(123);
        String string4;
        if (i >= 0) {
            string4 = string.substring(0, i);
            CompoundTag compoundTag2 = new CompoundTag();
            if (i + 2 <= string.length()) {
                String string3 = string.substring(i + 1, string.indexOf(125, i));
                COMMA_SPLITTER.split(string3).forEach((string2) -> {
                    List<String> list = COLON_SPLITTER.splitToList(string2);
                    if (list.size() == 2) {
                        compoundTag2.putString((String)list.get(0), (String)list.get(1));
                    } else {
                        LOGGER.error((String)"Something went wrong parsing: '{}' -- incorrect gamedata!", (Object)string);
                    }

                });
                compoundTag.put("Properties", compoundTag2);
            }
        } else {
            string4 = string;
        }

        compoundTag.putString("Name", string4);
        return compoundTag;
    }

    public static CompoundTag addCurrentDataVersion(CompoundTag compoundTag) {
        int i = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        return addDataVersion(compoundTag, i);
    }

    public static CompoundTag addDataVersion(CompoundTag compoundTag, int i) {
        compoundTag.putInt("DataVersion", i);
        return compoundTag;
    }

    public static int getDataVersion(CompoundTag compoundTag, int i) {
        return compoundTag.contains("DataVersion", 99) ? compoundTag.getInt("DataVersion") : i;
    }
}

