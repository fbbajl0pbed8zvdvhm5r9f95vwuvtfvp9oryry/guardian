package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import org.slf4j.Logger;

public final class NbtUtils {
    private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR = Comparator.<ListTag>comparingInt(listTag -> listTag.getInt(1))
        .thenComparingInt(listTag -> listTag.getInt(0))
        .thenComparingInt(listTag -> listTag.getInt(2));
    private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.<ListTag>comparingDouble(listTag -> listTag.getDouble(1))
        .thenComparingDouble(listTag -> listTag.getDouble(0))
        .thenComparingDouble(listTag -> listTag.getDouble(2));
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
    public static GameProfile readGameProfile(CompoundTag tag) {
        String string = null;
        UUID uUID = null;
        if (tag.contains("Name", 8)) {
            string = tag.getString("Name");
        }

        if (tag.hasUUID("Id")) {
            uUID = tag.getUUID("Id");
        }

        try {
            GameProfile gameProfile = new GameProfile(uUID, string);
            if (tag.contains("Properties", 10)) {
                CompoundTag compoundTag = tag.getCompound("Properties");

                for (String string2 : compoundTag.getAllKeys()) {
                    ListTag listTag = compoundTag.getList(string2, 10);

                    for (int i = 0; i < listTag.size(); i++) {
                        CompoundTag compoundTag2 = listTag.getCompound(i);
                        String string3 = compoundTag2.getString("Value");
                        if (compoundTag2.contains("Signature", 8)) {
                            gameProfile.getProperties()
                                .put(string2, new com.mojang.authlib.properties.Property(string2, string3, compoundTag2.getString("Signature")));
                        } else {
                            gameProfile.getProperties().put(string2, new com.mojang.authlib.properties.Property(string2, string3));
                        }
                    }
                }
            }

            return gameProfile;
        } catch (Throwable var11) {
            return null;
        }
    }

    /**
     * Writes a {@code profile} to the given {@code tag}.
     */
    public static CompoundTag writeGameProfile(CompoundTag tag, GameProfile profile) {
        if (!StringUtil.isNullOrEmpty(profile.getName())) {
            tag.putString("Name", profile.getName());
        }

        if (profile.getId() != null) {
            tag.putUUID("Id", profile.getId());
        }

        if (!profile.getProperties().isEmpty()) {
            CompoundTag compoundTag = new CompoundTag();

            for (String string : profile.getProperties().keySet()) {
                ListTag listTag = new ListTag();

                for (com.mojang.authlib.properties.Property property : profile.getProperties().get(string)) {
                    CompoundTag compoundTag2 = new CompoundTag();
                    compoundTag2.putString("Value", property.getValue());
                    if (property.hasSignature()) {
                        compoundTag2.putString("Signature", property.getSignature());
                    }

                    listTag.add(compoundTag2);
                }

                compoundTag.put(string, listTag);
            }

            tag.put("Properties", compoundTag);
        }

        return tag;
    }

    @VisibleForTesting
    public static boolean compareNbt(@Nullable Tag tag, @Nullable Tag other, boolean compareListTag) {
        if (tag == other) {
            return true;
        }

        if (tag == null) {
            return true;
        }

        if (other == null) {
            return false;
        }

        if (!tag.getClass().equals(other.getClass())) {
            return false;
        }

        if (tag instanceof CompoundTag compoundTag) {
            CompoundTag compoundTag2 = (CompoundTag)other;

            for (String string : compoundTag.getAllKeys()) {
                Tag tag2 = compoundTag.get(string);
                if (!compareNbt(tag2, compoundTag2.get(string), compareListTag)) {
                    return false;
                }
            }

            return true;
        } else if (tag instanceof ListTag && compareListTag) {
            ListTag listTag = (ListTag)tag;
            ListTag listTag2 = (ListTag)other;
            if (listTag.isEmpty()) {
                return listTag2.isEmpty();
            }

            for (int i = 0; i < listTag.size(); i++) {
                Tag tag3 = listTag.get(i);
                boolean bl = false;

                for (int j = 0; j < listTag2.size(); j++) {
                    if (compareNbt(tag3, listTag2.get(j), compareListTag)) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    return false;
                }
            }

            return true;
        } else {
            return tag.equals(other);
        }
    }

    public static IntArrayTag createUUID(UUID uuid) {
        return new IntArrayTag(UUIDUtil.uuidToIntArray(uuid));
    }

    public static UUID loadUUID(Tag tag) {
        if (tag.getType() != IntArrayTag.TYPE) {
            throw new IllegalArgumentException("Expected UUID-Tag to be of type " + IntArrayTag.TYPE.getName() + ", but found " + tag.getType().getName() + ".");
        } else {
            int[] is = ((IntArrayTag)tag).getAsIntArray();
            if (is.length != 4) {
                throw new IllegalArgumentException("Expected UUID-Array to be of length 4, but found " + is.length + ".");
            } else {
                return UUIDUtil.uuidFromIntArray(is);
            }
        }
    }

    public static BlockPos readBlockPos(CompoundTag tag) {
        return new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
    }

    public static CompoundTag writeBlockPos(BlockPos pos) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("X", pos.getX());
        compoundTag.putInt("Y", pos.getY());
        compoundTag.putInt("Z", pos.getZ());
        return compoundTag;
    }

    public static BlockState readBlockState(HolderGetter<Block> blockGetter, CompoundTag tag) {
        if (!tag.contains("Name", 8)) {
            return Blocks.AIR.defaultBlockState();
        }

        ResourceLocation resourceLocation = new ResourceLocation(tag.getString("Name"));
        Optional<? extends Holder<Block>> optional = blockGetter.get(ResourceKey.create(Registries.BLOCK, resourceLocation));
        if (optional.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }

        Block block = optional.get().value();
        BlockState blockState = block.defaultBlockState();
        if (tag.contains("Properties", 10)) {
            CompoundTag compoundTag = tag.getCompound("Properties");
            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();

            for (String string : compoundTag.getAllKeys()) {
                Property<?> property = stateDefinition.getProperty(string);
                if (property != null) {
                    blockState = setValueHelper(blockState, property, string, compoundTag, tag);
                }
            }
        }

        return blockState;
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(
        S stateHolder, Property<T> property, String propertyName, CompoundTag propertiesTag, CompoundTag blockStateTag
    ) {
        Optional<T> optional = property.getValue(propertiesTag.getString(propertyName));
        if (optional.isPresent()) {
            return stateHolder.setValue(property, optional.get());
        }

        LOGGER.warn(
            "Unable to read property: {} with value: {} for blockstate: {}", propertyName, propertiesTag.getString(propertyName), blockStateTag.toString()
        );
        return stateHolder;
    }

    public static CompoundTag writeBlockState(BlockState state) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = state.getValues();
        if (!immutableMap.isEmpty()) {
            CompoundTag compoundTag2 = new CompoundTag();

            for (Entry<Property<?>, Comparable<?>> entry : immutableMap.entrySet()) {
                Property<?> property = entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, entry.getValue()));
            }

            compoundTag.put("Properties", compoundTag2);
        }

        return compoundTag;
    }

    public static CompoundTag writeFluidState(FluidState state) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", BuiltInRegistries.FLUID.getKey(state.getType()).toString());
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = state.getValues();
        if (!immutableMap.isEmpty()) {
            CompoundTag compoundTag2 = new CompoundTag();

            for (Entry<Property<?>, Comparable<?>> entry : immutableMap.entrySet()) {
                Property<?> property = entry.getKey();
                compoundTag2.putString(property.getName(), getName(property, entry.getValue()));
            }

            compoundTag.put("Properties", compoundTag2);
        }

        return compoundTag;
    }

    private static <T extends Comparable<T>> String getName(Property<T> property, Comparable<?> value) {
        return property.getName((T)value);
    }

    public static String prettyPrint(Tag tag) {
        return prettyPrint(tag, false);
    }

    public static String prettyPrint(Tag tag, boolean prettyPrintArray) {
        return prettyPrint(new StringBuilder(), tag, 0, prettyPrintArray).toString();
    }

    public static StringBuilder prettyPrint(StringBuilder stringBuilder, Tag tag, int indentLevel, boolean prettyPrintArray) {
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
                int i = bs.length;
                indent(indentLevel, stringBuilder).append("byte[").append(i).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);

                    for (int j = 0; j < bs.length; j++) {
                        if (j != 0) {
                            stringBuilder.append(',');
                        }

                        if (j % 16 == 0 && j / 16 > 0) {
                            stringBuilder.append('\n');
                            if (j < bs.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        } else if (j != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%02X", bs[j] & 255));
                    }
                } else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }

                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                break;
            case 9:
                ListTag listTag = (ListTag)tag;
                int k = listTag.size();
                int l = listTag.getElementType();
                String string = l == 0 ? "undefined" : TagTypes.getType(l).getPrettyName();
                indent(indentLevel, stringBuilder).append("list<").append(string).append(">[").append(k).append("] [");
                if (k != 0) {
                    stringBuilder.append('\n');
                }

                for (int m = 0; m < k; m++) {
                    if (m != 0) {
                        stringBuilder.append(",\n");
                    }

                    indent(indentLevel + 1, stringBuilder);
                    prettyPrint(stringBuilder, listTag.get(m), indentLevel + 1, prettyPrintArray);
                }

                if (k != 0) {
                    stringBuilder.append('\n');
                }

                indent(indentLevel, stringBuilder).append(']');
                break;
            case 10:
                CompoundTag compoundTag = (CompoundTag)tag;
                List<String> list = Lists.newArrayList(compoundTag.getAllKeys());
                Collections.sort(list);
                indent(indentLevel, stringBuilder).append('{');
                if (stringBuilder.length() - stringBuilder.lastIndexOf("\n") > 2 * (indentLevel + 1)) {
                    stringBuilder.append('\n');
                    indent(indentLevel + 1, stringBuilder);
                }

                int r = list.stream().mapToInt(String::length).max().orElse(0);
                String string2 = Strings.repeat(" ", r);

                for (int s = 0; s < list.size(); s++) {
                    if (s != 0) {
                        stringBuilder.append(",\n");
                    }

                    String string3 = list.get(s);
                    indent(indentLevel + 1, stringBuilder)
                        .append('"')
                        .append(string3)
                        .append('"')
                        .append(string2, 0, string2.length() - string3.length())
                        .append(": ");
                    prettyPrint(stringBuilder, compoundTag.get(string3), indentLevel + 1, prettyPrintArray);
                }

                if (!list.isEmpty()) {
                    stringBuilder.append('\n');
                }

                indent(indentLevel, stringBuilder).append('}');
                break;
            case 11:
                IntArrayTag intArrayTag = (IntArrayTag)tag;
                int[] is = intArrayTag.getAsIntArray();
                int n = 0;

                for (int o : is) {
                    n = Math.max(n, String.format(Locale.ROOT, "%X", o).length());
                }

                int p = is.length;
                indent(indentLevel, stringBuilder).append("int[").append(p).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);

                    for (int q = 0; q < is.length; q++) {
                        if (q != 0) {
                            stringBuilder.append(',');
                        }

                        if (q % 16 == 0 && q / 16 > 0) {
                            stringBuilder.append('\n');
                            if (q < is.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        } else if (q != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + n + "X", is[q]));
                    }
                } else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }

                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                break;
            case 12:
                LongArrayTag longArrayTag = (LongArrayTag)tag;
                long[] ls = longArrayTag.getAsLongArray();
                long t = 0L;

                for (long u : ls) {
                    t = Math.max(t, String.format(Locale.ROOT, "%X", u).length());
                }

                long v = ls.length;
                indent(indentLevel, stringBuilder).append("long[").append(v).append("] {\n");
                if (prettyPrintArray) {
                    indent(indentLevel + 1, stringBuilder);

                    for (int w = 0; w < ls.length; w++) {
                        if (w != 0) {
                            stringBuilder.append(',');
                        }

                        if (w % 16 == 0 && w / 16 > 0) {
                            stringBuilder.append('\n');
                            if (w < ls.length) {
                                indent(indentLevel + 1, stringBuilder);
                            }
                        } else if (w != 0) {
                            stringBuilder.append(' ');
                        }

                        stringBuilder.append(String.format(Locale.ROOT, "0x%0" + t + "X", ls[w]));
                    }
                } else {
                    indent(indentLevel + 1, stringBuilder).append(" // Skipped, supply withBinaryBlobs true");
                }

                stringBuilder.append('\n');
                indent(indentLevel, stringBuilder).append('}');
                break;
            default:
                stringBuilder.append("<UNKNOWN :(>");
        }

        return stringBuilder;
    }

    private static StringBuilder indent(int indentLevel, StringBuilder stringBuilder) {
        int i = stringBuilder.lastIndexOf("\n") + 1;
        int j = stringBuilder.length() - i;

        for (int k = 0; k < 2 * indentLevel - j; k++) {
            stringBuilder.append(' ');
        }

        return stringBuilder;
    }

    public static CompoundTag update(DataFixer dataFixer, DataFixTypes type, CompoundTag compoundTag, int version) {
        return update(dataFixer, type, compoundTag, version, SharedConstants.getCurrentVersion().getWorldVersion());
    }

    public static CompoundTag update(DataFixer dataFixer, DataFixTypes type, CompoundTag compoundTag, int version, int newVersion) {
        return (CompoundTag)dataFixer.update(type.getType(), new Dynamic<>(NbtOps.INSTANCE, compoundTag), version, newVersion).getValue();
    }

    public static Component toPrettyComponent(Tag tag) {
        return new TextComponentTagVisitor("", 0).visit(tag);
    }

    public static String structureToSnbt(CompoundTag tag) {
        return new SnbtPrinterTagVisitor().visit(packStructureTemplate(tag));
    }

    public static CompoundTag snbtToStructure(String text) throws CommandSyntaxException {
        return unpackStructureTemplate(TagParser.parseTag(text));
    }

    @VisibleForTesting
    static CompoundTag packStructureTemplate(CompoundTag tag) {
        boolean bl = tag.contains("palettes", 9);
        ListTag listTag;
        if (bl) {
            listTag = tag.getList("palettes", 9).getList(0);
        } else {
            listTag = tag.getList("palette", 10);
        }

        ListTag listTag3 = listTag.stream()
            .map(CompoundTag.class::cast)
            .map(NbtUtils::packBlockState)
            .map(StringTag::valueOf)
            .collect(Collectors.toCollection(ListTag::new));
        tag.put("palette", listTag3);
        if (bl) {
            ListTag listTag4 = new ListTag();
            ListTag listTag5 = tag.getList("palettes", 9);
            listTag5.stream().map(ListTag.class::cast).forEach(paletteTag -> {
                CompoundTag compoundTag = new CompoundTag();

                for (int i = 0; i < paletteTag.size(); i++) {
                    compoundTag.putString(listTag3.getString(i), packBlockState(paletteTag.getCompound(i)));
                }

                listTag4.add(compoundTag);
            });
            tag.put("palettes", listTag4);
        }

        if (tag.contains("entities", 9)) {
            ListTag listTag6 = tag.getList("entities", 10);
            ListTag listTag7 = listTag6.stream()
                .map(CompoundTag.class::cast)
                .sorted(Comparator.comparing(entityTag -> entityTag.getList("pos", 6), YXZ_LISTTAG_DOUBLE_COMPARATOR))
                .collect(Collectors.toCollection(ListTag::new));
            tag.put("entities", listTag7);
        }

        ListTag listTag8 = tag.getList("blocks", 10)
            .stream()
            .map(CompoundTag.class::cast)
            .sorted(Comparator.comparing(blockTag -> blockTag.getList("pos", 3), YXZ_LISTTAG_INT_COMPARATOR))
            .peek(blockTag -> blockTag.putString("state", listTag3.getString(blockTag.getInt("state"))))
            .collect(Collectors.toCollection(ListTag::new));
        tag.put("data", listTag8);
        tag.remove("blocks");
        return tag;
    }

    @VisibleForTesting
    static CompoundTag unpackStructureTemplate(CompoundTag tag) {
        ListTag listTag = tag.getList("palette", 8);
        Map<String, Tag> map = listTag.stream()
            .map(StringTag.class::cast)
            .map(StringTag::getAsString)
            .collect(ImmutableMap.toImmutableMap(Function.identity(), NbtUtils::unpackBlockState));
        if (tag.contains("palettes", 9)) {
            tag.put(
                "palettes",
                tag.getList("palettes", 10)
                    .stream()
                    .map(CompoundTag.class::cast)
                    .map(
                        paletteTag -> map.keySet()
                            .stream()
                            .map(paletteTag::getString)
                            .map(NbtUtils::unpackBlockState)
                            .collect(Collectors.toCollection(ListTag::new))
                    )
                    .collect(Collectors.toCollection(ListTag::new))
            );
            tag.remove("palette");
        } else {
            tag.put("palette", map.values().stream().collect(Collectors.toCollection(ListTag::new)));
        }

        if (tag.contains("data", 9)) {
            Object2IntMap<String> object2IntMap = new Object2IntOpenHashMap<>();
            object2IntMap.defaultReturnValue(-1);

            for (int i = 0; i < listTag.size(); i++) {
                object2IntMap.put(listTag.getString(i), i);
            }

            ListTag listTag2 = tag.getList("data", 10);

            for (int j = 0; j < listTag2.size(); j++) {
                CompoundTag compoundTag = listTag2.getCompound(j);
                String string = compoundTag.getString("state");
                int k = object2IntMap.getInt(string);
                if (k == -1) {
                    throw new IllegalStateException("Entry " + string + " missing from palette");
                }

                compoundTag.putInt("state", k);
            }

            tag.put("blocks", listTag2);
            tag.remove("data");
        }

        return tag;
    }

    @VisibleForTesting
    static String packBlockState(CompoundTag tag) {
        StringBuilder stringBuilder = new StringBuilder(tag.getString("Name"));
        if (tag.contains("Properties", 10)) {
            CompoundTag compoundTag = tag.getCompound("Properties");
            String string = compoundTag.getAllKeys()
                .stream()
                .sorted()
                .map(propertyKey -> propertyKey + ":" + compoundTag.get(propertyKey).getAsString())
                .collect(Collectors.joining(","));
            stringBuilder.append('{').append(string).append('}');
        }

        return stringBuilder.toString();
    }

    @VisibleForTesting
    static CompoundTag unpackBlockState(String blockStateText) {
        CompoundTag compoundTag = new CompoundTag();
        int i = blockStateText.indexOf(123);
        String string;
        if (i >= 0) {
            string = blockStateText.substring(0, i);
            CompoundTag compoundTag2 = new CompoundTag();
            if (i + 2 <= blockStateText.length()) {
                String string2 = blockStateText.substring(i + 1, blockStateText.indexOf(125, i));
                COMMA_SPLITTER.split(string2).forEach(stateMetadata -> {
                    List<String> list = COLON_SPLITTER.splitToList(stateMetadata);
                    if (list.size() == 2) {
                        compoundTag2.putString(list.get(0), list.get(1));
                    } else {
                        LOGGER.error("Something went wrong parsing: '{}' -- incorrect gamedata!", blockStateText);
                    }
                });
                compoundTag.put("Properties", compoundTag2);
            }
        } else {
            string = blockStateText;
        }

        compoundTag.putString("Name", string);
        return compoundTag;
    }
}

