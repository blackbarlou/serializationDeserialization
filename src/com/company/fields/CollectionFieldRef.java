package com.company.fields;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;

public class CollectionFieldRef extends FieldRef {

    /**
     * Constructeur pour analyser un champ de type collection ou tableau.
     *
     * @param field Le champ Java reflété.
     */
    public CollectionFieldRef(Field field) {
        super(field);
    }

    @Override
    public String toJson(Object instance) throws IllegalAccessException {
        if (isIgnored()) return "";

        Object collection = field.get(instance);

        if (collection == null) {
            return "\"" + getName() + "\":null";
        }

        StringBuilder json = new StringBuilder();
        json.append("\"").append(getName()).append("\":[");

        if (collection.getClass().isArray()) {
            // Gérer les tableaux
            int length = Array.getLength(collection);
            for ( int i = 0; i < length; i++ ) {
                Object element = Array.get(collection, i);
                json.append(serializeElement(element));
                if (i < length - 1) {
                    json.append(",");
                }
            }
        } else if (collection instanceof Collection) {
            // Gérer les collections
            Collection<?> coll = (Collection<?>) collection;
            int size = coll.size();
            int i = 0;
            for (Object element : coll) {
                json.append(serializeElement(element));
                if (i < size - 1) {
                    json.append(",");
                }
                i++;
            }
        } else {
            throw new IllegalArgumentException("Unsupported collection type: " + collection.getClass());
        }

        json.append("]");
        return json.toString();
    }

    /**
     * Sérialise un élément d'un tableau ou d'une collection.
     *
     * @param element L'élément à sérialiser.
     * @return Une chaîne JSON représentant l'élément.
     * @throws IllegalAccessException Si un champ de l'élément n'est pas accessible.
     */
    private String serializeElement(Object element) throws IllegalAccessException {
        if (element == null) {
            return "null";
        } else if (element.getClass().isPrimitive() || element instanceof String || element instanceof Number || element instanceof Boolean) {
            // Sérialiser les types simples
            if (element instanceof String) {
                return "\"" + element + "\"";
            }
            return element.toString();
        } else {
            // Sérialiser les objets complexes
            return new com.company.reflectors.SerializationReflector(element.getClass()).toJson(element);
        }
    }
}
