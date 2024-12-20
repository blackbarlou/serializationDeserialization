package com.company.fields;

import com.company.reflectors.SerializationReflector;

import java.lang.reflect.Field;

public class ObjectFieldRef extends FieldRef {
    private final SerializationReflector reflector;

    public ObjectFieldRef(Field field) {
        super(field);
        this.reflector = new SerializationReflector(field.getType());
    }

    @Override
    public String toJson(Object instance) throws IllegalAccessException {
        if (isIgnored()) return "";

        Object value = field.get(instance);
        if (value == null) return "\"" + getName() + "\":null";

        return "\"" + getName() + "\":" + reflector.toJson(value);
    }
}
