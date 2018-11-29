package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.DSL.TypeReference;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.state.State;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NbtUtils {
    private static final Logger LOGGER = LogManager.getLogger();

    @Nullable
    public static GameProfile readProfile(NbtCompound nbtCompound) {
        String string = null;
        String string2 = null;
        if (nbtCompound.contains("Name", 8)) {
            string = nbtCompound.getString("Name");
        }

        if (nbtCompound.contains("Id", 8)) {
            string2 = nbtCompound.getString("Id");
        }

        try {
            UUID uUID;
            try {
                uUID = UUID.fromString(string2);
            } catch (Throwable throwable) {
                uUID = null;
            }

            GameProfile gameProfile = new GameProfile(uUID, string);
            if (nbtCompound.contains("Properties", 10)) {
                NbtCompound nbtCompound2 = nbtCompound.getCompound("Properties");

                for (String string3 : nbtCompound2.getKeys()) {
                    NbtList nbtList = nbtCompound2.getList(string3, 10);

                    for (int i = 0; i < nbtList.size(); i++) {
                        NbtCompound nbtCompound3 = nbtList.getCompound(i);
                        String string4 = nbtCompound3.getString("Value");
                        if (nbtCompound3.contains("Signature", 8)) {
                            gameProfile.getProperties()
                                .put(string3, new com.mojang.authlib.properties.Property(string3, string4, nbtCompound3.getString("Signature")));
                        } else {
                            gameProfile.getProperties().put(string3, new com.mojang.authlib.properties.Property(string3, string4));
                        }
                    }
                }
            }

            return gameProfile;
        } catch (Throwable var13) {
            return null;
        }
    }

    public static NbtCompound writeProfile(NbtCompound nbtCompound, GameProfile gameProfile) {
        if (!StringUtils.isStringEmpty(gameProfile.getName())) {
            nbtCompound.putString("Name", gameProfile.getName());
        }

        if (gameProfile.getId() != null) {
            nbtCompound.putString("Id", gameProfile.getId().toString());
        }

        if (!gameProfile.getProperties().isEmpty()) {
            NbtCompound nbtCompound2 = new NbtCompound();

            for (String string : gameProfile.getProperties().keySet()) {
                NbtList nbtList = new NbtList();

                for (com.mojang.authlib.properties.Property property : gameProfile.getProperties().get(string)) {
                    NbtCompound nbtCompound3 = new NbtCompound();
                    nbtCompound3.putString("Value", property.getValue());
                    if (property.hasSignature()) {
                        nbtCompound3.putString("Signature", property.getSignature());
                    }

                    nbtList.add(nbtCompound3);
                }

                nbtCompound2.put(string, nbtList);
            }

            nbtCompound.put("Properties", nbtCompound2);
        }

        return nbtCompound;
    }

    @VisibleForTesting
    public static boolean matches(@Nullable NbtElement nbtElement, @Nullable NbtElement nbtElement2, boolean bl) {
        if (nbtElement == nbtElement2) {
            return true;
        }

        if (nbtElement == null) {
            return true;
        }

        if (nbtElement2 == null) {
            return false;
        }

        if (!nbtElement.getClass().equals(nbtElement2.getClass())) {
            return false;
        }

        if (nbtElement instanceof NbtCompound) {
            NbtCompound nbtCompound = (NbtCompound)nbtElement;
            NbtCompound nbtCompound2 = (NbtCompound)nbtElement2;

            for (String string : nbtCompound.getKeys()) {
                NbtElement nbtElement3 = nbtCompound.get(string);
                if (!matches(nbtElement3, nbtCompound2.get(string), bl)) {
                    return false;
                }
            }

            return true;
        } else if (nbtElement instanceof NbtList && bl) {
            NbtList nbtList = (NbtList)nbtElement;
            NbtList nbtList2 = (NbtList)nbtElement2;
            if (nbtList.isEmpty()) {
                return nbtList2.isEmpty();
            }

            for (int i = 0; i < nbtList.size(); i++) {
                NbtElement nbtElement4 = nbtList.get(i);
                boolean bl2 = false;

                for (int j = 0; j < nbtList2.size(); j++) {
                    if (matches(nbtElement4, nbtList2.get(j), bl)) {
                        bl2 = true;
                        break;
                    }
                }

                if (!bl2) {
                    return false;
                }
            }

            return true;
        } else {
            return nbtElement.equals(nbtElement2);
        }
    }

    public static NbtCompound writeUuid(UUID uUID) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putLong("M", uUID.getMostSignificantBits());
        nbtCompound.putLong("L", uUID.getLeastSignificantBits());
        return nbtCompound;
    }

    public static UUID readUuid(NbtCompound nbtCompound) {
        return new UUID(nbtCompound.getLong("M"), nbtCompound.getLong("L"));
    }

    public static BlockPos readBlockPos(NbtCompound nbtCompound) {
        return new BlockPos(nbtCompound.getInt("X"), nbtCompound.getInt("Y"), nbtCompound.getInt("Z"));
    }

    public static NbtCompound writeBlockPos(BlockPos blockPos) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putInt("X", blockPos.getX());
        nbtCompound.putInt("Y", blockPos.getY());
        nbtCompound.putInt("Z", blockPos.getZ());
        return nbtCompound;
    }

    public static BlockState readBlockState(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("Name", 8)) {
            return Blocks.AIR.defaultState();
        }

        Block block = Registry.BLOCK.getOrDefault(new Identifier(nbtCompound.getString("Name")));
        BlockState blockState = block.defaultState();
        if (nbtCompound.contains("Properties", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Properties");
            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();

            for (String string : nbtCompound2.getKeys()) {
                Property<?> property = stateDefinition.getProperty(string);
                if (property != null) {
                    blockState = readProperty(blockState, property, string, nbtCompound2, nbtCompound);
                }
            }
        }

        return blockState;
    }

    private static <S extends State<S>, T extends Comparable<T>> S readProperty(
        S state, Property<T> property, String string, NbtCompound nbtCompound, NbtCompound nbtCompound2
    ) {
        Optional<T> optional = property.getValue(nbtCompound.getString(string));
        if (optional.isPresent()) {
            return state.set(property, optional.get());
        }

        LOGGER.warn("Unable to read property: {} with value: {} for blockstate: {}", string, nbtCompound.getString(string), nbtCompound2.toString());
        return state;
    }

    public static NbtCompound writeBlockState(BlockState blockState) {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("Name", Registry.BLOCK.getKey(blockState.getBlock()).toString());
        ImmutableMap<Property<?>, Comparable<?>> immutableMap = blockState.values();
        if (!immutableMap.isEmpty()) {
            NbtCompound nbtCompound2 = new NbtCompound();

            for (Entry<Property<?>, Comparable<?>> entry : immutableMap.entrySet()) {
                Property<?> property = entry.getKey();
                nbtCompound2.putString(property.getName(), writeProperty(property, entry.getValue()));
            }

            nbtCompound.put("Properties", nbtCompound2);
        }

        return nbtCompound;
    }

    private static <T extends Comparable<T>> String writeProperty(Property<T> property, Comparable<?> comparable) {
        return property.getName((T)comparable);
    }

    public static NbtCompound fix(DataFixer dataFixer, TypeReference typeReference, NbtCompound nbtCompound, int i) {
        return fix(dataFixer, typeReference, nbtCompound, i, SharedConstants.m_66841122().getWorldVersion());
    }

    public static NbtCompound fix(DataFixer dataFixer, TypeReference typeReference, NbtCompound nbtCompound, int i, int j) {
        return (NbtCompound)dataFixer.update(typeReference, new Dynamic<>(NbtOps.INSTANCE, nbtCompound), i, j).getValue();
    }
}

