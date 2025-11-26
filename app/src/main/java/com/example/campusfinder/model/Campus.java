package com.example.campusfinder.model;

import java.io.Serializable;
import java.util.List;

public class Campus implements Serializable {
    private int id;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private String accreditation;
    private List<String> faculties;
    private String website;
    private String image;

    // --- DATA BARU (Penyebab Error) ---
    private String type;       // "PTN" atau "PTS"
    private boolean isFavorite; // true atau false

    // --- CONSTRUCTOR DIPERBARUI (Menerima 11 Data) ---
    public Campus(int id, String name, String address, double latitude, double longitude,
                  String accreditation, List<String> faculties, String website, String image,
                  String type, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.accreditation = accreditation;
        this.faculties = faculties;
        this.website = website;
        this.image = image;
        this.type = type;           // Simpan Type
        this.isFavorite = isFavorite; // Simpan Favorite
    }

    // Getter Lama
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getAccreditation() { return accreditation; }
    public List<String> getFaculties() { return faculties; }
    public String getWebsite() { return website; }
    public String getImage() { return image; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    // --- GETTER BARU (Agar MainActivity tidak error) ---
    public String getType() { return type; }
    public boolean isFavorite() { return isFavorite; }
}