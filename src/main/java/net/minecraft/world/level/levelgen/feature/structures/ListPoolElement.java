package net.minecraft.world.level.levelgen.feature.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class ListPoolElement extends StructurePoolElement {
    public static final Codec<ListPoolElement> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                StructurePoolElement.CODEC.listOf().fieldOf("elements").forGetter(listPoolElement -> listPoolElement.elements), projectionCodec()
            )
            .apply(instance, ListPoolElement::new)
    );
    private final List<StructurePoolElement> elements;

    public ListPoolElement(List<StructurePoolElement> elements, StructureTemplatePool.Projection projection) {
        super(projection);
        if (elements.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }

        this.elements = elements;
        this.setProjectionOnEachElement(projection);
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> getShuffledJigsawBlocks(StructureManager templateManager, BlockPos pos, Rotation rotation, Random random) {
        return this.elements.get(0).getShuffledJigsawBlocks(templateManager, pos, rotation, random);
    }

    @Override
    public BoundingBox getBoundingBox(StructureManager templateManager, BlockPos pos, Rotation rotation) {
        BoundingBox boundingBox = BoundingBox.getUnknownBox();

        for (StructurePoolElement structurePoolElement : this.elements) {
            BoundingBox boundingBox2 = structurePoolElement.getBoundingBox(templateManager, pos, rotation);
            boundingBox.expand(boundingBox2);
        }

        return boundingBox;
    }

    @Override
    public boolean place(
        StructureManager structureManager,
        WorldGenLevel worldGenLevel,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator chunkGenerator,
        BlockPos blockPos,
        BlockPos blockPos2,
        Rotation rotation,
        BoundingBox boundingBox,
        Random random,
        boolean bl
    ) {
        for (StructurePoolElement structurePoolElement : this.elements) {
            if (!structurePoolElement.place(
                structureManager, worldGenLevel, structureFeatureManager, chunkGenerator, blockPos, blockPos2, rotation, boundingBox, random, bl
            )) {
                return false;
            }
        }

        return true;
    }

    @Override
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.LIST;
    }

    @Override
    public StructurePoolElement setProjection(StructureTemplatePool.Projection decoratorBehaviour) {
        super.setProjection(decoratorBehaviour);
        this.setProjectionOnEachElement(decoratorBehaviour);
        return this;
    }

    @Override
    public String toString() {
        return "List[" + this.elements.stream().map(Object::toString).collect(Collectors.joining(", ")) + "]";
    }

    private void setProjectionOnEachElement(StructureTemplatePool.Projection projection) {
        this.elements.forEach(structurePoolElement -> structurePoolElement.setProjection(projection));
    }
}

