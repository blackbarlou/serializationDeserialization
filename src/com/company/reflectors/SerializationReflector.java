package com.company.reflectors;

import com.company.fields.CollectionFieldRef;
import com.company.fields.FieldRef;
import com.company.fields.ObjectFieldRef;
import com.company.fields.SimpleFieldRef;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsable de la sérialisation d'objets en JSON.
 * Cette classe analyse les champs d'une classe donnée et les organise
 * en catégories (champs simples, objets imbriqués, collections/tableaux)
 * pour produire une représentation JSON d'une instance de cette classe.
 */
public class SerializationReflector {
    // Liste des champs simples (types primitifs et String)
    private final List<SimpleFieldRef> simpleFields = new ArrayList<>();
    
    // Liste des champs objets imbriqués
    private final List<ObjectFieldRef> objectFields = new ArrayList<>();
    
    // Liste des champs de type tableau ou collection
    private final List<CollectionFieldRef> collectionFields = new ArrayList<>();

    /**
     * Constructeur qui analyse les champs de la classe spécifiée
     * et les organise en différentes catégories.
     *
     * @param type La classe à analyser.
     */
    public SerializationReflector(Class<?> type) {
        // Parcourt tous les champs déclarés dans la classe donnée
        for (Field field : type.getDeclaredFields()) {
            if (field.getType().isPrimitive() || field.getType().equals(String.class)) {
                // Les champs de types primitifs ou String sont ajoutés à simpleFields
                simpleFields.add(new SimpleFieldRef(field));
            } else if (field.getType().isArray() || List.class.isAssignableFrom(field.getType())) {
                // Les champs de type tableau ou collection sont ajoutés à collectionFields
                collectionFields.add(new CollectionFieldRef(field));
            } else {
                // Les autres champs (objets imbriqués) sont ajoutés à objectFields
                objectFields.add(new ObjectFieldRef(field));
            }
        }
    }

    /**
     * Sérialise un objet Java en une chaîne JSON sans indentation.
     * Appelle la version indentée avec un niveau initial de 0.
     *
     * @param instance L'objet à sérialiser.
     * @return Une chaîne JSON représentant l'objet.
     * @throws IllegalAccessException Si un champ n'est pas accessible.
     */
    public String toJson(Object instance) throws IllegalAccessException {
        return toJson(instance, 0); // Appel avec un niveau d'indentation initial de 0
    }

    /**
     * Sérialise un objet Java en une chaîne JSON avec gestion de l'indentation.
     *
     * @param instance L'objet à sérialiser.
     * @param indentationLevel Le niveau actuel d'indentation.
     * @return Une chaîne JSON formatée représentant l'objet.
     * @throws IllegalAccessException Si un champ n'est pas accessible.
     */
    public String toJson(Object instance, int indentationLevel) throws IllegalAccessException {
        if (instance == null) {
            return "null"; // Retourne null si l'objet est nul
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n"); // Début de l'objet JSON

        // Sérialiser les champs simples
        for (int i = 0; i < simpleFields.size(); i++) {
            FieldRef field = simpleFields.get(i);
            json.append(getIndentation(indentationLevel + 1)); // Ajoute l'indentation
            json.append(field.toJson(instance)); // Sérialise le champ simple
            if (i < simpleFields.size() - 1 || !objectFields.isEmpty() || !collectionFields.isEmpty()) {
                json.append(","); // Ajoute une virgule si ce n'est pas le dernier champ
            }
            json.append("\n");
        }

        // Sérialiser les champs objets imbriqués
        for (int i = 0; i < objectFields.size(); i++) {
            FieldRef field = objectFields.get(i);
            json.append(getIndentation(indentationLevel + 1)); // Ajoute l'indentation
            json.append(field.toJson(instance)); // Sérialise l'objet imbriqué
            if (i < objectFields.size() - 1 || !collectionFields.isEmpty()) {
                json.append(","); // Ajoute une virgule si ce n'est pas le dernier champ
            }
            json.append("\n");
        }

        // Sérialiser les tableaux et collections
        for (int i = 0; i < collectionFields.size(); i++) {
            FieldRef field = collectionFields.get(i);
            Field collectionField = field.getField(); // Récupère le champ via FieldRef
            collectionField.setAccessible(true);

            Object collection = collectionField.get(instance); // Récupère la valeur du champ

            json.append(getIndentation(indentationLevel + 1)); // Ajoute l'indentation
            if (collection == null) {
                json.append("\"").append(field.getName()).append("\":null");
            } else if (collection.getClass().isArray()) {
                // Gestion des tableaux
                json.append("\"").append(field.getName()).append("\":[\n");
                int length = java.lang.reflect.Array.getLength(collection);
                for (int j = 0; j < length; j++) {
                    Object element = java.lang.reflect.Array.get(collection, j); // Récupère chaque élément du tableau
                    json.append(getIndentation(indentationLevel + 2)); // Ajoute une indentation supplémentaire
                    if (element instanceof String) {
                        json.append("\"").append(element).append("\""); // Sérialise une chaîne
                    } else {
                        // Sérialise un objet imbriqué
                        json.append(new SerializationReflector(element.getClass()).toJson(element, indentationLevel + 2));
                    }
                    if (j < length - 1) {
                        json.append(","); // Ajoute une virgule entre les éléments du tableau
                    }
                    json.append("\n");
                }
                json.append(getIndentation(indentationLevel + 1)).append("]");
            }
            if (i < collectionFields.size() - 1) {
                json.append(","); // Ajoute une virgule si ce n'est pas le dernier champ
            }
            json.append("\n");
        }

        json.append(getIndentation(indentationLevel)).append("}"); // Fin de l'objet JSON
        return json.toString();
    }

    /**
     * Génère une chaîne représentant l'indentation pour le niveau donné.
     *
     * @param level Le niveau d'indentation.
     * @return Une chaîne contenant des espaces correspondant au niveau d'indentation.
     */
    private String getIndentation(int level) {
        return "    ".repeat(level); // Ajoute 4 espaces par niveau d'indentation
    }
}