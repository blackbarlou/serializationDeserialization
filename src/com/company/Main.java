package com.company;

import com.company.data.Actor;
import com.company.data.Movie;

public class Main {
    public static void main(String[] args) {
        try {
            // Création d'un objet Actor
            Actor actor = new Actor("Elijah Wood", new String[]{"Lord of the Rings", "The Good Son"});
            Actor actor2 = new Actor("Ian McKellen", new String[]{"X-Men", "Hobbit"});
            Actor actor3 = new Actor("Orlando Bloom", new String[]{"Pirates of the Caribbean", "Kingdom of Heaven"});
             Movie movie1 = new Movie("Lord of the Rings", 8.8f, new String[]{"Action", "Adventure", "Drama"},
                new Actor[]{actor, actor2, actor3});


            // Sérialisation
            Json1035 json1035 = new Json1035();
            String json = json1035.serialize(movie1);
            System.out.println("JSON généré :");
            System.out.println(json);

            // Désérialisation
            String jsonInput = "{\"name\":\"Elijah Wood\",\"knownForMovies\":[\"Lord of the Rings\",\"The Good Son\"]}";
            Actor deserializedActor = json1035.deserialize(jsonInput, Actor.class);
            System.out.println("\nObjet désérialisé :");
            System.out.println("Nom : " + deserializedActor.getName());
            System.out.println("Films : ");
            for (String movie : deserializedActor.getKnownForMovies()) {
                System.out.println(" - " + movie);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
