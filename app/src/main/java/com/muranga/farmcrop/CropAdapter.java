package com.muranga.farmcrop;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropAdapter.CropViewHolder> {

    public interface OnCropClickListener {
        void onCropClick(Crop crop);
    }

    private final Context context;
    private final OnCropClickListener listener;
    private List<Crop> crops = new ArrayList<>();

    public CropAdapter(Context context, OnCropClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setCrops(List<Crop> crops) {
        this.crops = crops;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CropViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_crop, parent, false);
        return new CropViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CropViewHolder holder, int position) {
        Crop crop = crops.get(position);
        holder.tvName.setText(crop.getName() + " (" + crop.getPlotName() + ")");
        holder.tvStatus.setText(crop.getStatusText());
        holder.itemView.setOnClickListener(v -> listener.onCropClick(crop));
    }

    @Override
    public int getItemCount() {
        return crops.size();
    }

    static class CropViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus;
        CropViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCropName);
            tvStatus = itemView.findViewById(R.id.tvCropStatus);
        }
    }
}