package com.muranga.farmcrop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalCrops, tvUpcomingHarvests;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        tvTotalCrops = findViewById(R.id.tvTotalCrops);
        tvUpcomingHarvests = findViewById(R.id.tvUpcomingHarvests);

        Button btnViewCrops = findViewById(R.id.btnViewCrops);
        Button btnAddCrop = findViewById(R.id.btnAddCrop);

        btnViewCrops.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CropListActivity.class)));

        btnAddCrop.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddEditCropActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int total = db.getTotalCrops();
        int upcoming = db.getUpcomingHarvestsCount(7);
        tvTotalCrops.setText("Total crops planted: " + total);
        tvUpcomingHarvests.setText("Harvests due in 7 days: " + upcoming);
    }
}