package net.minecraft.world.level;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.WeightedEntry;

public class SpawnData extends WeightedEntry.IntrusiveBase {
    public static final int DEFAULT_WEIGHT = 1;
    public static final String DEFAULT_TYPE = "minecraft:pig";
    private final CompoundTag tag;

    public SpawnData() {
        super(1);
        this.tag = new CompoundTag();
        this.tag.putString("id", "minecraft:pig");
    }

    public SpawnData(CompoundTag tag) {
        this(tag.contains("Weight", 99) ? tag.getInt("Weight") : 1, tag.getCompound("Entity"));
    }

    public SpawnData(int weight, CompoundTag tag) {
        super(weight);
        this.tag = tag;
        ResourceLocation resourceLocation = ResourceLocation.tryParse(tag.getString("id"));
        if (resourceLocation != null) {
            tag.putString("id", resourceLocation.toString());
        } else {
            tag.putString("id", "minecraft:pig");
        }
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.put("Entity", this.tag);
        compoundTag.putInt("Weight", this.getWeight().asInt());
        return compoundTag;
    }

    public CompoundTag getTag() {
        return this.tag;
    }
}

