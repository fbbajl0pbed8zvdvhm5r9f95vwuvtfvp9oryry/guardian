package net.minecraft.data.advancements.packs;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;

public class UpdateOneTwentyAdvancements extends VanillaHusbandryAdvancements {
    @Override
    public void generate(HolderLookup.Provider registries, Consumer<Advancement> writer) {
        Advancement advancement = this.createRoot(writer);
        Advancement advancement2 = this.createBreedAnAnimalAdvancement(advancement, writer);
        this.createBreedAllAnimalsAdvancement(advancement2, writer);
    }

    @Override
    public EntityType<?>[] getBreedableAnimals() {
        EntityType<?>[] entityTypes = super.getBreedableAnimals();
        List<EntityType<?>> list = Arrays.stream(entityTypes).collect(Collectors.toList());
        list.add(EntityType.CAMEL);
        return list.toArray(entityTypes);
    }
}

