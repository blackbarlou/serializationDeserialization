package com.company.fields;

import java.lang.reflect.Field;

/**
 * Représente un champ simple dans un objet (type primitif ou chaîne)
 * et fournit des méthodes pour le convertir en JSON.
 */
public class SimpleFieldRef extends FieldRef {

    /**
     * Constructeur qui initialise un champ simple.
     * 
     * @param field Le champ Java reflété.
     */
    public SimpleFieldRef(Field field) {
        super(field); // Appelle le constructeur de la classe parente FieldRef
    }

    /**
     * Convertit le champ en une chaîne JSON.
     *
     * @param instance L'instance de l'objet contenant le champ.
     * @return Une représentation JSON du champ sous forme de chaîne.
     * @throws IllegalAccessException Si l'accès au champ est interdit.
     */
    @Override
    public String toJson(Object instance) throws IllegalAccessException {
        // Vérifie si le champ est marqué comme ignoré  (annotation @Ignored)
        if (isIgnored()) return "";

        // Récupère la valeur du champ à partir de l'instance fournie
        Object value = field.get(instance);

        // Vérifie si le champ est un tableau, ce qui n'est pas autorisé ici
        if (field.getType().isArray()) {
            throw new IllegalArgumentException("SimpleFieldRef ne peut pas traiter les tableaux. Utilisez CollectionFieldRef.");
        }

        // Si la valeur est nulle, retourne un champ JSON avec "null" comme valeur
        if (value == null) return "\"" + getName() + "\":null";

        // Si le champ est une chaîne (String), l'entourer de guillemets dans le JSON
        if (field.getType().equals(String.class)) {
            return "\"" + getName() + "\":\"" + value + "\"";
        }

        // Pour les autres types simples (primitifs, objets wrapper),
        // retourne la valeur directement sans guillemets
        return "\"" + getName() + "\":" + value;
    }
}