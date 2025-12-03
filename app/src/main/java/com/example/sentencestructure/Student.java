package com.example.sentencestructure;

public class Student {
    private String name;
    private String email;
    private String kelas;
    private String level;
    private String role; // Tambahan

    // Diperlukan konstruktor kosong untuk Firebase
    public Student() {
    }

    // Konstruktor lengkap (5 parameter)
    public Student(String name, String email, String kelas, String level, String role) {
        this.name = name;
        this.email = email;
        this.kelas = kelas;
        this.level = level;
        this.role = role;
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

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
