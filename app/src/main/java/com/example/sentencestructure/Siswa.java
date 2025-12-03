package com.example.sentencestructure;

public class Siswa {
    private String id;        // <- tambahkan ini
    private String nis;
    private String username;
    private String kelas;

    public Siswa() {
    }

    public Siswa(String nis, String username, String kelas) {
        this.nis = nis;
        this.username = username;
        this.kelas = kelas;
    }

    // Getter dan Setter ID
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }
}
