package com.company.annotations;

/**
 * Annotation utilisée pour indiquer un alias pour un champ lors de la sérialisation JSON.
 */
public @interface Alias {
    String value();
}
