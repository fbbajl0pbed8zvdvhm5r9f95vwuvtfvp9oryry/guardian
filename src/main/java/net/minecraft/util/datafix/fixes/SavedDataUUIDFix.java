package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import org.slf4j.Logger;

public class SavedDataUUIDFix extends AbstractUUIDFix {
    private static final Logger LOGGER = LogUtils.getLogger();

    public SavedDataUUIDFix(Schema schema) {
        super(schema, References.SAVED_DATA);
    }

    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("SavedDataUUIDFix", this.getInputSchema().getType(this.typeReference), (typed) -> {
            return typed.updateTyped(typed.getType().findField("data"), (typedx) -> {
                return typedx.update(DSL.remainderFinder(), (dynamic) -> {
                    return dynamic.update("Raids", (dynamicx) -> {
                        return dynamicx.createList(dynamicx.asStream().map((dynamic) -> {
                            return dynamic.update("HeroesOfTheVillage", (dynamicx) -> {
                                return dynamicx.createList(dynamicx.asStream().map((dynamic) -> {
                                    return (Dynamic)createUUIDFromLongs(dynamic, "UUIDMost", "UUIDLeast").orElseGet(() -> {
                                        LOGGER.warn("HeroesOfTheVillage contained invalid UUIDs.");
                                        return dynamic;
                                    });
                                }));
                            });
                        }));
                    });
                });
            });
        });
    }
}

