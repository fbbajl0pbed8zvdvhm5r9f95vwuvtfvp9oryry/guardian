package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableMap;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SerializableUUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NbtUtils {
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Reads and returns a GameProfile that has been saved to the passed in NBTTagCompound
     */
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

        if (tag instanceof CompoundTag) {
            CompoundTag compoundTag = (CompoundTag)tag;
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
        return new IntArrayTag(SerializableUUID.uuidToIntArray(uuid));
    }

    /**
     * Reads a UUID from the passed NBTTagCompound.
     */
    public static UUID loadUUID(Tag tag) {
        if (tag.getType() != IntArrayTag.TYPE) {
            throw new IllegalArgumentException("Expected UUID-Tag to be of type " + IntArrayTag.TYPE.getName() + ", but found " + tag.getType().getName() + ".");
        } else {
            int[] is = ((IntArrayTag)tag).getAsIntArray();
            if (is.length != 4) {
                throw new IllegalArgumentException("Expected UUID-Array to be of length 4, but found " + is.length + ".");
            } else {
                return SerializableUUID.uuidFromIntArray(is);
            }
        }
    }

    /**
     * Creates a BlockPos object from the data stored in the passed NBTTagCompound.
     */
    public static BlockPos readBlockPos(CompoundTag tag) {
        return new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
    }

    /**
     * Creates a new NBTTagCompound from a BlockPos.
     */
    public static CompoundTag writeBlockPos(BlockPos pos) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("X", pos.getX());
        compoundTag.putInt("Y", pos.getY());
        compoundTag.putInt("Z", pos.getZ());
        return compoundTag;
    }

    /**
     * Reads a blockstate from the given tag.
     */
    public static BlockState readBlockState(CompoundTag tag) {
        if (!tag.contains("Name", 8)) {
            return Blocks.AIR.defaultBlockState();
        }

        Block block = Registry.BLOCK.get(new ResourceLocation(tag.getString("Name")));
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

    /**
     * Writes the given blockstate to the given tag.
     */
    public static CompoundTag writeBlockState(BlockState state) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", Registry.BLOCK.getKey(state.getBlock()).toString());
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

    public static CompoundTag update(DataFixer dataFixer, DataFixTypes type, CompoundTag compoundTag, int version) {
        return update(dataFixer, type, compoundTag, version, SharedConstants.getCurrentVersion().getWorldVersion());
    }

    public static CompoundTag update(DataFixer dataFixer, DataFixTypes type, CompoundTag compoundTag, int version, int newVersion) {
        return (CompoundTag)dataFixer.update(type.getType(), new Dynamic<>(NbtOps.INSTANCE, compoundTag), version, newVersion).getValue();
    }
}

