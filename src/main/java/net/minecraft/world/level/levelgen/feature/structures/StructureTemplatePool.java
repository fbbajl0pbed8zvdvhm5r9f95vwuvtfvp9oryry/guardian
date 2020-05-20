package net.minecraft.world.level.levelgen.feature.structures;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.GravityProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureTemplatePool {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<StructureTemplatePool> CODEC = RecordCodecBuilder.create((instance) -> {
        RecordCodecBuilder var10001 = ResourceLocation.CODEC.fieldOf("name").forGetter(StructureTemplatePool::getName);
        RecordCodecBuilder var10002 = ResourceLocation.CODEC.fieldOf("fallback").forGetter(StructureTemplatePool::getFallback);
        Codec var10003 = Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.INT.fieldOf("weight")).codec().listOf();
        Logger var10005 = LOGGER;
        var10005.getClass();
        return instance.group(var10001, var10002, var10003.promotePartial(Util.prefix("Pool element: ", var10005::error)).fieldOf("elements").forGetter((structureTemplatePool) -> {
            return structureTemplatePool.rawTemplates;
        }), StructureTemplatePool.Projection.CODEC.fieldOf("projection").forGetter((structureTemplatePool) -> {
            return structureTemplatePool.projection;
        })).apply(instance, (Function4)(StructureTemplatePool::new));
    });
    public static final StructureTemplatePool EMPTY;
    public static final StructureTemplatePool INVALID;
    private final ResourceLocation name;
    private final ImmutableList<Pair<StructurePoolElement, Integer>> rawTemplates;
    private final List<StructurePoolElement> templates;
    private final ResourceLocation fallback;
    private final Projection projection;
    private int maxSize = Integer.MIN_VALUE;

    public StructureTemplatePool(ResourceLocation resourceLocation, ResourceLocation resourceLocation2, List<Pair<StructurePoolElement, Integer>> list, Projection projection) {
        this.name = resourceLocation;
        this.rawTemplates = ImmutableList.copyOf((Collection)list);
        this.templates = Lists.newArrayList();
        Iterator var5 = list.iterator();

        while(var5.hasNext()) {
            Pair<StructurePoolElement, Integer> pair = (Pair)var5.next();

            for(int i = 0; i < (Integer)pair.getSecond(); ++i) {
                this.templates.add(((StructurePoolElement)pair.getFirst()).setProjection(projection));
            }
        }

        this.fallback = resourceLocation2;
        this.projection = projection;
    }

    public int getMaxSize(StructureManager structureManager) {
        if (this.maxSize == Integer.MIN_VALUE) {
            this.maxSize = this.templates.stream().mapToInt((structurePoolElement) -> {
                return structurePoolElement.getBoundingBox(structureManager, BlockPos.ZERO, Rotation.NONE).getYSpan();
            }).max().orElse(0);
        }

        return this.maxSize;
    }

    public ResourceLocation getFallback() {
        return this.fallback;
    }

    public StructurePoolElement getRandomTemplate(Random random) {
        return (StructurePoolElement)this.templates.get(random.nextInt(this.templates.size()));
    }

    public List<StructurePoolElement> getShuffledTemplates(Random random) {
        return ImmutableList.copyOf(ObjectArrays.shuffle(this.templates.toArray(new StructurePoolElement[0]), random));
    }

    public ResourceLocation getName() {
        return this.name;
    }

    public int size() {
        return this.templates.size();
    }

    static {
        EMPTY = new StructureTemplatePool(new ResourceLocation("empty"), new ResourceLocation("empty"), ImmutableList.of(), StructureTemplatePool.Projection.RIGID);
        INVALID = new StructureTemplatePool(new ResourceLocation("invalid"), new ResourceLocation("invalid"), ImmutableList.of(), StructureTemplatePool.Projection.RIGID);
    }

    public static enum Projection implements StringRepresentable {
        TERRAIN_MATCHING("terrain_matching", ImmutableList.of(new GravityProcessor(Heightmap.Types.WORLD_SURFACE_WG, -1))),
        RIGID("rigid", ImmutableList.of());

        public static final Codec<Projection> CODEC = StringRepresentable.fromEnum(Projection::values, Projection::byName);
        private static final Map<String, Projection> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Projection::getName, (projection) -> {
            return projection;
        }));
        private final String name;
        private final ImmutableList<StructureProcessor> processors;

        private Projection(String string, ImmutableList immutableList) {
            this.name = string;
            this.processors = immutableList;
        }

        public String getName() {
            return this.name;
        }

        public static Projection byName(String string) {
            return (Projection)BY_NAME.get(string);
        }

        public ImmutableList<StructureProcessor> getProcessors() {
            return this.processors;
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

