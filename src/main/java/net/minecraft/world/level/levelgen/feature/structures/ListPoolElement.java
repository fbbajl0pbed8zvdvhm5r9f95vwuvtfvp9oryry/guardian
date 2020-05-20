package net.minecraft.world.level.levelgen.feature.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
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
    public static final Codec<ListPoolElement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(StructurePoolElement.CODEC.listOf().fieldOf("elements").forGetter((listPoolElement) -> {
            return listPoolElement.elements;
        }), projectionCodec()).apply(instance, (BiFunction)(ListPoolElement::new));
    });
    private final List<StructurePoolElement> elements;

    @Deprecated
    public ListPoolElement(List<StructurePoolElement> list) {
        this(list, StructureTemplatePool.Projection.RIGID);
    }

    public ListPoolElement(List<StructurePoolElement> list, StructureTemplatePool.Projection projection) {
        super(projection);
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        } else {
            this.elements = list;
            this.setProjectionOnEachElement(projection);
        }
    }

    public List<StructureTemplate.StructureBlockInfo> getShuffledJigsawBlocks(StructureManager structureManager, BlockPos blockPos, Rotation rotation, Random random) {
        return ((StructurePoolElement)this.elements.get(0)).getShuffledJigsawBlocks(structureManager, blockPos, rotation, random);
    }

    public BoundingBox getBoundingBox(StructureManager structureManager, BlockPos blockPos, Rotation rotation) {
        BoundingBox boundingBox = BoundingBox.getUnknownBox();
        Iterator var5 = this.elements.iterator();

        while(var5.hasNext()) {
            StructurePoolElement structurePoolElement = (StructurePoolElement)var5.next();
            BoundingBox boundingBox2 = structurePoolElement.getBoundingBox(structureManager, blockPos, rotation);
            boundingBox.expand(boundingBox2);
        }

        return boundingBox;
    }

    public boolean place(StructureManager structureManager, WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, BlockPos blockPos, BlockPos blockPos2, Rotation rotation, BoundingBox boundingBox, Random random, boolean bl) {
        Iterator var11 = this.elements.iterator();

        StructurePoolElement structurePoolElement;
        do {
            if (!var11.hasNext()) {
                return true;
            }

            structurePoolElement = (StructurePoolElement)var11.next();
        } while(structurePoolElement.place(structureManager, worldGenLevel, structureFeatureManager, chunkGenerator, blockPos, blockPos2, rotation, boundingBox, random, bl));

        return false;
    }

    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.LIST;
    }

    public StructurePoolElement setProjection(StructureTemplatePool.Projection projection) {
        super.setProjection(projection);
        this.setProjectionOnEachElement(projection);
        return this;
    }

    public String toString() {
        return "List[" + (String)this.elements.stream().map(Object::toString).collect(Collectors.joining(", ")) + "]";
    }

    private void setProjectionOnEachElement(StructureTemplatePool.Projection projection) {
        this.elements.forEach((structurePoolElement) -> {
            structurePoolElement.setProjection(projection);
        });
    }
}

