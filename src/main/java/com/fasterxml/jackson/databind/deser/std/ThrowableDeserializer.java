package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.BeanDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ThrowableDeserializer extends BeanDeserializer {
    protected static final String PROP_NAME_MESSAGE = "message";

    public ThrowableDeserializer(BeanDeserializer var1) {
        super(var1);
        this._vanillaProcessing = false;
    }

    protected ThrowableDeserializer(BeanDeserializer var1, NameTransformer var2) {
        super(var1, var2);
    }

    @Override
    public JsonDeserializer<Object> unwrappingDeserializer(NameTransformer var1) {
        return this.getClass() != ThrowableDeserializer.class ? this : new ThrowableDeserializer(this, var1);
    }

    @Override
    public Object deserializeFromObject(JsonParser var1, DeserializationContext var2) {
        if (this._propertyBasedCreator != null) {
            return this._deserializeUsingPropertyBased(var1, var2);
        }

        if (this._delegateDeserializer != null) {
            return this._valueInstantiator.createUsingDelegate(var2, this._delegateDeserializer.deserialize(var1, var2));
        }

        if (this._beanType.isAbstract()) {
            throw JsonMappingException.from(var1, "Can not instantiate abstract type " + this._beanType + " (need to add/enable type information?)");
        }

        boolean var3 = this._valueInstantiator.canCreateFromString();
        boolean var4 = this._valueInstantiator.canCreateUsingDefault();
        if (!var3 && !var4) {
            throw new JsonMappingException(
                "Can not deserialize Throwable of type "
                    + this._beanType
                    + " without having a default contructor, a single-String-arg constructor; or explicit @JsonCreator"
            );
        }

        Object var5 = null;
        Object[] var6 = null;
        int var7 = 0;

        while (var1.getCurrentToken() != JsonToken.END_OBJECT) {
            String var8 = var1.getCurrentName();
            SettableBeanProperty var9 = this._beanProperties.find(var8);
            var1.nextToken();
            if (var9 != null) {
                if (var5 != null) {
                    var9.deserializeAndSet(var1, var2, var5);
                } else {
                    if (var6 == null) {
                        int var16 = this._beanProperties.size();
                        var6 = new Object[var16 + var16];
                    }

                    var6[var7++] = var9;
                    var6[var7++] = var9.deserialize(var1, var2);
                }
            } else if ("message".equals(var8) && var3) {
                var5 = this._valueInstantiator.createFromString(var2, var1.getText());
                if (var6 != null) {
                    byte var10 = 0;

                    for (int var11 = var7; var10 < var11; var10 += 2) {
                        var9 = (SettableBeanProperty)var6[var10];
                        var9.set(var5, var6[var10 + 1]);
                    }

                    var6 = null;
                }
            } else if (this._ignorableProps != null && this._ignorableProps.contains(var8)) {
                var1.skipChildren();
            } else if (this._anySetter != null) {
                this._anySetter.deserializeAndSet(var1, var2, var5, var8);
            } else {
                this.handleUnknownProperty(var1, var2, var5, var8);
            }

            var1.nextToken();
        }

        if (var5 == null) {
            if (var3) {
                var5 = this._valueInstantiator.createFromString(var2, null);
            } else {
                var5 = this._valueInstantiator.createUsingDefault(var2);
            }

            if (var6 != null) {
                byte var13 = 0;

                for (int var15 = var7; var13 < var15; var13 += 2) {
                    SettableBeanProperty var17 = (SettableBeanProperty)var6[var13];
                    var17.set(var5, var6[var13 + 1]);
                }
            }
        }

        return var5;
    }
}

