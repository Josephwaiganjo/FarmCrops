package com.muranga.farmcrop;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CropDetailActivity extends AppCompatActivity {

    private long cropId;
    private DatabaseHelper db;
    private TextView tvName, tvPlot, tvPlanting, tvHarvest, tvArea, tvStatus;
    private ActivityAdapter activityAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop_detail);

        db = new DatabaseHelper(this);
        cropId = getIntent().getLongExtra("crop_id", -1);

        tvName = findViewById(R.id.tvDetailName);
        tvPlot = findViewById(R.id.tvDetailPlot);
        tvPlanting = findViewById(R.id.tvDetailPlanting);
        tvHarvest = findViewById(R.id.tvDetailHarvest);
        tvArea = findViewById(R.id.tvDetailArea);
        tvStatus = findViewById(R.id.tvDetailStatus);

        Button btnEdit = findViewById(R.id.btnEditCrop);
        Button btnDelete = findViewById(R.id.btnDeleteCrop);
        Button btnAddActivity = findViewById(R.id.btnAddActivity);

        RecyclerView recyclerActivities = findViewById(R.id.recyclerActivities);
        recyclerActivities.setLayoutManager(new LinearLayoutManager(this));
        activityAdapter = new ActivityAdapter();
        recyclerActivities.setAdapter(activityAdapter);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(CropDetailActivity.this, AddEditCropActivity.class);
            intent.putExtra("crop_id", cropId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        btnAddActivity.setOnClickListener(v -> {
            Intent intent = new Intent(CropDetailActivity.this, AddActivityActivity.class);
            intent.putExtra("crop_id", cropId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCropDetails();
    }

    private void loadCropDetails() {
        Crop crop = db.getCrop(cropId);
        if (crop == null) { finish(); return; }
        tvName.setText(crop.getName());
        tvPlot.setText("Plot: " + crop.getPlotName());
        tvPlanting.setText("Planted: " + crop.getPlantingDate());
        tvHarvest.setText("Expected harvest: " + crop.getHarvestDate());
        tvArea.setText("Area planted: " + crop.getArea());
        tvStatus.setText(crop.getStatusText());
        activityAdapter.setActivities(db.getActivitiesForCrop(cropId));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Crop")
                .setMessage("Delete this crop and all its activity logs?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteCrop(cropId);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}