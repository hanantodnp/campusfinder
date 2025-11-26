package com.example.campusfinder.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.campusfinder.DetailActivity;
import com.example.campusfinder.R;
import com.example.campusfinder.model.Campus;
import java.util.List;

public class CampusAdapter extends RecyclerView.Adapter<CampusAdapter.ViewHolder> {

    private Context context;
    private List<Campus> campusList;

    public CampusAdapter(Context context, List<Campus> campusList) {
        this.context = context;
        this.campusList = campusList;
    }

    public void filterList(List<Campus> filteredList) {
        campusList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_campus, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Campus campus = campusList.get(position);

        // 1. Set Data Utama (Hanya yang ada di desain modern)
        holder.tvName.setText(campus.getName());
        holder.tvAddress.setText(campus.getAddress());
        holder.tvAccreditation.setText(campus.getAccreditation()); // Chip Akreditasi

        // --- BAGIAN FAKULTAS & WEBSITE DIHAPUS DARI SINI ---
        // (Karena di desain kartu modern, info ini bikin semak.
        // User akan melihatnya nanti pas klik detail)

        // 2. Load Gambar
        String imageName = campus.getImage();
        if (imageName != null) {
            imageName = imageName.replace(".jpg", "").replace(".png", "").replace(".jpeg", "");
            int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());

            Glide.with(context)
                    .load(resId != 0 ? resId : R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(holder.imgCampus);
        }

        // 3. KLIK KARTU (Satu kartu full bisa diklik)
        holder.btnDetail.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("EXTRA_CAMPUS", campus);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return campusList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress, tvAccreditation, btnDetail;
        // tvFaculties dan tvWebsite DIHAPUS karena tidak dipakai di desain baru
        ImageView imgCampus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            // Hubungkan dengan ID yang ada di item_campus.xml (Modern Version)
            tvName = itemView.findViewById(R.id.campusName);
            tvAddress = itemView.findViewById(R.id.campusAddress);
            tvAccreditation = itemView.findViewById(R.id.campusAccreditation);

            // Di desain modern, btnDetail adalah overlay transparan yang menutupi seluruh kartu
            btnDetail = itemView.findViewById(R.id.btnDetail);

            imgCampus = itemView.findViewById(R.id.imgCampusImage);
        }
    }
}