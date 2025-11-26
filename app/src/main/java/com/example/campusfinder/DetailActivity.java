package com.example.campusfinder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.campusfinder.model.Campus;

public class DetailActivity extends AppCompatActivity {

    // --- VARIABEL UI ---
    TextView tvName, tvAddress, tvAccreditation, tvFaculties;
    ImageView imgDetail;
    Button btnWebsite, btnMaps;

    // Variabel Tombol Gedung Umum (Static)
    LinearLayout btnRektorat, btnLib, btnAudi, btnMosque, btnFood;

    // Variabel WADAH Fakultas (Dynamic)
    LinearLayout containerFaculties;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.detail_activity);

        // 1. HUBUNGKAN ID UI UTAMA
        imgDetail = findViewById(R.id.detailImage);
        tvName = findViewById(R.id.detailName);
        tvAddress = findViewById(R.id.detailAddress);
        tvAccreditation = findViewById(R.id.detailAccreditation);
        tvFaculties = findViewById(R.id.detailMajors);
        btnWebsite = findViewById(R.id.btnWebsite);
        btnMaps = findViewById(R.id.btnMaps);

        // 2. HUBUNGKAN ID GEDUNG PENTING
        btnRektorat = findViewById(R.id.btnRektorat);
        btnLib = findViewById(R.id.btnLib);
        btnAudi = findViewById(R.id.btnAudi);
        btnMosque = findViewById(R.id.btnMosque);
        btnFood = findViewById(R.id.btnFood);

        // 3. HUBUNGKAN WADAH FAKULTAS DINAMIS
        containerFaculties = findViewById(R.id.containerFaculties);

        // 4. AMBIL DATA DARI INTENT
        Campus campus = (Campus) getIntent().getSerializableExtra("EXTRA_CAMPUS");

        if (campus != null) {
            setupBasicData(campus);
            setupMainButtons(campus);
            setupBuildingButtons(campus);
            setupDynamicFacultyButtons(campus);
        } else {
            Toast.makeText(this, "Data Kampus Error", Toast.LENGTH_SHORT).show();
        }
    }

    // --- FUNGSI 1: ISI DATA DASAR ---
    private void setupBasicData(Campus campus) {
        tvName.setText(campus.getName());
        tvAddress.setText(campus.getAddress());
        tvAccreditation.setText("Akreditasi: " + campus.getAccreditation());

        StringBuilder sb = new StringBuilder();
        for (String fac : campus.getFaculties()) {
            sb.append("• ").append(fac).append("\n");
        }
        tvFaculties.setText(sb.toString());

        String imageName = campus.getImage();
        if (imageName != null) {
            String clearName = imageName.replace(".jpg", "").replace(".png", "").replace(".jpeg", "");
            int resId = getResources().getIdentifier(clearName, "drawable", getPackageName());
            Glide.with(this).load(resId != 0 ? resId : R.drawable.ic_launcher_background).into(imgDetail);
        }
    }

    // --- FUNGSI 2: TOMBOL UTAMA ---
    private void setupMainButtons(Campus campus) {
        btnMaps.setOnClickListener(v -> {
            String uri = "geo:" + campus.getLatitude() + "," + campus.getLongitude() +
                    "?q=" + campus.getLatitude() + "," + campus.getLongitude() + "(" + Uri.encode(campus.getName()) + ")";
            bukaMaps(uri);
        });

        btnWebsite.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, WebActivity.class);
            intent.putExtra("URL_WEB", campus.getWebsite());
            intent.putExtra("NAMA_KAMPUS", campus.getName());
            startActivity(intent);
        });
    }

    // --- FUNGSI 3: TOMBOL GEDUNG UMUM ---
    private void setupBuildingButtons(Campus campus) {
        btnRektorat.setOnClickListener(v -> cariLokasi("Gedung Rektorat " + campus.getName()));
        btnLib.setOnClickListener(v -> cariLokasi("Perpustakaan " + campus.getName()));
        btnAudi.setOnClickListener(v -> cariLokasi("Auditorium " + campus.getName()));
        btnMosque.setOnClickListener(v -> cariLokasi("Masjid " + campus.getName()));
        btnFood.setOnClickListener(v -> cariLokasi("Kantin " + campus.getName()));
    }

    // --- FUNGSI 4: TOMBOL FAKULTAS DINAMIS ---
    private void setupDynamicFacultyButtons(Campus campus) {
        containerFaculties.removeAllViews();

        for (String facultyName : campus.getFaculties()) {
            View view = LayoutInflater.from(this).inflate(R.layout.item_shortcut, containerFaculties, false);

            TextView tvTitle = view.findViewById(R.id.tvTitle);
            ImageView imgIcon = view.findViewById(R.id.imgIcon);

            String shortName = facultyName.replace("Fakultas ", "").replace("School of ", "").replace("Sekolah ", "");
            tvTitle.setText(shortName);

            String lowerName = facultyName.toLowerCase();
            if (lowerName.contains("teknik") || lowerName.contains("engineering")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_manage);
                imgIcon.setColorFilter(0xFFE65100);
            } else if (lowerName.contains("dokter") || lowerName.contains("medis") || lowerName.contains("gigi")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_add);
                imgIcon.setColorFilter(0xFFD32F2F);
            } else if (lowerName.contains("ekonomi") || lowerName.contains("bisnis")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_agenda);
                imgIcon.setColorFilter(0xFF2E7D32);
            } else if (lowerName.contains("hukum")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_info_details);
                imgIcon.setColorFilter(0xFF333333);
            } else if (lowerName.contains("seni") || lowerName.contains("desain") || lowerName.contains("budaya")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_edit);
                imgIcon.setColorFilter(0xFF9C27B0);
            } else if (lowerName.contains("komputer") || lowerName.contains("informatika")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_save);
                imgIcon.setColorFilter(0xFF1976D2);
            } else if (lowerName.contains("pertanian") || lowerName.contains("alam")) {
                imgIcon.setImageResource(android.R.drawable.ic_menu_gallery);
                imgIcon.setColorFilter(0xFF4CAF50);
            } else {
                imgIcon.setImageResource(android.R.drawable.ic_menu_view);
                imgIcon.setColorFilter(0xFF1976D2);
            }

            view.setOnClickListener(v -> cariLokasi(facultyName + " " + campus.getName()));
            containerFaculties.addView(view);
        }
    }

    private void cariLokasi(String keyword) {
        bukaMaps("geo:0,0?q=" + Uri.encode(keyword));
    }

    private void bukaMaps(String uriString) {
        Uri gmmIntentUri = Uri.parse(uriString);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + uriString)));
        }
    }
}