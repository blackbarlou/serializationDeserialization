package com.company.data;

public class Movie {
    private String title;
    private float rating;
    private String[] genres;
    private Actor[] actors;

    public Movie(String title, float rating, String[] genres, Actor[] actors) {
        this.title = title;
        this.rating = rating;
        this.genres = genres;
        this.actors = actors;
    }
}