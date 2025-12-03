package com.example.sentencestructure;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;

public class MateriModel implements Serializable {
    private String id;
    private String title;
    private String introduction;

    // Diperlukan untuk Firebase atau proses deserialisasi
    public MateriModel() {
    }

    public MateriModel(@NonNull String id, @NonNull String title, @NonNull String introduction) {
        this.id = id;
        this.title = title;
        this.introduction = introduction;
    }

    // ID
    @NonNull
    public String getId() {
        return id != null ? id : "";
    }

    public void setId(@Nullable String id) {
        this.id = id;
    }

    // Title
    @NonNull
    public String getTitle() {
        return title != null ? title : "";
    }

    public void setTitle(@Nullable String title) {
        this.title = title;
    }

    // Content / Introduction
    @NonNull
    public String getIntroduction() {
        return introduction != null ? introduction : "";
    }

    public void setIntroduction(@Nullable String introduction) {
        this.introduction = introduction;
    }

    // Untuk keperluan debugging (log print dll)
    @Override
    public String toString() {
        String introPreview = "";
        if (introduction != null && !introduction.isEmpty()) {
            introPreview = introduction.length() > 30 ? introduction.substring(0, 30) + "..." : introduction;
        }
        return "MateriModel{" +
                "id='" + getId() + '\'' +
                ", title='" + getTitle() + '\'' +
                ", intro='" + introPreview + '\'' +
                '}';
    }
}
