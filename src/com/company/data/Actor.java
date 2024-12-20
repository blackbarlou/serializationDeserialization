package com.company.data;

public class Actor {
    private String name;
    private String[] knownForMovies;

    public Actor() {} // Constructeur sans argument nécessaire pour la réflexion

    public Actor(String name, String[] knownForMovies) {
        this.name = name;
        this.knownForMovies = knownForMovies;
    }

    public String getName() {
        return name;
    }

    public String[] getKnownForMovies() {
        return knownForMovies;
    }
}
