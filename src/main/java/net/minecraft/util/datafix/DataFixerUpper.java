package net.minecraft.util.datafix;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataFixerUpper implements DataFixer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<TypeReference, List<Schema>> schemas = Maps.newHashMap();
    private final Map<TypeReference, List<DataFix>> fixes = Maps.newHashMap();
    private final int version;

    public DataFixerUpper(int i) {
        this.version = i;
    }

    public NbtCompound run(TypeReference typeReference, NbtCompound nbtCompound) {
        int i = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        return i >= 1481 ? nbtCompound : this.run(typeReference, nbtCompound, i);
    }

    @Override
    public NbtCompound run(TypeReference typeReference, NbtCompound nbtCompound, int i) {
        try {
            if (i < this.version) {
                nbtCompound = this.runFixes(typeReference, nbtCompound, i);
                nbtCompound = this.runSchemas(typeReference, nbtCompound, i);
            }
        } catch (Throwable throwable) {
            LOGGER.error("Something went wrong upgrading!", throwable);
        }

        return nbtCompound;
    }

    private NbtCompound runFixes(TypeReference typeReference, NbtCompound nbtCompound, int i) {
        List<DataFix> list = this.fixes.get(typeReference);
        if (list != null) {
            for (int j = 0; j < list.size(); j++) {
                DataFix dataFix = list.get(j);
                if (dataFix.getVersion() > i) {
                    nbtCompound = dataFix.run(nbtCompound);
                }
            }
        }

        return nbtCompound;
    }

    private NbtCompound runSchemas(TypeReference typeReference, NbtCompound nbtCompound, int i) {
        List<Schema> list = this.schemas.get(typeReference);
        if (list != null) {
            for (int j = 0; j < list.size(); j++) {
                nbtCompound = list.get(j).run(this, nbtCompound, i);
            }
        }

        return nbtCompound;
    }

    public void register(References references, Schema schema) {
        this.register((TypeReference)references, schema);
    }

    public void register(TypeReference typeReference, Schema schema) {
        this.getList(this.schemas, typeReference).add(schema);
    }

    public void register(TypeReference typeReference, DataFix dataFix) {
        List<DataFix> list = this.getList(this.fixes, typeReference);
        int i = dataFix.getVersion();
        if (i > this.version) {
            LOGGER.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", i, this.version);
        } else {
            if (!list.isEmpty() && Utils.getLast(list).getVersion() > i) {
                for (int j = 0; j < list.size(); j++) {
                    if (list.get(j).getVersion() > i) {
                        list.add(j, dataFix);
                        break;
                    }
                }
            } else {
                list.add(dataFix);
            }
        }
    }

    private <V> List<V> getList(Map<TypeReference, List<V>> map, TypeReference typeReference) {
        List<V> list = map.get(typeReference);
        if (list == null) {
            list = Lists.newArrayList();
            map.put(typeReference, list);
        }

        return list;
    }
}

