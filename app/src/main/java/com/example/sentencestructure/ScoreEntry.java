package com.example.sentencestructure;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScoreEntry {
    private String name;
    private String kelas;
    private int score;
    private String timestamp;
    private long rawTimestampMillis;
    private Date rawDate;

    public ScoreEntry() {
        // Required by Firebase
    }

    public ScoreEntry(String name, String kelas, int score, String timestamp) {
        this.name = name;
        this.kelas = kelas;
        this.score = score;
        setTimestamp(timestamp);
    }

    public ScoreEntry(String name, String kelas, int score, String timestamp, long rawTimestampMillis) {
        this.name = name;
        this.kelas = kelas;
        this.score = score;
        this.timestamp = timestamp;
        this.rawTimestampMillis = rawTimestampMillis;
        this.rawDate = new Date(rawTimestampMillis);
    }

    public String getName() {
        return name;
    }

    public String getKelas() {
        return kelas;
    }

    public int getScore() {
        return score;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public long getRawTimestampMillis() {
        return rawTimestampMillis;
    }

    public Date getRawDate() {
        return rawDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
            this.rawDate = sdf.parse(timestamp);
            if (this.rawDate != null) {
                this.rawTimestampMillis = this.rawDate.getTime();
            }
        } catch (ParseException e) {
            this.rawDate = null;
        }
    }

    public void setRawTimestampMillis(long rawTimestampMillis) {
        this.rawTimestampMillis = rawTimestampMillis;
        this.rawDate = new Date(rawTimestampMillis);
    }

    public void setRawDate(Date rawDate) {
        this.rawDate = rawDate;
        if (rawDate != null) {
            this.rawTimestampMillis = rawDate.getTime();
        }
    }
}
