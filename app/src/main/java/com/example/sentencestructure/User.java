package com.example.sentencestructure;

public class User {
    private String name;
    private String email;
    private int score;
    private String url;
    private String role;

    public User() {
        this.name = "";
        this.email = "";
        this.score = 0;
        this.url = "";
        this.role = "";
    }

    public User(String name, String email, int score, String url, String role) {
        this.name = name;
        this.email = email;
        this.score = score;
        this.url = url;
        this.role = role;
    }

    public User(String name, String email, int score, String role) {
        this(name, email, score, "", role);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
