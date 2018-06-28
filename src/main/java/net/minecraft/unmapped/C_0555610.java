package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_0555610 extends Schema {
    public C_0555610(int i, Schema schema) {
        super(i, schema);
    }

    protected static TypeTemplate m_2827522(Schema schema) {
        return DSL.optionalFields("ArmorItems", DSL.list(DSL.ITEM_STACK.in(schema)), "HandItems", DSL.list(DSL.ITEM_STACK.in(schema)));
    }

    protected static void m_3097388(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> m_2827522(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_3097388(schema, map, "ArmorStand");
        m_3097388(schema, map, "Creeper");
        m_3097388(schema, map, "Skeleton");
        m_3097388(schema, map, "Spider");
        m_3097388(schema, map, "Giant");
        m_3097388(schema, map, "Zombie");
        m_3097388(schema, map, "Slime");
        m_3097388(schema, map, "Ghast");
        m_3097388(schema, map, "PigZombie");
        schema.register(map, "Enderman", string -> DSL.optionalFields("carried", DSL.BLOCK_NAME.in(schema), m_2827522(schema)));
        m_3097388(schema, map, "CaveSpider");
        m_3097388(schema, map, "Silverfish");
        m_3097388(schema, map, "Blaze");
        m_3097388(schema, map, "LavaSlime");
        m_3097388(schema, map, "EnderDragon");
        m_3097388(schema, map, "WitherBoss");
        m_3097388(schema, map, "Bat");
        m_3097388(schema, map, "Witch");
        m_3097388(schema, map, "Endermite");
        m_3097388(schema, map, "Guardian");
        m_3097388(schema, map, "Pig");
        m_3097388(schema, map, "Sheep");
        m_3097388(schema, map, "Cow");
        m_3097388(schema, map, "Chicken");
        m_3097388(schema, map, "Squid");
        m_3097388(schema, map, "Wolf");
        m_3097388(schema, map, "MushroomCow");
        m_3097388(schema, map, "SnowMan");
        m_3097388(schema, map, "Ozelot");
        m_3097388(schema, map, "VillagerGolem");
        schema.register(
            map,
            "EntityHorse",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "ArmorItem",
                DSL.ITEM_STACK.in(schema),
                "SaddleItem",
                DSL.ITEM_STACK.in(schema),
                m_2827522(schema)
            )
        );
        m_3097388(schema, map, "Rabbit");
        schema.register(
            map,
            "Villager",
            string -> DSL.optionalFields(
                "Inventory",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "Offers",
                DSL.optionalFields(
                    "Recipes",
                    DSL.list(DSL.optionalFields("buy", DSL.ITEM_STACK.in(schema), "buyB", DSL.ITEM_STACK.in(schema), "sell", DSL.ITEM_STACK.in(schema)))
                ),
                m_2827522(schema)
            )
        );
        m_3097388(schema, map, "Shulker");
        schema.registerSimple(map, "AreaEffectCloud");
        schema.registerSimple(map, "ShulkerBullet");
        return map;
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            false,
            DSL.STRUCTURE,
            () -> DSL.optionalFields(
                "entities",
                DSL.list(DSL.optionalFields("nbt", DSL.ENTITY_TREE.in(schema))),
                "blocks",
                DSL.list(DSL.optionalFields("nbt", DSL.BLOCK_ENTITY.in(schema))),
                "palette",
                DSL.list(DSL.BLOCK_STATE.in(schema))
            )
        );
        schema.registerType(false, DSL.BLOCK_STATE, DSL::remainder);
    }
}

