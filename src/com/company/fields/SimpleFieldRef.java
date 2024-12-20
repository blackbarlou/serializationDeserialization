package com.company.fields;

import java.lang.reflect.Field;

public class SimpleFieldRef extends FieldRef {
    public SimpleFieldRef(Field field) {
        super(field);
    }

    @Override
    public String toJson(Object instance) throws IllegalAccessException {
        if (isIgnored()) return "";

        Object value = field.get(instance);

        // Vérifier si le champ est un tableau
        if (field.getType().isArray()) {
            throw new IllegalArgumentException("SimpleFieldRef ne peut pas traiter les tableaux. Utilisez CollectionFieldRef.");
        }

        if (value == null) return "\"" + getName() + "\":null";

        if (field.getType().equals(String.class)) {
            return "\"" + getName() + "\":\"" + value + "\"";
        }

        return "\"" + getName() + "\":" + value;
    }
}
