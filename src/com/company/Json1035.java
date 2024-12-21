package com.company;

import com.company.reflectors.SerializationReflector;
import com.company.reflectors.DeSerializationReflector;

/**
 * Classe principale pour gérer la sérialisation et la désérialisation JSON.
 */
public class Json1035 {

    /**
     * Sérialise un objet Java en une chaîne JSON.
     *
     * @param o L'objet à sérialiser.
     * @return Une chaîne JSON représentant l'objet.
     * @throws IllegalAccessException Si un champ de l'objet n'est pas accessible.
     */
    public String serialize(Object o) throws IllegalAccessException {
        if (o == null) {
            return "null";
        }

        // Utiliser SerializationReflector pour gérer la sérialisation
        SerializationReflector reflector = new SerializationReflector(o.getClass());
        return reflector.toJson(o);
    }

    /**
     * Désérialise une chaîne JSON en une instance de la classe spécifiée.
     *
     * @param json   La chaîne JSON à analyser.
     * @param toType La classe cible pour la désérialisation.
     * @param <T>    Le type générique de la classe cible.
     * @return Une instance de la classe cible avec les données du JSON.
     * @throws Exception En cas d'erreur lors de la désérialisation.
     */
    public <T> T deserialize(String json, Class<T> toType) throws Exception {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("Le JSON ne peut pas être null ou vide.");
        }

        // Nettoyer la chaîne JSON pour retirer les accolades externes
        json = json.trim();
        if ( json.startsWith("{") ) {
            json = json.substring(1);
        }
        if (json.endsWith("}")) {
            json = json.substring(0, json.length() - 1);
        }

        // Initialiser un reflecteur de désérialisation
        DeSerializationReflector reflector = new DeSerializationReflector(toType);

        // Désérialiser en utilisant le reflecteur
        return reflector.fromJson(json, toType);
    }
}
