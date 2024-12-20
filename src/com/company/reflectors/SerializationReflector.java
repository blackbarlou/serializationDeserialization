package com.company.reflectors;

import com.company.fields.CollectionFieldRef;
import com.company.fields.FieldRef;
import com.company.fields.ObjectFieldRef;
import com.company.fields.SimpleFieldRef;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class SerializationReflector {
    private final List<SimpleFieldRef> simpleFields = new ArrayList<>();
    private final List<ObjectFieldRef> objectFields = new ArrayList<>();
    private final List<CollectionFieldRef> collectionFields = new ArrayList<>();

    public SerializationReflector(Class<?> type) {
        for (Field field : type.getDeclaredFields()) {
            if (field.getType().isPrimitive() || field.getType().equals(String.class)) {
                simpleFields.add(new SimpleFieldRef(field));
            } else if (field.getType().isArray() || List.class.isAssignableFrom(field.getType())) {
                collectionFields.add(new CollectionFieldRef(field));
            } else {
                objectFields.add(new ObjectFieldRef(field));
            }
        }
    }

    public String toJson(Object instance) throws IllegalAccessException {
        return toJson(instance, 0); // Appel avec un niveau d'indentation initial de 0
    }

    public String toJson(Object instance, int indentationLevel) throws IllegalAccessException {
        if (instance == null) {
            return "null";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");

        // Sérialiser les champs simples
        for (int i = 0; i < simpleFields.size(); i++) {
            FieldRef field = simpleFields.get(i);
            json.append(getIndentation(indentationLevel + 1));
            json.append(field.toJson(instance));
            if (i < simpleFields.size() - 1 || !objectFields.isEmpty() || !collectionFields.isEmpty()) {
                json.append(",");
            }
            json.append("\n");
        }

        // Sérialiser les champs objets imbriqués
        for (int i = 0; i < objectFields.size(); i++) {
            FieldRef field = objectFields.get(i);
            json.append(getIndentation(indentationLevel + 1));
            json.append(field.toJson(instance));
            if (i < objectFields.size() - 1 || !collectionFields.isEmpty()) {
                json.append(",");
            }
            json.append("\n");
        }

        // Sérialiser les tableaux et collections
        for (int i = 0; i < collectionFields.size(); i++) {
            FieldRef field = collectionFields.get(i);
            Field collectionField = field.getField();
            collectionField.setAccessible(true);

            Object collection = collectionField.get(instance);

            json.append(getIndentation(indentationLevel + 1));
            if (collection == null) {
                json.append("\"").append(field.getName()).append("\":null");
            } else if (collection.getClass().isArray()) {
                json.append("\"").append(field.getName()).append("\":[\n");
                int length = java.lang.reflect.Array.getLength(collection);
                for (int j = 0; j < length; j++) {
                    Object element = java.lang.reflect.Array.get(collection, j);
                    json.append(getIndentation(indentationLevel + 2));
                    if (element instanceof String) {
                        json.append("\"").append(element).append("\"");
                    } else {
                        json.append(new SerializationReflector(element.getClass()).toJson(element, indentationLevel + 2));
                    }
                    if (j < length - 1) {
                        json.append(",");
                    }
                    json.append("\n");
                }
                json.append(getIndentation(indentationLevel + 1)).append("]");
            }
            if (i < collectionFields.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append(getIndentation(indentationLevel)).append("}");
        return json.toString();
    }

    private String getIndentation(int level) {
        return "    ".repeat(level); // Ajoute 4 espaces par niveau d'indentation
    }
}
