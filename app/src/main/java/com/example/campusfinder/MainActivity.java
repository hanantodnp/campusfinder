package com.example.campusfinder;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusfinder.adapter.CampusAdapter;
import com.example.campusfinder.model.Campus;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    CampusAdapter adapter;
    ArrayList<Campus> campusList = new ArrayList<>();
    SearchView searchView;

    // Variabel Tombol Filter
    TextView btnAll, btnPtn, btnPts, btnFav;

    // Variabel Empty State
    LinearLayout layoutEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Menggunakan 'this.' untuk menghindari bug Ambiguous method call
        this.setContentView(R.layout.activity_main);

        // Hubungkan ID dari XML
        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);

        btnAll = findViewById(R.id.btnAll);
        btnPtn = findViewById(R.id.btnPtn);
        btnPts = findViewById(R.id.btnPts);
        btnFav = findViewById(R.id.btnFav);

        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load Data
        loadJSON();

        // Pasang Adapter
        adapter = new CampusAdapter(this, campusList);
        recyclerView.setAdapter(adapter);

        // Setup Fitur
        setupSearch();
        setupFilter();
    }

    // --- LOGIKA FILTER TOMBOL ---
    private void setupFilter() {
        // Klik SEMUA
        btnAll.setOnClickListener(v -> {
            updateButtonColor(btnAll);
            checkEmptyState(campusList); // Tampilkan semua
        });

        // Klik PTN
        btnPtn.setOnClickListener(v -> {
            updateButtonColor(btnPtn);
            filterByCategory("PTN", false);
        });

        // Klik PTS
        btnPts.setOnClickListener(v -> {
            updateButtonColor(btnPts);
            filterByCategory("PTS", false);
        });

        // Klik FAVORIT
        btnFav.setOnClickListener(v -> {
            updateButtonColor(btnFav);
            filterByCategory("", true);
        });
    }

    // Ubah Warna Tombol
    private void updateButtonColor(TextView selectedBtn) {
        resetButton(btnAll);
        resetButton(btnPtn);
        resetButton(btnPts);
        resetButton(btnFav);

        // Set tombol terpilih jadi Biru & Teks Putih
        selectedBtn.setBackgroundResource(R.drawable.bg_chip_blue);
        selectedBtn.setTextColor(getResources().getColor(android.R.color.white));
    }

    private void resetButton(TextView btn) {
        // Reset jadi Abu & Teks Hitam
        btn.setBackgroundResource(R.drawable.bg_chip_gray);
        // Pakai android.R.color.black agar aman jika colors.xml tidak punya warna hitam
        btn.setTextColor(getResources().getColor(android.R.color.black));
    }

    // Logic Filter Data List
    private void filterByCategory(String type, boolean isFavOnly) {
        ArrayList<Campus> filtered = new ArrayList<>();
        for (Campus item : campusList) {
            if (isFavOnly) {
                if (item.isFavorite()) filtered.add(item);
            } else {
                if (item.getType() != null && item.getType().equalsIgnoreCase(type)) {
                    filtered.add(item);
                }
            }
        }
        // Cek Hasil Filter
        checkEmptyState(filtered);
    }

    // --- LOGIKA PENCARIAN NAMA ---
    private void setupSearch() {
        searchView.clearFocus();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterByName(newText);
                return true;
            }
        });
    }

    private void filterByName(String text) {
        ArrayList<Campus> filtered = new ArrayList<>();
        for (Campus item : campusList) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filtered.add(item);
            }
        }
        // Cek Hasil Pencarian
        checkEmptyState(filtered);
    }

    // --- HELPER METHOD: CEK EMPTY STATE ---
    private void checkEmptyState(ArrayList<Campus> filteredList) {
        if (filteredList.isEmpty()) {
            // Jika Kosong: Munculkan Gambar Empty
            recyclerView.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            // Jika Ada Data: Munculkan List
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
            adapter.filterList(filteredList);
        }
    }

    // --- LOAD DATA DARI JSON ---
    private void loadJSON() {
        try {
            InputStream is = getAssets().open("campus.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                JSONArray arrFaculties = obj.getJSONArray("faculties");
                List<String> faculties = new ArrayList<>();

                for (int j = 0; j < arrFaculties.length(); j++) {
                    faculties.add(arrFaculties.getString(j));
                }

                campusList.add(new Campus(
                        obj.getInt("id"),
                        obj.getString("name"),
                        obj.getString("address"),
                        obj.getDouble("latitude"),
                        obj.getDouble("longitude"),
                        obj.getString("accreditation"),
                        faculties,
                        obj.getString("website"),
                        obj.getString("image"),
                        obj.getString("type"),
                        obj.getBoolean("isFavorite")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal Load JSON: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}