package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;

public class C_35606293 extends Schema {
    public C_35606293(int i, Schema schema) {
        super(i, schema);
    }

    protected static TypeTemplate m_92805970(Schema schema) {
        return DSL.optionalFields("ArmorItems", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "HandItems", DSL.list(TypeReferences.ITEM_STACK.in(schema)));
    }

    protected static void m_40292006(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> m_92805970(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_40292006(schema, map, "ArmorStand");
        m_40292006(schema, map, "Creeper");
        m_40292006(schema, map, "Skeleton");
        m_40292006(schema, map, "Spider");
        m_40292006(schema, map, "Giant");
        m_40292006(schema, map, "Zombie");
        m_40292006(schema, map, "Slime");
        m_40292006(schema, map, "Ghast");
        m_40292006(schema, map, "PigZombie");
        schema.register(map, "Enderman", string -> DSL.optionalFields("carried", TypeReferences.BLOCK_NAME.in(schema), m_92805970(schema)));
        m_40292006(schema, map, "CaveSpider");
        m_40292006(schema, map, "Silverfish");
        m_40292006(schema, map, "Blaze");
        m_40292006(schema, map, "LavaSlime");
        m_40292006(schema, map, "EnderDragon");
        m_40292006(schema, map, "WitherBoss");
        m_40292006(schema, map, "Bat");
        m_40292006(schema, map, "Witch");
        m_40292006(schema, map, "Endermite");
        m_40292006(schema, map, "Guardian");
        m_40292006(schema, map, "Pig");
        m_40292006(schema, map, "Sheep");
        m_40292006(schema, map, "Cow");
        m_40292006(schema, map, "Chicken");
        m_40292006(schema, map, "Squid");
        m_40292006(schema, map, "Wolf");
        m_40292006(schema, map, "MushroomCow");
        m_40292006(schema, map, "SnowMan");
        m_40292006(schema, map, "Ozelot");
        m_40292006(schema, map, "VillagerGolem");
        schema.register(
            map,
            "EntityHorse",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "ArmorItem",
                TypeReferences.ITEM_STACK.in(schema),
                "SaddleItem",
                TypeReferences.ITEM_STACK.in(schema),
                m_92805970(schema)
            )
        );
        m_40292006(schema, map, "Rabbit");
        schema.register(
            map,
            "Villager",
            string -> DSL.optionalFields(
                "Inventory",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "Offers",
                DSL.optionalFields(
                    "Recipes",
                    DSL.list(
                        DSL.optionalFields(
                            "buy",
                            TypeReferences.ITEM_STACK.in(schema),
                            "buyB",
                            TypeReferences.ITEM_STACK.in(schema),
                            "sell",
                            TypeReferences.ITEM_STACK.in(schema)
                        )
                    )
                ),
                m_92805970(schema)
            )
        );
        m_40292006(schema, map, "Shulker");
        schema.registerSimple(map, "AreaEffectCloud");
        schema.registerSimple(map, "ShulkerBullet");
        return map;
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            false,
            TypeReferences.STRUCTURE,
            () -> DSL.optionalFields(
                "entities",
                DSL.list(DSL.optionalFields("nbt", TypeReferences.ENTITY_TREE.in(schema))),
                "blocks",
                DSL.list(DSL.optionalFields("nbt", TypeReferences.BLOCK_ENTITY.in(schema))),
                "palette",
                DSL.list(TypeReferences.BLOCK_STATE.in(schema))
            )
        );
        schema.registerType(false, TypeReferences.BLOCK_STATE, DSL::remainder);
    }
}

