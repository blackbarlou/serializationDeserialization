package com.company.reflectors;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class DeSerializationReflector {

    private final Class<?> type;

    public DeSerializationReflector(Class<?> type) {
        this.type = type;
    }

    public <T> T fromJson(String json, Class<T> toType) throws Exception {
        json = json.trim();
        if (json.startsWith("{")) {
            json = json.substring(1);
        }
        if (json.endsWith("}")) {
            json = json.substring(0, json.length() - 1);
        }

        Map<String, String> keyValuePairs = parseJsonToMap(json);

        Constructor<T> constructor = toType.getDeclaredConstructor();
        constructor.setAccessible(true);
        T instance = constructor.newInstance();

        for (Field field : toType.getDeclaredFields()) {
            String fieldName = field.getName();
            if (keyValuePairs.containsKey(fieldName)) {
                field.setAccessible(true);
                Object value = convertValue(keyValuePairs.get(fieldName), field.getType());
                field.set(instance, value);
            }
        }

        return instance;
    }

   private Map<String, String> parseJsonToMap(String json) {
    Map<String, String> keyValuePairs = new HashMap<>();
    int length = json.length();
    int i = 0;

    while (i < length) {
        // Chercher la clé
        int keyStart = json.indexOf("\"", i);
        int keyEnd = json.indexOf("\"", keyStart + 1);
        if (keyStart == -1 || keyEnd == -1) {
            break; // Fin de chaîne ou erreur de format
        }

        String key = json.substring(keyStart + 1, keyEnd);

        // Chercher les deux points (séparateur)
        int colonIndex = json.indexOf(":", keyEnd + 1);
        if (colonIndex == -1) {
            throw new IllegalArgumentException("Format JSON invalide : pas de séparateur ':' pour la clé \"" + key + "\"");
        }

        // Chercher la valeur
        int valueStart = colonIndex + 1;
        char firstChar = json.charAt(valueStart);

        String value;
        if (firstChar == '"') { // Valeur entre guillemets
            int valueEnd = json.indexOf("\"", valueStart + 1);
            if (valueEnd == -1) {
                throw new IllegalArgumentException("Format JSON invalide : guillemet manquant pour la valeur de la clé \"" + key + "\"");
            }
            value = json.substring(valueStart + 1, valueEnd);
            i = valueEnd + 1;
        } else if (firstChar == '[') { // Valeur tableau
            int arrayEnd = json.indexOf("]", valueStart);
            if (arrayEnd == -1) {
                throw new IllegalArgumentException("Format JSON invalide : crochet fermant manquant pour la valeur tableau de la clé \"" + key + "\"");
            }
            value = json.substring(valueStart, arrayEnd + 1);
            i = arrayEnd + 1;
        } else { // Valeur simple (nombre, boolean, null)
            int valueEnd = json.indexOf(",", valueStart);
            if (valueEnd == -1) { // Dernière paire clé-valeur
                valueEnd = length;
            }
            value = json.substring(valueStart, valueEnd).trim();
            i = valueEnd;
        }

        // Ajouter la paire clé-valeur à la map
        keyValuePairs.put(key, value);

        // Ignorer la virgule si présente
        if (i < length && json.charAt(i) == ',') {
            i++;
        }
    }

    return keyValuePairs;
}


    private Object convertValue(String value, Class<?> type) {
        value = value.trim();
        if (type.equals(int.class) || type.equals(Integer.class)) {
            return Integer.parseInt(value);
        } else if (type.equals(float.class) || type.equals(Float.class)) {
            return Float.parseFloat(value);
        } else if (type.equals(double.class) || type.equals(Double.class)) {
            return Double.parseDouble(value);
        } else if (type.equals(boolean.class) || type.equals(Boolean.class)) {
            return Boolean.parseBoolean(value);
        } else if (type.equals(String.class)) {
            return value.replace("\"", "");
        }

        if (type.isArray()) {
            Class<?> componentType = type.getComponentType();
            if (componentType.equals(String.class)) {
                return parseStringArray(value);
            }
            throw new IllegalArgumentException("Unsupported array type: " + componentType);
        }

        throw new IllegalArgumentException("Unsupported type: " + type);
    }

    private String[] parseStringArray(String jsonArray) {
        jsonArray = jsonArray.trim();
        if (jsonArray.startsWith("[")) {
            jsonArray = jsonArray.substring(1);
        }
        if (jsonArray.endsWith("]")) {
            jsonArray = jsonArray.substring(0, jsonArray.length() - 1);
        }

        String[] elements = jsonArray.split(",");
        for (int i = 0; i < elements.length; i++) {
            elements[i] = elements[i].trim().replace("\"", "");
        }

        return elements;
    }
}
