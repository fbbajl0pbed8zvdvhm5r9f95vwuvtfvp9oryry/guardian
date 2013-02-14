package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.util.BeanUtil;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class POJOPropertiesCollector {
    protected final MapperConfig<?> _config;
    protected final boolean _forSerialization;
    protected final JavaType _type;
    protected final AnnotatedClass _classDef;
    protected final VisibilityChecker<?> _visibilityChecker;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected final String _mutatorPrefix;
    protected final LinkedHashMap<String, POJOPropertyBuilder> _properties = new LinkedHashMap<>();
    protected LinkedList<POJOPropertyBuilder> _creatorProperties = null;
    protected LinkedList<AnnotatedMember> _anyGetters = null;
    protected LinkedList<AnnotatedMethod> _anySetters = null;
    protected LinkedList<AnnotatedMethod> _jsonValueGetters = null;
    protected HashSet<String> _ignoredPropertyNames;
    protected LinkedHashMap<Object, AnnotatedMember> _injectables;

    protected POJOPropertiesCollector(MapperConfig<?> var1, boolean var2, JavaType var3, AnnotatedClass var4, String var5) {
        this._config = var1;
        this._forSerialization = var2;
        this._type = var3;
        this._classDef = var4;
        this._mutatorPrefix = var5 == null ? "set" : var5;
        this._annotationIntrospector = var1.isAnnotationProcessingEnabled() ? this._config.getAnnotationIntrospector() : null;
        if (this._annotationIntrospector == null) {
            this._visibilityChecker = this._config.getDefaultVisibilityChecker();
        } else {
            this._visibilityChecker = this._annotationIntrospector.findAutoDetectVisibility(var4, this._config.getDefaultVisibilityChecker());
        }
    }

    public MapperConfig<?> getConfig() {
        return this._config;
    }

    public JavaType getType() {
        return this._type;
    }

    public AnnotatedClass getClassDef() {
        return this._classDef;
    }

    public AnnotationIntrospector getAnnotationIntrospector() {
        return this._annotationIntrospector;
    }

    public List<BeanPropertyDefinition> getProperties() {
        return new ArrayList<>(this._properties.values());
    }

    public Map<Object, AnnotatedMember> getInjectables() {
        return this._injectables;
    }

    public AnnotatedMethod getJsonValueMethod() {
        if (this._jsonValueGetters != null) {
            if (this._jsonValueGetters.size() > 1) {
                this.reportProblem("Multiple value properties defined (" + this._jsonValueGetters.get(0) + " vs " + this._jsonValueGetters.get(1) + ")");
            }

            return this._jsonValueGetters.get(0);
        } else {
            return null;
        }
    }

    public AnnotatedMember getAnyGetter() {
        if (this._anyGetters != null) {
            if (this._anyGetters.size() > 1) {
                this.reportProblem("Multiple 'any-getters' defined (" + this._anyGetters.get(0) + " vs " + this._anyGetters.get(1) + ")");
            }

            return this._anyGetters.getFirst();
        } else {
            return null;
        }
    }

    public AnnotatedMethod getAnySetterMethod() {
        if (this._anySetters != null) {
            if (this._anySetters.size() > 1) {
                this.reportProblem("Multiple 'any-setters' defined (" + this._anySetters.get(0) + " vs " + this._anySetters.get(1) + ")");
            }

            return this._anySetters.getFirst();
        } else {
            return null;
        }
    }

    public Set<String> getIgnoredPropertyNames() {
        return this._ignoredPropertyNames;
    }

    public ObjectIdInfo getObjectIdInfo() {
        return this._annotationIntrospector == null ? null : this._annotationIntrospector.findObjectIdInfo(this._classDef);
    }

    public Class<?> findPOJOBuilderClass() {
        return this._annotationIntrospector.findPOJOBuilder(this._classDef);
    }

    protected Map<String, POJOPropertyBuilder> getPropertyMap() {
        return this._properties;
    }

    public POJOPropertiesCollector collect() {
        this._properties.clear();
        this._addFields();
        this._addMethods();
        this._addCreators();
        this._addInjectables();
        this._removeUnwantedProperties();
        this._renameProperties();
        PropertyNamingStrategy var1 = this._config.getPropertyNamingStrategy();
        if (var1 != null) {
            this._renameUsing(var1);
        }

        for (POJOPropertyBuilder var3 : this._properties.values()) {
            var3.trimByVisibility();
        }

        for (POJOPropertyBuilder var5 : this._properties.values()) {
            var5.mergeAnnotations(this._forSerialization);
        }

        this._sortProperties();
        return this;
    }

    protected void _sortProperties() {
        AnnotationIntrospector var1 = this._annotationIntrospector;
        Boolean var3 = var1 == null ? null : var1.findSerializationSortAlphabetically(this._classDef);
        boolean var2;
        if (var3 == null) {
            var2 = this._config.shouldSortPropertiesAlphabetically();
        } else {
            var2 = var3;
        }

        String[] var4 = var1 == null ? null : var1.findSerializationPropertyOrder(this._classDef);
        if (var2 || this._creatorProperties != null || var4 != null) {
            int var5 = this._properties.size();
            AbstractMap var6;
            if (var2) {
                var6 = new TreeMap();
            } else {
                var6 = new LinkedHashMap(var5 + var5);
            }

            for (POJOPropertyBuilder var8 : this._properties.values()) {
                var6.put(var8.getName(), var8);
            }

            LinkedHashMap var15 = new LinkedHashMap(var5 + var5);
            if (var4 != null) {
                for (String var11 : var4) {
                    POJOPropertyBuilder var12 = (POJOPropertyBuilder)var6.get(var11);
                    if (var12 == null) {
                        for (POJOPropertyBuilder var14 : this._properties.values()) {
                            if (var11.equals(var14.getInternalName())) {
                                var12 = var14;
                                var11 = var14.getName();
                                break;
                            }
                        }
                    }

                    if (var12 != null) {
                        var15.put(var11, var12);
                    }
                }
            }

            if (this._creatorProperties != null) {
                for (POJOPropertyBuilder var18 : this._creatorProperties) {
                    var15.put(var18.getName(), var18);
                }
            }

            var15.putAll(var6);
            this._properties.clear();
            this._properties.putAll(var15);
        }
    }

    protected void _addFields() {
        AnnotationIntrospector var1 = this._annotationIntrospector;

        for (AnnotatedField var3 : this._classDef.fields()) {
            String var4 = var3.getName();
            String var5;
            if (var1 == null) {
                var5 = null;
            } else if (this._forSerialization) {
                var5 = var1.findSerializationName(var3);
            } else {
                var5 = var1.findDeserializationName(var3);
            }

            if ("".equals(var5)) {
                var5 = var4;
            }

            boolean var6 = var5 != null;
            if (!var6) {
                var6 = this._visibilityChecker.isFieldVisible(var3);
            }

            boolean var7 = var1 != null && var1.hasIgnoreMarker(var3);
            this._property(var4).addField(var3, var5, var6, var7);
        }
    }

    protected void _addCreators() {
        AnnotationIntrospector var1 = this._annotationIntrospector;
        if (var1 != null) {
            for (AnnotatedConstructor var3 : this._classDef.getConstructors()) {
                if (this._creatorProperties == null) {
                    this._creatorProperties = new LinkedList<>();
                }

                int var4 = 0;

                for (int var5 = var3.getParameterCount(); var4 < var5; var4++) {
                    AnnotatedParameter var6 = var3.getParameter(var4);
                    String var7 = var1.findDeserializationName(var6);
                    if (var7 != null) {
                        POJOPropertyBuilder var8 = this._property(var7);
                        var8.addCtor(var6, var7, true, false);
                        this._creatorProperties.add(var8);
                    }
                }
            }

            for (AnnotatedMethod var10 : this._classDef.getStaticMethods()) {
                if (this._creatorProperties == null) {
                    this._creatorProperties = new LinkedList<>();
                }

                int var11 = 0;

                for (int var12 = var10.getParameterCount(); var11 < var12; var11++) {
                    AnnotatedParameter var13 = var10.getParameter(var11);
                    String var14 = var1.findDeserializationName(var13);
                    if (var14 != null) {
                        POJOPropertyBuilder var15 = this._property(var14);
                        var15.addCtor(var13, var14, true, false);
                        this._creatorProperties.add(var15);
                    }
                }
            }
        }
    }

    protected void _addMethods() {
        AnnotationIntrospector var1 = this._annotationIntrospector;

        for (AnnotatedMethod var3 : this._classDef.memberMethods()) {
            int var4 = var3.getParameterCount();
            if (var4 == 0) {
                this._addGetterMethod(var3, var1);
            } else if (var4 == 1) {
                this._addSetterMethod(var3, var1);
            } else if (var4 == 2 && var1 != null && var1.hasAnySetterAnnotation(var3)) {
                if (this._anySetters == null) {
                    this._anySetters = new LinkedList<>();
                }

                this._anySetters.add(var3);
            }
        }
    }

    protected void _addGetterMethod(AnnotatedMethod var1, AnnotationIntrospector var2) {
        if (var2 != null) {
            if (var2.hasAnyGetterAnnotation(var1)) {
                if (this._anyGetters == null) {
                    this._anyGetters = new LinkedList<>();
                }

                this._anyGetters.add(var1);
                return;
            }

            if (var2.hasAsValueAnnotation(var1)) {
                if (this._jsonValueGetters == null) {
                    this._jsonValueGetters = new LinkedList<>();
                }

                this._jsonValueGetters.add(var1);
                return;
            }
        }

        String var5 = var2 == null ? null : var2.findSerializationName(var1);
        String var3;
        boolean var4;
        if (var5 == null) {
            var3 = BeanUtil.okNameForRegularGetter(var1, var1.getName());
            if (var3 == null) {
                var3 = BeanUtil.okNameForIsGetter(var1, var1.getName());
                if (var3 == null) {
                    return;
                }

                var4 = this._visibilityChecker.isIsGetterVisible(var1);
            } else {
                var4 = this._visibilityChecker.isGetterVisible(var1);
            }
        } else {
            var3 = BeanUtil.okNameForGetter(var1);
            if (var3 == null) {
                var3 = var1.getName();
            }

            if (var5.length() == 0) {
                var5 = var3;
            }

            var4 = true;
        }

        boolean var6 = var2 == null ? false : var2.hasIgnoreMarker(var1);
        this._property(var3).addGetter(var1, var5, var4, var6);
    }

    protected void _addSetterMethod(AnnotatedMethod var1, AnnotationIntrospector var2) {
        String var5 = var2 == null ? null : var2.findDeserializationName(var1);
        String var3;
        boolean var4;
        if (var5 == null) {
            var3 = BeanUtil.okNameForMutator(var1, this._mutatorPrefix);
            if (var3 == null) {
                return;
            }

            var4 = this._visibilityChecker.isSetterVisible(var1);
        } else {
            var3 = BeanUtil.okNameForMutator(var1, this._mutatorPrefix);
            if (var3 == null) {
                var3 = var1.getName();
            }

            if (var5.length() == 0) {
                var5 = var3;
            }

            var4 = true;
        }

        boolean var6 = var2 == null ? false : var2.hasIgnoreMarker(var1);
        this._property(var3).addSetter(var1, var5, var4, var6);
    }

    protected void _addInjectables() {
        AnnotationIntrospector var1 = this._annotationIntrospector;
        if (var1 != null) {
            for (AnnotatedField var3 : this._classDef.fields()) {
                this._doAddInjectable(var1.findInjectableValueId(var3), var3);
            }

            for (AnnotatedMethod var5 : this._classDef.memberMethods()) {
                if (var5.getParameterCount() == 1) {
                    this._doAddInjectable(var1.findInjectableValueId(var5), var5);
                }
            }
        }
    }

    protected void _doAddInjectable(Object var1, AnnotatedMember var2) {
        if (var1 != null) {
            if (this._injectables == null) {
                this._injectables = new LinkedHashMap<>();
            }

            AnnotatedMember var3 = this._injectables.put(var1, var2);
            if (var3 != null) {
                String var4 = var1 == null ? "[null]" : var1.getClass().getName();
                throw new IllegalArgumentException("Duplicate injectable value with id '" + String.valueOf(var1) + "' (of type " + var4 + ")");
            }
        }
    }

    protected void _removeUnwantedProperties() {
        Iterator var1 = this._properties.entrySet().iterator();

        while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            POJOPropertyBuilder var3 = (POJOPropertyBuilder)var2.getValue();
            if (!var3.anyVisible()) {
                var1.remove();
            } else {
                if (var3.anyIgnorals()) {
                    if (!var3.isExplicitlyIncluded()) {
                        var1.remove();
                        this._addIgnored(var3.getName());
                        continue;
                    }

                    var3.removeIgnored();
                    if (!this._forSerialization && !var3.couldDeserialize()) {
                        this._addIgnored(var3.getName());
                    }
                }

                var3.removeNonVisible();
            }
        }
    }

    private void _addIgnored(String var1) {
        if (!this._forSerialization) {
            if (this._ignoredPropertyNames == null) {
                this._ignoredPropertyNames = new HashSet<>();
            }

            this._ignoredPropertyNames.add(var1);
        }
    }

    protected void _renameProperties() {
        Iterator var1 = this._properties.entrySet().iterator();
        LinkedList var2 = null;

        while (var1.hasNext()) {
            Entry var3 = (Entry)var1.next();
            POJOPropertyBuilder var4 = (POJOPropertyBuilder)var3.getValue();
            String var5 = var4.findNewName();
            if (var5 != null) {
                if (var2 == null) {
                    var2 = new LinkedList();
                }

                var4 = var4.withName(var5);
                var2.add(var4);
                var1.remove();
            }
        }

        if (var2 != null) {
            for (POJOPropertyBuilder var9 : var2) {
                String var10 = var9.getName();
                POJOPropertyBuilder var6 = this._properties.get(var10);
                if (var6 == null) {
                    this._properties.put(var10, var9);
                } else {
                    var6.addAll(var9);
                }
            }
        }
    }

    protected void _renameUsing(PropertyNamingStrategy var1) {
        POJOPropertyBuilder[] var2 = this._properties.values().toArray(new POJOPropertyBuilder[this._properties.size()]);
        this._properties.clear();

        for (POJOPropertyBuilder var6 : var2) {
            String var7 = var6.getName();
            if (this._forSerialization) {
                if (var6.hasGetter()) {
                    var7 = var1.nameForGetterMethod(this._config, var6.getGetter(), var7);
                } else if (var6.hasField()) {
                    var7 = var1.nameForField(this._config, var6.getField(), var7);
                }
            } else if (var6.hasSetter()) {
                var7 = var1.nameForSetterMethod(this._config, var6.getSetter(), var7);
            } else if (var6.hasConstructorParameter()) {
                var7 = var1.nameForConstructorParameter(this._config, var6.getConstructorParameter(), var7);
            } else if (var6.hasField()) {
                var7 = var1.nameForField(this._config, var6.getField(), var7);
            } else if (var6.hasGetter()) {
                var7 = var1.nameForGetterMethod(this._config, var6.getGetter(), var7);
            }

            if (!var7.equals(var6.getName())) {
                var6 = var6.withName(var7);
            }

            POJOPropertyBuilder var8 = this._properties.get(var7);
            if (var8 == null) {
                this._properties.put(var7, var6);
            } else {
                var8.addAll(var6);
            }
        }
    }

    protected void reportProblem(String var1) {
        throw new IllegalArgumentException("Problem with definition of " + this._classDef + ": " + var1);
    }

    protected POJOPropertyBuilder _property(String var1) {
        POJOPropertyBuilder var2 = this._properties.get(var1);
        if (var2 == null) {
            var2 = new POJOPropertyBuilder(var1, this._annotationIntrospector, this._forSerialization);
            this._properties.put(var1, var2);
        }

        return var2;
    }
}

