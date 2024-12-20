package com.company.fields;

import com.company.annotations.Alias;
import com.company.annotations.Ignored;

import java.lang.reflect.Field;

public abstract class FieldRef {
    protected final Field field;
    protected final String name;
    protected final boolean ignored;

    public FieldRef(Field field) {
        this.field = field;
        this.field.setAccessible(true);

        Alias alias = field.getAnnotation(Alias.class);
        Ignored ignoredAnnotation = field.getAnnotation(Ignored.class);

        this.name = (alias != null) ? alias.value() : field.getName();
        this.ignored = (ignoredAnnotation != null);
    }

    public String getName() {
        return name;
    }

    public boolean isIgnored() {
        return ignored;
    }

    public Field getField() {
        return field;
    }

    public abstract String toJson(Object instance) throws IllegalAccessException;
}
