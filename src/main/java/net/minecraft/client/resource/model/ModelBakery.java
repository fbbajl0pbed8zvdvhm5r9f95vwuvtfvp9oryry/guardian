package net.minecraft.client.resource.model;

import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.model.block.BlockElement;
import net.minecraft.client.render.model.block.BlockElementFace;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.BlockModelDefinition;
import net.minecraft.client.render.model.block.BlockModelDefinition__Variant;
import net.minecraft.client.render.model.block.FaceBakery;
import net.minecraft.client.render.model.block.ItemModelGenerator;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.item.Item;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    private static final Set UNREFERENCED_TEXTURES = Sets.newHashSet(
        new Identifier("blocks/water_flow"),
        new Identifier("blocks/water_still"),
        new Identifier("blocks/lava_flow"),
        new Identifier("blocks/lava_still"),
        new Identifier("blocks/destroy_stage_0"),
        new Identifier("blocks/destroy_stage_1"),
        new Identifier("blocks/destroy_stage_2"),
        new Identifier("blocks/destroy_stage_3"),
        new Identifier("blocks/destroy_stage_4"),
        new Identifier("blocks/destroy_stage_5"),
        new Identifier("blocks/destroy_stage_6"),
        new Identifier("blocks/destroy_stage_7"),
        new Identifier("blocks/destroy_stage_8"),
        new Identifier("blocks/destroy_stage_9"),
        new Identifier("items/empty_armor_slot_helmet"),
        new Identifier("items/empty_armor_slot_chestplate"),
        new Identifier("items/empty_armor_slot_leggings"),
        new Identifier("items/empty_armor_slot_boots")
    );
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final ModelIdentifier MISSING = new ModelIdentifier("builtin/missing", "missing");
    private static final Map BUILT_IN = Maps.newHashMap();
    private static final Joiner PARENT_CHAIN_JOINER = Joiner.on(" -> ");
    private final ResourceManager resourceManager;
    private final Map sprites = Maps.newHashMap();
    private final Map blockModels = Maps.newLinkedHashMap();
    private final Map variants = Maps.newLinkedHashMap();
    private final TextureAtlas blockAtlas;
    private final FaceBakery faceBakery = new FaceBakery();
    private final ItemModelGenerator itemModelGenerator = new ItemModelGenerator();
    private MappedRegistry bakedRegistry = new MappedRegistry();
    private static final BlockModel GENERATION_MARKER = BlockModel.fromJson(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private static final BlockModel COMPASS_GENERATION_MARKER = BlockModel.fromJson(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private static final BlockModel CLASS_GENERATION_MARKER = BlockModel.fromJson(
        "{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}"
    );
    private Map itemModels = Maps.newLinkedHashMap();

    public ModelBakery(ResourceManager var1, TextureAtlas var2) {
        this.resourceManager = var1;
        this.blockAtlas = var2;
    }

    public Registry getBakedModels() {
        this.loadModels();
        this.finalizeBlockModels();
        this.loadSprites();
        this.generateItemModels();
        this.bakeModels();
        return this.bakedRegistry;
    }

    private void loadModels() {
        this.loadBuiltIn();
        this.loadBlockModels();
        this.loadItemModels();
    }

    private void loadBuiltIn() {
        for (Block var2 : Block.REGISTRY) {
            if (var2.getRenderType() == 3) {
                this.registerVariants(var2);
            }
        }

        this.variants.put(MISSING, new BlockModelDefinition__Variant(MISSING.getVariant(), new Identifier(MISSING.getPath()), ModelRotation.X0_Y0, false));
        Identifier var3 = new Identifier("item_frame");
        BlockModelDefinition var4 = this.loadDefinition(var3);
        this.loadVariant(var3, var4, "normal");
        this.loadVariant(var3, var4, "map");
    }

    private void registerVariants(Block var1) {
        for (String var3 : var1.getModelDefinitions()) {
            Identifier var4 = new Identifier(var3);

            try {
                BlockModelDefinition var5 = this.loadDefinition(var4);

                for (String var7 : var1.getModelVariants()) {
                    try {
                        this.loadVariant(var4, var5, var7);
                    } catch (Exception var9) {
                        LOGGER.warn("Unable to load variant: " + var7 + " from " + var4 + " for block: " + Block.REGISTRY.getKey(var1), var9);
                    }
                }
            } catch (Exception var10) {
                LOGGER.warn("Unable to load definition " + var4 + " for block " + Block.REGISTRY.getKey(var1), var10);
            }
        }
    }

    private void loadVariant(Identifier var1, BlockModelDefinition var2, String var3) {
        BlockModelDefinition__Variant var4 = var2.getVariant(var3);
        ModelIdentifier var5 = new ModelIdentifier(var1, var3);
        this.variants.put(var5, var4);
    }

    private BlockModelDefinition loadDefinition(Identifier var1) {
        Identifier var2 = this.getBlockStatesJsonLocation(var1);
        ArrayList var3 = Lists.newArrayList();

        try {
            for (Resource var5 : this.resourceManager.getResources(var2)) {
                InputStream var6 = null;

                try {
                    var6 = var5.asStream();
                    BlockModelDefinition var7 = BlockModelDefinition.fromJson(new InputStreamReader(var6, Charsets.UTF_8));
                    var3.add(var7);
                } catch (Exception var12) {
                    throw new RuntimeException(
                        "Encountered an exception when loading model definition of '"
                            + var1
                            + "' from: '"
                            + var5.getLocation()
                            + "' in resourcepack: '"
                            + var5.getSourceName()
                            + "'",
                        var12
                    );
                } finally {
                    IOUtils.closeQuietly(var6);
                }
            }
        } catch (IOException var14) {
            throw new RuntimeException("Encountered an exception when loading model definition of model " + var2.toString(), var14);
        }

        return new BlockModelDefinition(var3);
    }

    private Identifier getBlockStatesJsonLocation(Identifier var1) {
        return new Identifier(var1.getNamespace(), "blockstates/" + var1.getPath() + ".json");
    }

    private void loadBlockModels() {
        for (ModelIdentifier var2 : this.variants.keySet()) {
            BlockModelDefinition__Variant var3 = (BlockModelDefinition__Variant)this.variants.get(var2);
            Identifier var4 = var3.getLocation();
            if (this.blockModels.get(var4) == null) {
                try {
                    BlockModel var5 = this.loadBlockModel(var4);
                    this.blockModels.put(var4, var5);
                } catch (Exception var6) {
                    LOGGER.warn("Unable to load block model: '" + var4 + "' for variant: '" + var2 + "'", var6);
                }
            }
        }
    }

    private BlockModel loadBlockModel(Identifier var1) {
        String var3 = var1.getPath();
        if ("builtin/generated".equals(var3)) {
            return GENERATION_MARKER;
        }

        if ("builtin/compass".equals(var3)) {
            return COMPASS_GENERATION_MARKER;
        }

        if ("builtin/clock".equals(var3)) {
            return CLASS_GENERATION_MARKER;
        }

        Reader var2;
        if (var3.startsWith("builtin/")) {
            String var4 = var3.substring("builtin/".length());
            String var5 = (String)BUILT_IN.get(var4);
            if (var5 == null) {
                throw new FileNotFoundException(var1.toString());
            }

            var2 = new StringReader(var5);
        } else {
            Resource var9 = this.resourceManager.getResource(this.getModelsJsonLocation(var1));
            var2 = new InputStreamReader(var9.asStream(), Charsets.UTF_8);
        }

        try {
            BlockModel var10 = BlockModel.fromJson(var2);
            var10.name = var1.toString();
            return var10;
        } finally {
            var2.close();
        }
    }

    private Identifier getModelsJsonLocation(Identifier var1) {
        return new Identifier(var1.getNamespace(), "models/" + var1.getPath() + ".json");
    }

    private void loadItemModels() {
        for (Item var2 : Item.REGISTRY) {
            Block var3 = Block.byItem(var2);
            if (var3 != null && var3.getRenderType() != 3 && var3 != Blocks.BARRIER) {
                LOGGER.debug("Skipping: " + Block.REGISTRY.getKey(var3) + " because it is special");
            } else {
                for (String var6 : var2.getModelDefinitions()) {
                    Identifier var7 = this.getItemModelLocation(var6);
                    this.itemModels.put(var6, var7);
                    if (this.blockModels.get(var7) == null) {
                        try {
                            BlockModel var8 = this.loadBlockModel(var7);
                            this.blockModels.put(var7, var8);
                        } catch (Exception var9) {
                            LOGGER.warn("Unable to load item model: '" + var7 + "' for item: '" + Item.REGISTRY.getKey(var2) + "'", var9);
                        }
                    }
                }
            }
        }
    }

    private Identifier getItemModelLocation(String var1) {
        Identifier var2 = new Identifier(var1);
        return new Identifier(var2.getNamespace(), "item/" + var2.getPath());
    }

    private void bakeModels() {
        for (ModelIdentifier var2 : this.variants.keySet()) {
            BlockModelDefinition__Variant var3 = (BlockModelDefinition__Variant)this.variants.get(var2);
            BlockModel var4 = (BlockModel)this.blockModels.get(var3.getLocation());
            if (var4 != null && var4.isComplete()) {
                this.bakedRegistry.put(var2, this.bake(var4, var3.getRotation(), var3.isUvLocked()));
            } else {
                LOGGER.warn("Missing model for: " + var2);
            }
        }

        for (Entry var7 : this.itemModels.entrySet()) {
            Identifier var8 = (Identifier)var7.getValue();
            ModelIdentifier var9 = new ModelIdentifier((String)var7.getKey(), "inventory");
            BlockModel var5 = (BlockModel)this.blockModels.get(var8);
            if (var5 != null && var5.isComplete()) {
                this.bakedRegistry.put(var9, this.bake(var5, ModelRotation.X0_Y0, false));
            } else {
                LOGGER.warn("Missing model for: " + var8);
            }
        }
    }

    private Set getBlockTextures() {
        HashSet var1 = Sets.newHashSet();
        ArrayList var2 = Lists.newArrayList(this.variants.keySet());
        Collections.sort(var2, new ModelBakery__39621667(this));

        for (ModelIdentifier var4 : var2) {
            BlockModelDefinition__Variant var5 = (BlockModelDefinition__Variant)this.variants.get(var4);
            BlockModel var6 = (BlockModel)this.blockModels.get(var5.getLocation());
            if (var6 == null) {
                LOGGER.warn("Missing model for: " + var4);
            } else {
                var1.addAll(this.getTextures(var6));
            }
        }

        var1.addAll(UNREFERENCED_TEXTURES);
        return var1;
    }

    private BakedModel bake(BlockModel var1, ModelRotation var2, boolean var3) {
        TextureAtlasSprite var4 = (TextureAtlasSprite)this.sprites.get(new Identifier(var1.getTexture("particle")));
        BakedModel__Builder var5 = new BakedModel__Builder(var1).particleIcon(var4);

        for (BlockElement var7 : var1.getElements()) {
            for (Direction var9 : var7.faces.keySet()) {
                BlockElementFace var10 = (BlockElementFace)var7.faces.get(var9);
                TextureAtlasSprite var11 = (TextureAtlasSprite)this.sprites.get(new Identifier(var1.getTexture(var10.texture)));
                Direction var12 = var10.cullFace == null ? null : var2.clockwise(var10.cullFace);
                var5.culledFace(var12, this.bakeFace(var7, var10, var11, var9, var2, var3));
            }
        }

        return var5.build();
    }

    private BakedQuad bakeFace(BlockElement var1, BlockElementFace var2, TextureAtlasSprite var3, Direction var4, ModelRotation var5, boolean var6) {
        return this.faceBakery.bakeQuad(var1.from, var1.to, var2, var3, var4, var5).rotate(var1.rotation).rotate(var5, var6);
    }

    private void finalizeBlockModels() {
        this.loadBlockModelDependencies();

        for (BlockModel var2 : this.blockModels.values()) {
            var2.findParent(this.blockModels);
        }

        BlockModel.checkHierarchy(this.blockModels);
    }

    private void loadBlockModelDependencies() {
        ArrayDeque var1 = Queues.newArrayDeque();
        HashSet var2 = Sets.newHashSet();

        for (Identifier var4 : this.blockModels.keySet()) {
            var2.add(var4);
            Identifier var5 = ((BlockModel)this.blockModels.get(var4)).getParentLocation();
            if (var5 != null) {
                var1.add(var5);
            }
        }

        while (!var1.isEmpty()) {
            Identifier var7 = (Identifier)var1.pop();

            try {
                if (this.blockModels.get(var7) != null) {
                    continue;
                }

                BlockModel var8 = this.loadBlockModel(var7);
                this.blockModels.put(var7, var8);
                Identifier var9 = var8.getParentLocation();
                if (var9 != null && !var2.contains(var9)) {
                    var1.add(var9);
                }
            } catch (Exception var6) {
                LOGGER.warn(
                    "In parent chain: " + PARENT_CHAIN_JOINER.join(this.getBlockModelDependencies(var7)) + "; unable to load model: '" + var7 + "'", var6
                );
            }

            var2.add(var7);
        }
    }

    private List getBlockModelDependencies(Identifier var1) {
        ArrayList var2 = Lists.newArrayList(var1);
        Identifier var3 = var1;

        while ((var3 = this.findParentBlockModel(var3)) != null) {
            var2.add(0, var3);
        }

        return var2;
    }

    private Identifier findParentBlockModel(Identifier var1) {
        for (Entry var3 : this.blockModels.entrySet()) {
            BlockModel var4 = (BlockModel)var3.getValue();
            if (var4 != null && var1.equals(var4.getParentLocation())) {
                return (Identifier)var3.getKey();
            }
        }

        return null;
    }

    private Set getTextures(BlockModel var1) {
        HashSet var2 = Sets.newHashSet();

        for (BlockElement var4 : var1.getElements()) {
            for (BlockElementFace var6 : var4.faces.values()) {
                Identifier var7 = new Identifier(var1.getTexture(var6.texture));
                var2.add(var7);
            }
        }

        var2.add(new Identifier(var1.getTexture("particle")));
        return var2;
    }

    private void loadSprites() {
        Set var1 = this.getBlockTextures();
        var1.addAll(this.getItemTextures());
        var1.remove(TextureAtlas.MISSING_TEXTURE_ID);
        ModelBakery__97597470 var2 = new ModelBakery__97597470(this, var1);
        this.blockAtlas.load(this.resourceManager, var2);
        this.sprites.put(new Identifier("missingno"), this.blockAtlas.getMissingSprite());
    }

    private Set getItemTextures() {
        HashSet var1 = Sets.newHashSet();

        for (Identifier var3 : this.itemModels.values()) {
            BlockModel var4 = (BlockModel)this.blockModels.get(var3);
            if (var4 != null) {
                var1.add(new Identifier(var4.getTexture("particle")));
                if (this.isGeneration(var4)) {
                    for (String var11 : ItemModelGenerator.LAYERS) {
                        Identifier var12 = new Identifier(var4.getTexture(var11));
                        if (var4.getRoot() == COMPASS_GENERATION_MARKER && !TextureAtlas.MISSING_TEXTURE_ID.equals(var12)) {
                            TextureAtlasSprite.setCompassPath(var12.toString());
                        } else if (var4.getRoot() == CLASS_GENERATION_MARKER && !TextureAtlas.MISSING_TEXTURE_ID.equals(var12)) {
                            TextureAtlasSprite.setClockPath(var12.toString());
                        }

                        var1.add(var12);
                    }
                } else {
                    for (BlockElement var6 : var4.getElements()) {
                        for (BlockElementFace var8 : var6.faces.values()) {
                            Identifier var9 = new Identifier(var4.getTexture(var8.texture));
                            var1.add(var9);
                        }
                    }
                }
            }
        }

        return var1;
    }

    private boolean isGeneration(BlockModel var1) {
        if (var1 == null) {
            return false;
        }

        BlockModel var2 = var1.getRoot();
        return var2 == GENERATION_MARKER || var2 == COMPASS_GENERATION_MARKER || var2 == CLASS_GENERATION_MARKER;
    }

    private void generateItemModels() {
        for (Identifier var2 : this.itemModels.values()) {
            BlockModel var3 = (BlockModel)this.blockModels.get(var2);
            if (this.isGeneration(var3)) {
                BlockModel var4 = this.generateItemModels(var3);
                if (var4 != null) {
                    var4.name = var2.toString();
                }

                this.blockModels.put(var2, var4);
            }
        }

        for (TextureAtlasSprite var6 : this.sprites.values()) {
            if (!var6.isAnimated()) {
                var6.clearFrames();
            }
        }
    }

    private BlockModel generateItemModels(BlockModel var1) {
        return this.itemModelGenerator.generate(this.blockAtlas, var1);
    }

    static {
        BUILT_IN.put(
            "missing",
            "{ \"textures\": {   \"particle\": \"missingno\",   \"missingno\": \"missingno\"}, \"elements\": [ {     \"from\": [ 0, 0, 0 ],     \"to\": [ 16, 16, 16 ],     \"faces\": {         \"down\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"down\", \"texture\": \"#missingno\" },         \"up\":    { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"up\", \"texture\": \"#missingno\" },         \"north\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"north\", \"texture\": \"#missingno\" },         \"south\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"south\", \"texture\": \"#missingno\" },         \"west\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"west\", \"texture\": \"#missingno\" },         \"east\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"east\", \"texture\": \"#missingno\" }    }}]}"
        );
        GENERATION_MARKER.name = "generation marker";
        COMPASS_GENERATION_MARKER.name = "compass generation marker";
        CLASS_GENERATION_MARKER.name = "class generation marker";
    }
}

