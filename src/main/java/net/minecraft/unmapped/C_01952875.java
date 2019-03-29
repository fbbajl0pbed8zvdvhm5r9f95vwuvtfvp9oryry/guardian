package net.minecraft.unmapped;

import java.nio.file.Path;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tag.TagsProvider;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.TagCollection;
import net.minecraft.util.registry.Registry;

public class C_01952875 extends TagsProvider<EntityType<?>> {
    public C_01952875(DataGenerator dataGenerator) {
        super(dataGenerator, Registry.ENTITY_TYPE);
    }

    @Override
    protected void addTags() {
        this.getBuilder(C_41742216.f_16622243).add(EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON);
        this.getBuilder(C_41742216.f_00535522)
            .add(
                EntityType.EVOCATION_ILLAGER,
                EntityType.PILLAGER,
                EntityType.RAVAGER,
                EntityType.VINDICATION_ILLAGER,
                EntityType.ILLUSION_ILLAGER,
                EntityType.WITCH
            );
    }

    @Override
    protected Path getPath(Identifier identifier) {
        return this.generator.getOutput().resolve("data/" + identifier.getNamespace() + "/tags/entity_types/" + identifier.getPath() + ".json");
    }

    @Override
    public String getName() {
        return "Entity Type Tags";
    }

    @Override
    protected void useTags(TagCollection<EntityType<?>> tagCollection) {
        C_41742216.m_87991946(tagCollection);
    }
}

