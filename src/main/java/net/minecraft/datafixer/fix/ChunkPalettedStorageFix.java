package net.minecraft.datafixer.fix;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.class_3582$class_9855;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.collection.Int2ObjectBiMap;
import net.minecraft.util.math.WordPackedArray;
import org.slf4j.Logger;

public class ChunkPalettedStorageFix extends DataFix {
    private static final int field_29871 = 128;
    private static final int field_29872 = 64;
    private static final int field_29873 = 32;
    private static final int field_29874 = 16;
    private static final int field_29875 = 8;
    private static final int field_29876 = 4;
    private static final int field_29877 = 2;
    private static final int field_29878 = 1;
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int field_29870 = 4096;

    public ChunkPalettedStorageFix(Schema schema, boolean bl) {
        super(schema, bl);
    }

    public static String getName(Dynamic<?> dynamic) {
        return dynamic.get("Name").asString("");
    }

    public static String getProperty(Dynamic<?> dynamic, String propertyKey) {
        return dynamic.get("Properties").get(propertyKey).asString("");
    }

    public static int addTo(Int2ObjectBiMap<Dynamic<?>> int2ObjectBiMap, Dynamic<?> dynamic) {
        int i = int2ObjectBiMap.getRawId(dynamic);
        if (i == -1) {
            i = int2ObjectBiMap.add(dynamic);
        }

        return i;
    }

    private Dynamic<?> fixChunk(Dynamic<?> chunkDynamic) {
        Optional<? extends Dynamic<?>> optional = chunkDynamic.get("Level").result();
        return optional.isPresent() && optional.get().get("Sections").asStreamOpt().result().isPresent()
            ? chunkDynamic.set("Level", new ChunkPalettedStorageFix.Level((Dynamic<?>)optional.get()).transform())
            : chunkDynamic;
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.CHUNK);
        Type<?> type2 = this.getOutputSchema().getType(TypeReferences.CHUNK);
        return this.writeFixAndRead("ChunkPalettedStorageFix", type, type2, this::fixChunk);
    }

    public static int getSideToUpgradeFlag(boolean west, boolean east, boolean north, boolean south) {
        int i = 0;
        if (north) {
            if (east) {
                i |= 2;
            } else if (west) {
                i |= 128;
            } else {
                i |= 1;
            }
        } else if (south) {
            if (west) {
                i |= 32;
            } else if (east) {
                i |= 8;
            } else {
                i |= 16;
            }
        } else if (east) {
            i |= 4;
        } else if (west) {
            i |= 64;
        }

        return i;
    }

    static class ChunkNibbleArray {
        private static final int CONTENTS_LENGTH = 2048;
        private static final int field_29880 = 4;
        private final byte[] contents;

        public ChunkNibbleArray() {
            this.contents = new byte[2048];
        }

        public ChunkNibbleArray(byte[] contents) {
            this.contents = contents;
            if (contents.length != 2048) {
                throw new IllegalArgumentException("ChunkNibbleArrays should be 2048 bytes not: " + contents.length);
            }
        }

        public int get(int x, int y, int z) {
            int i = this.getRawIndex(y << 8 | z << 4 | x);
            return this.usesLowNibble(y << 8 | z << 4 | x) ? this.contents[i] & 15 : this.contents[i] >> 4 & 15;
        }

        private boolean usesLowNibble(int index) {
            return (index & 1) == 0;
        }

        private int getRawIndex(int index) {
            return index >> 1;
        }
    }

    public enum Facing {
        DOWN(ChunkPalettedStorageFix.Facing.Direction.NEGATIVE, ChunkPalettedStorageFix.Facing.Axis.Y),
        UP(ChunkPalettedStorageFix.Facing.Direction.POSITIVE, ChunkPalettedStorageFix.Facing.Axis.Y),
        NORTH(ChunkPalettedStorageFix.Facing.Direction.NEGATIVE, ChunkPalettedStorageFix.Facing.Axis.Z),
        SOUTH(ChunkPalettedStorageFix.Facing.Direction.POSITIVE, ChunkPalettedStorageFix.Facing.Axis.Z),
        WEST(ChunkPalettedStorageFix.Facing.Direction.NEGATIVE, ChunkPalettedStorageFix.Facing.Axis.X),
        EAST(ChunkPalettedStorageFix.Facing.Direction.POSITIVE, ChunkPalettedStorageFix.Facing.Axis.X);

        private final ChunkPalettedStorageFix.Facing.Axis axis;
        private final ChunkPalettedStorageFix.Facing.Direction direction;

        Facing(final ChunkPalettedStorageFix.Facing.Direction direction, final ChunkPalettedStorageFix.Facing.Axis axis) {
            this.axis = axis;
            this.direction = direction;
        }

        public ChunkPalettedStorageFix.Facing.Direction getDirection() {
            return this.direction;
        }

        public ChunkPalettedStorageFix.Facing.Axis getAxis() {
            return this.axis;
        }

        public enum Axis {
            X,
            Y,
            Z;
        }

        public enum Direction {
            POSITIVE(1),
            NEGATIVE(-1);

            private final int offset;

            Direction(final int offset) {
                this.offset = offset;
            }

            public int getOffset() {
                return this.offset;
            }
        }
    }

    static final class Level {
        private int sidesToUpgrade;
        private final ChunkPalettedStorageFix.Section[] sections = new ChunkPalettedStorageFix.Section[16];
        private final Dynamic<?> level;
        private final int x;
        private final int z;
        private final Int2ObjectMap<Dynamic<?>> blockEntities = new Int2ObjectLinkedOpenHashMap<>(16);

        public Level(Dynamic<?> chunkTag) {
            this.level = chunkTag;
            this.x = chunkTag.get("xPos").asInt(0) << 4;
            this.z = chunkTag.get("zPos").asInt(0) << 4;
            chunkTag.get("TileEntities").asStreamOpt().ifSuccess(stream -> stream.forEach(blockEntityTag -> {
                int ix = blockEntityTag.get("x").asInt(0) - this.x & 15;
                int j = blockEntityTag.get("y").asInt(0);
                int k = blockEntityTag.get("z").asInt(0) - this.z & 15;
                int l = j << 8 | k << 4 | ix;
                if (this.blockEntities.put(l, (Dynamic<?>)blockEntityTag) != null) {
                    ChunkPalettedStorageFix.LOGGER.warn("In chunk: {}x{} found a duplicate block entity at position: [{}, {}, {}]", this.x, this.z, ix, j, k);
                }
            }));
            boolean bl = chunkTag.get("convertedFromAlphaFormat").asBoolean(false);
            chunkTag.get("Sections").asStreamOpt().ifSuccess(stream -> stream.forEach(sectionTag -> {
                ChunkPalettedStorageFix.Section sectionx = new ChunkPalettedStorageFix.Section((Dynamic<?>)sectionTag);
                this.sidesToUpgrade = sectionx.visit(this.sidesToUpgrade);
                this.sections[sectionx.y] = sectionx;
            }));

            for (ChunkPalettedStorageFix.Section section : this.sections) {
                if (section != null) {
                    for (Entry<IntList> entry : section.inPlaceUpdates.int2ObjectEntrySet()) {
                        int i = section.y << 12;
                        switch (entry.getIntKey()) {
                            case 2:
                                for (int j : entry.getValue()) {
                                    j |= i;
                                    Dynamic<?> dynamic = this.getBlock(j);
                                    if ("minecraft:grass_block".equals(ChunkPalettedStorageFix.getName(dynamic))) {
                                        String string = ChunkPalettedStorageFix.getName(this.getBlock(adjacentTo(j, ChunkPalettedStorageFix.Facing.UP)));
                                        if ("minecraft:snow".equals(string) || "minecraft:snow_layer".equals(string)) {
                                            this.setBlock(j, class_3582$class_9855.field_52405);
                                        }
                                    }
                                }
                                break;
                            case 3:
                                for (int k : entry.getValue()) {
                                    k |= i;
                                    Dynamic<?> dynamic2 = this.getBlock(k);
                                    if ("minecraft:podzol".equals(ChunkPalettedStorageFix.getName(dynamic2))) {
                                        String string2 = ChunkPalettedStorageFix.getName(this.getBlock(adjacentTo(k, ChunkPalettedStorageFix.Facing.UP)));
                                        if ("minecraft:snow".equals(string2) || "minecraft:snow_layer".equals(string2)) {
                                            this.setBlock(k, class_3582$class_9855.field_52404);
                                        }
                                    }
                                }
                                break;
                            case 25:
                                for (int m : entry.getValue()) {
                                    m |= i;
                                    Dynamic<?> dynamic4 = this.removeBlockEntity(m);
                                    if (dynamic4 != null) {
                                        String string4 = Boolean.toString(dynamic4.get("powered").asBoolean(false))
                                            + (byte)Math.min(Math.max(dynamic4.get("note").asInt(0), 0), 24);
                                        this.setBlock(
                                            m, class_3582$class_9855.field_52416.getOrDefault(string4, class_3582$class_9855.field_52416.get("false0"))
                                        );
                                    }
                                }
                                break;
                            case 26:
                                for (int n : entry.getValue()) {
                                    n |= i;
                                    Dynamic<?> dynamic5 = this.getBlockEntity(n);
                                    Dynamic<?> dynamic6 = this.getBlock(n);
                                    if (dynamic5 != null) {
                                        int o = dynamic5.get("color").asInt(0);
                                        if (o != 14 && o >= 0 && o < 16) {
                                            String string5 = ChunkPalettedStorageFix.getProperty(dynamic6, "facing")
                                                + ChunkPalettedStorageFix.getProperty(dynamic6, "occupied")
                                                + ChunkPalettedStorageFix.getProperty(dynamic6, "part")
                                                + o;
                                            if (class_3582$class_9855.field_52418.containsKey(string5)) {
                                                this.setBlock(n, class_3582$class_9855.field_52418.get(string5));
                                            }
                                        }
                                    }
                                }
                                break;
                            case 64:
                            case 71:
                            case 193:
                            case 194:
                            case 195:
                            case 196:
                            case 197:
                                for (int u : entry.getValue()) {
                                    u |= i;
                                    Dynamic<?> dynamic12 = this.getBlock(u);
                                    if (ChunkPalettedStorageFix.getName(dynamic12).endsWith("_door")) {
                                        Dynamic<?> dynamic13 = this.getBlock(u);
                                        if ("lower".equals(ChunkPalettedStorageFix.getProperty(dynamic13, "half"))) {
                                            int v = adjacentTo(u, ChunkPalettedStorageFix.Facing.UP);
                                            Dynamic<?> dynamic14 = this.getBlock(v);
                                            String string13 = ChunkPalettedStorageFix.getName(dynamic13);
                                            if (string13.equals(ChunkPalettedStorageFix.getName(dynamic14))) {
                                                String string14 = ChunkPalettedStorageFix.getProperty(dynamic13, "facing");
                                                String string15 = ChunkPalettedStorageFix.getProperty(dynamic13, "open");
                                                String string16 = bl ? "left" : ChunkPalettedStorageFix.getProperty(dynamic14, "hinge");
                                                String string17 = bl ? "false" : ChunkPalettedStorageFix.getProperty(dynamic14, "powered");
                                                this.setBlock(
                                                    u, class_3582$class_9855.field_52415.get(string13 + string14 + "lower" + string16 + string15 + string17)
                                                );
                                                this.setBlock(
                                                    v, class_3582$class_9855.field_52415.get(string13 + string14 + "upper" + string16 + string15 + string17)
                                                );
                                            }
                                        }
                                    }
                                }
                                break;
                            case 86:
                                for (int r : entry.getValue()) {
                                    r |= i;
                                    Dynamic<?> dynamic9 = this.getBlock(r);
                                    if ("minecraft:carved_pumpkin".equals(ChunkPalettedStorageFix.getName(dynamic9))) {
                                        String string7 = ChunkPalettedStorageFix.getName(this.getBlock(adjacentTo(r, ChunkPalettedStorageFix.Facing.DOWN)));
                                        if ("minecraft:grass_block".equals(string7) || "minecraft:dirt".equals(string7)) {
                                            this.setBlock(r, class_3582$class_9855.field_52403);
                                        }
                                    }
                                }
                                break;
                            case 110:
                                for (int l : entry.getValue()) {
                                    l |= i;
                                    Dynamic<?> dynamic3 = this.getBlock(l);
                                    if ("minecraft:mycelium".equals(ChunkPalettedStorageFix.getName(dynamic3))) {
                                        String string3 = ChunkPalettedStorageFix.getName(this.getBlock(adjacentTo(l, ChunkPalettedStorageFix.Facing.UP)));
                                        if ("minecraft:snow".equals(string3) || "minecraft:snow_layer".equals(string3)) {
                                            this.setBlock(l, class_3582$class_9855.field_52406);
                                        }
                                    }
                                }
                                break;
                            case 140:
                                for (int s : entry.getValue()) {
                                    s |= i;
                                    Dynamic<?> dynamic10 = this.removeBlockEntity(s);
                                    if (dynamic10 != null) {
                                        String string8 = dynamic10.get("Item").asString("") + dynamic10.get("Data").asInt(0);
                                        this.setBlock(
                                            s, class_3582$class_9855.field_52413.getOrDefault(string8, class_3582$class_9855.field_52413.get("minecraft:air0"))
                                        );
                                    }
                                }
                                break;
                            case 144:
                                for (int t : entry.getValue()) {
                                    t |= i;
                                    Dynamic<?> dynamic11 = this.getBlockEntity(t);
                                    if (dynamic11 != null) {
                                        String string9 = String.valueOf(dynamic11.get("SkullType").asInt(0));
                                        String string10 = ChunkPalettedStorageFix.getProperty(this.getBlock(t), "facing");
                                        String string12;
                                        if (!"up".equals(string10) && !"down".equals(string10)) {
                                            string12 = string9 + string10;
                                        } else {
                                            string12 = string9 + dynamic11.get("Rot").asInt(0);
                                        }

                                        dynamic11.remove("SkullType");
                                        dynamic11.remove("facing");
                                        dynamic11.remove("Rot");
                                        this.setBlock(
                                            t, class_3582$class_9855.field_52414.getOrDefault(string12, class_3582$class_9855.field_52414.get("0north"))
                                        );
                                    }
                                }
                                break;
                            case 175:
                                for (int w : entry.getValue()) {
                                    w |= i;
                                    Dynamic<?> dynamic15 = this.getBlock(w);
                                    if ("upper".equals(ChunkPalettedStorageFix.getProperty(dynamic15, "half"))) {
                                        Dynamic<?> dynamic16 = this.getBlock(adjacentTo(w, ChunkPalettedStorageFix.Facing.DOWN));
                                        String string18 = ChunkPalettedStorageFix.getName(dynamic16);
                                        switch (string18) {
                                            case "minecraft:sunflower":
                                                this.setBlock(w, class_3582$class_9855.field_52407);
                                                break;
                                            case "minecraft:lilac":
                                                this.setBlock(w, class_3582$class_9855.field_52408);
                                                break;
                                            case "minecraft:tall_grass":
                                                this.setBlock(w, class_3582$class_9855.field_52409);
                                                break;
                                            case "minecraft:large_fern":
                                                this.setBlock(w, class_3582$class_9855.field_52410);
                                                break;
                                            case "minecraft:rose_bush":
                                                this.setBlock(w, class_3582$class_9855.field_52411);
                                                break;
                                            case "minecraft:peony":
                                                this.setBlock(w, class_3582$class_9855.field_52412);
                                        }
                                    }
                                }
                                break;
                            case 176:
                            case 177:
                                for (int p : entry.getValue()) {
                                    p |= i;
                                    Dynamic<?> dynamic7 = this.getBlockEntity(p);
                                    Dynamic<?> dynamic8 = this.getBlock(p);
                                    if (dynamic7 != null) {
                                        int q = dynamic7.get("Base").asInt(0);
                                        if (q != 15 && q >= 0 && q < 16) {
                                            String string6 = ChunkPalettedStorageFix.getProperty(dynamic8, entry.getIntKey() == 176 ? "rotation" : "facing")
                                                + "_"
                                                + q;
                                            if (class_3582$class_9855.field_52419.containsKey(string6)) {
                                                this.setBlock(p, class_3582$class_9855.field_52419.get(string6));
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }

        @Nullable
        private Dynamic<?> getBlockEntity(int packedLocalPos) {
            return this.blockEntities.get(packedLocalPos);
        }

        @Nullable
        private Dynamic<?> removeBlockEntity(int packedLocalPos) {
            return this.blockEntities.remove(packedLocalPos);
        }

        public static int adjacentTo(int packedLocalPos, ChunkPalettedStorageFix.Facing direction) {
            return switch (direction.getAxis()) {
                case X -> {
                    int i = (packedLocalPos & 15) + direction.getDirection().getOffset();
                    yield i >= 0 && i <= 15 ? packedLocalPos & -16 | i : -1;
                }
                case Y -> {
                    int j = (packedLocalPos >> 8) + direction.getDirection().getOffset();
                    yield j >= 0 && j <= 255 ? packedLocalPos & 0xFF | j << 8 : -1;
                }
                case Z -> {
                    int k = (packedLocalPos >> 4 & 15) + direction.getDirection().getOffset();
                    yield k >= 0 && k <= 15 ? packedLocalPos & -241 | k << 4 : -1;
                }
            };
        }

        private void setBlock(int packedLocalPos, Dynamic<?> dynamic) {
            if (packedLocalPos >= 0 && packedLocalPos <= 65535) {
                ChunkPalettedStorageFix.Section section = this.getSection(packedLocalPos);
                if (section != null) {
                    section.setBlock(packedLocalPos & 4095, dynamic);
                }
            }
        }

        @Nullable
        private ChunkPalettedStorageFix.Section getSection(int packedLocalPos) {
            int i = packedLocalPos >> 12;
            return i < this.sections.length ? this.sections[i] : null;
        }

        public Dynamic<?> getBlock(int packedLocalPos) {
            if (packedLocalPos >= 0 && packedLocalPos <= 65535) {
                ChunkPalettedStorageFix.Section section = this.getSection(packedLocalPos);
                return section == null ? class_3582$class_9855.field_52420 : section.getBlock(packedLocalPos & 4095);
            } else {
                return class_3582$class_9855.field_52420;
            }
        }

        public Dynamic<?> transform() {
            Dynamic<?> dynamic = this.level;
            if (this.blockEntities.isEmpty()) {
                dynamic = dynamic.remove("TileEntities");
            } else {
                dynamic = dynamic.set("TileEntities", dynamic.createList(this.blockEntities.values().stream()));
            }

            Dynamic<?> dynamic2 = dynamic.emptyMap();
            List<Dynamic<?>> list = Lists.newArrayList();

            for (ChunkPalettedStorageFix.Section section : this.sections) {
                if (section != null) {
                    list.add(section.transform());
                    dynamic2 = dynamic2.set(String.valueOf(section.y), dynamic2.createIntList(Arrays.stream(section.innerPositions.toIntArray())));
                }
            }

            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Sides", dynamic3.createByte((byte)this.sidesToUpgrade));
            dynamic3 = dynamic3.set("Indices", dynamic2);
            return dynamic.set("UpgradeData", dynamic3).set("Sections", dynamic3.createList(list.stream()));
        }
    }

    static class Section {
        private final Int2ObjectBiMap<Dynamic<?>> paletteMap = Int2ObjectBiMap.create(32);
        private final List<Dynamic<?>> paletteData;
        private final Dynamic<?> section;
        private final boolean hasBlocks;
        final Int2ObjectMap<IntList> inPlaceUpdates = new Int2ObjectLinkedOpenHashMap<>();
        final IntList innerPositions = new IntArrayList();
        public final int y;
        private final Set<Dynamic<?>> seenStates = Sets.newIdentityHashSet();
        private final int[] states = new int[4096];

        public Section(Dynamic<?> section) {
            this.paletteData = Lists.newArrayList();
            this.section = section;
            this.y = section.get("Y").asInt(0);
            this.hasBlocks = section.get("Blocks").result().isPresent();
        }

        public Dynamic<?> getBlock(int index) {
            if (index >= 0 && index <= 4095) {
                Dynamic<?> dynamic = this.paletteMap.get(this.states[index]);
                return dynamic == null ? class_3582$class_9855.field_52420 : dynamic;
            } else {
                return class_3582$class_9855.field_52420;
            }
        }

        public void setBlock(int pos, Dynamic<?> dynamic) {
            if (this.seenStates.add(dynamic)) {
                this.paletteData.add("%%FILTER_ME%%".equals(ChunkPalettedStorageFix.getName(dynamic)) ? class_3582$class_9855.field_52420 : dynamic);
            }

            this.states[pos] = ChunkPalettedStorageFix.addTo(this.paletteMap, dynamic);
        }

        public int visit(int sidesToUpgrade) {
            if (!this.hasBlocks) {
                return sidesToUpgrade;
            }

            ByteBuffer byteBuffer = this.section.get("Blocks").asByteBufferOpt().result().get();
            ChunkPalettedStorageFix.ChunkNibbleArray chunkNibbleArray = this.section
                .get("Data")
                .asByteBufferOpt()
                .map(byteBufferx -> new ChunkPalettedStorageFix.ChunkNibbleArray(DataFixUtils.toArray(byteBufferx)))
                .result()
                .orElseGet(ChunkPalettedStorageFix.ChunkNibbleArray::new);
            ChunkPalettedStorageFix.ChunkNibbleArray chunkNibbleArray2 = this.section
                .get("Add")
                .asByteBufferOpt()
                .map(byteBufferx -> new ChunkPalettedStorageFix.ChunkNibbleArray(DataFixUtils.toArray(byteBufferx)))
                .result()
                .orElseGet(ChunkPalettedStorageFix.ChunkNibbleArray::new);
            this.seenStates.add(class_3582$class_9855.field_52420);
            ChunkPalettedStorageFix.addTo(this.paletteMap, class_3582$class_9855.field_52420);
            this.paletteData.add(class_3582$class_9855.field_52420);

            for (int i = 0; i < 4096; i++) {
                int j = i & 15;
                int k = i >> 8 & 15;
                int l = i >> 4 & 15;
                int m = chunkNibbleArray2.get(j, k, l) << 12 | (byteBuffer.get(i) & 255) << 4 | chunkNibbleArray.get(j, k, l);
                if (class_3582$class_9855.field_52402.get(m >> 4)) {
                    this.addInPlaceUpdate(m >> 4, i);
                }

                if (class_3582$class_9855.field_52401.get(m >> 4)) {
                    int n = ChunkPalettedStorageFix.getSideToUpgradeFlag(j == 0, j == 15, l == 0, l == 15);
                    if (n == 0) {
                        this.innerPositions.add(i);
                    } else {
                        sidesToUpgrade |= n;
                    }
                }

                this.setBlock(i, BlockStateFlattening.lookupState(m));
            }

            return sidesToUpgrade;
        }

        private void addInPlaceUpdate(int section, int index) {
            IntList intList = this.inPlaceUpdates.get(section);
            if (intList == null) {
                intList = new IntArrayList();
                this.inPlaceUpdates.put(section, intList);
            }

            intList.add(index);
        }

        public Dynamic<?> transform() {
            Dynamic<?> dynamic = this.section;
            if (!this.hasBlocks) {
                return dynamic;
            }

            dynamic = dynamic.set("Palette", dynamic.createList(this.paletteData.stream()));
            int i = Math.max(4, DataFixUtils.ceillog2(this.seenStates.size()));
            WordPackedArray wordPackedArray = new WordPackedArray(i, 4096);

            for (int j = 0; j < this.states.length; j++) {
                wordPackedArray.set(j, this.states[j]);
            }

            dynamic = dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(wordPackedArray.getAlignedArray())));
            dynamic = dynamic.remove("Blocks");
            dynamic = dynamic.remove("Data");
            return dynamic.remove("Add");
        }
    }
}

