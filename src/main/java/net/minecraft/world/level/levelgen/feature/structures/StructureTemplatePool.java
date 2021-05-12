package net.minecraft.world.level.levelgen.feature.structures;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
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
    private static final int SIZE_UNSET = Integer.MIN_VALUE;
    public static final Codec<StructureTemplatePool> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        RecordCodecBuilder var10001 = ResourceLocation.CODEC.fieldOf("name").forGetter(StructureTemplatePool::getName);
        RecordCodecBuilder var10002 = ResourceLocation.CODEC.fieldOf("fallback").forGetter(StructureTemplatePool::getFallback);
        Codec var10003 = Codec.mapPair(StructurePoolElement.CODEC.fieldOf("element"), Codec.INT.fieldOf("weight")).codec().listOf();
        Logger var10005 = LOGGER;
        Objects.requireNonNull(var10005);
        return instance.group(var10001, var10002, var10003.promotePartial(Util.prefix("Pool element: ", var10005::error)).fieldOf("elements").forGetter((structureTemplatePool) -> {
            return structureTemplatePool.rawTemplates;
        })).apply(instance, (Function3)(StructureTemplatePool::new));
    });
    public static final Codec<Supplier<StructureTemplatePool>> CODEC;
    private final ResourceLocation name;
    private final List<Pair<StructurePoolElement, Integer>> rawTemplates;
    private final List<StructurePoolElement> templates;
    private final ResourceLocation fallback;
    private int maxSize = Integer.MIN_VALUE;

    public StructureTemplatePool(ResourceLocation resourceLocation, ResourceLocation resourceLocation2, List<Pair<StructurePoolElement, Integer>> list) {
        this.name = resourceLocation;
        this.rawTemplates = list;
        this.templates = Lists.newArrayList();
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            Pair<StructurePoolElement, Integer> pair = (Pair)var4.next();
            StructurePoolElement structurePoolElement = (StructurePoolElement)pair.getFirst();

            for(int i = 0; i < (Integer)pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }

        this.fallback = resourceLocation2;
    }

    public StructureTemplatePool(ResourceLocation resourceLocation, ResourceLocation resourceLocation2, List<Pair<Function<Projection, ? extends StructurePoolElement>, Integer>> list, Projection projection) {
        this.name = resourceLocation;
        this.rawTemplates = Lists.newArrayList();
        this.templates = Lists.newArrayList();
        Iterator var5 = list.iterator();

        while(var5.hasNext()) {
            Pair<Function<Projection, ? extends StructurePoolElement>, Integer> pair = (Pair)var5.next();
            StructurePoolElement structurePoolElement = (StructurePoolElement)((Function)pair.getFirst()).apply(projection);
            this.rawTemplates.add(Pair.of(structurePoolElement, (Integer)pair.getSecond()));

            for(int i = 0; i < (Integer)pair.getSecond(); ++i) {
                this.templates.add(structurePoolElement);
            }
        }

        this.fallback = resourceLocation2;
    }

    public int getMaxSize(StructureManager structureManager) {
        if (this.maxSize == Integer.MIN_VALUE) {
            this.maxSize = this.templates.stream().filter((structurePoolElement) -> {
                return structurePoolElement != EmptyPoolElement.INSTANCE;
            }).mapToInt((structurePoolElement) -> {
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
        return ImmutableList.copyOf((Object[])((StructurePoolElement[])ObjectArrays.shuffle((StructurePoolElement[])this.templates.toArray(new StructurePoolElement[0]), random)));
    }

    public ResourceLocation getName() {
        return this.name;
    }

    public int size() {
        return this.templates.size();
    }

    static {
        CODEC = RegistryFileCodec.create(Registry.TEMPLATE_POOL_REGISTRY, DIRECT_CODEC);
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

