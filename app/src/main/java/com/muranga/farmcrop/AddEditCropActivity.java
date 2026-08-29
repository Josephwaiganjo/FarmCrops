package com.muranga.farmcrop;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddEditCropActivity extends AppCompatActivity {

    private EditText etCropName, etPlotName, etPlantingDate, etHarvestDate, etArea;
    private DatabaseHelper db;
    private long cropId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_crop);

        db = new DatabaseHelper(this);

        etCropName = findViewById(R.id.etCropName);
        etPlotName = findViewById(R.id.etPlotName);
        etPlantingDate = findViewById(R.id.etPlantingDate);
        etHarvestDate = findViewById(R.id.etHarvestDate);
        etArea = findViewById(R.id.etArea);
        Button btnSave = findViewById(R.id.btnSaveCrop);

        etPlantingDate.setOnClickListener(v -> showDatePicker(etPlantingDate));
        etHarvestDate.setOnClickListener(v -> showDatePicker(etHarvestDate));

        cropId = getIntent().getLongExtra("crop_id", -1);
        if (cropId != -1) {
            setTitle("Edit Crop");
            Crop existingCrop = db.getCrop(cropId);
            if (existingCrop != null) {
                etCropName.setText(existingCrop.getName());
                etPlotName.setText(existingCrop.getPlotName());
                etPlantingDate.setText(existingCrop.getPlantingDate());
                etHarvestDate.setText(existingCrop.getHarvestDate());
                etArea.setText(existingCrop.getArea());
            }
            btnSave.setText("Update Crop");
        } else {
            setTitle("Add Crop");
        }

        btnSave.setOnClickListener(v -> saveCrop());
    }

    private void showDatePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) ->
                        target.setText(String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void saveCrop() {
        String name = etCropName.getText().toString().trim();
        String plot = etPlotName.getText().toString().trim();
        String planting = etPlantingDate.getText().toString().trim();
        String harvest = etHarvestDate.getText().toString().trim();
        String area = etArea.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(plot)
                || TextUtils.isEmpty(planting) || TextUtils.isEmpty(harvest)) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Crop crop = new Crop();
        crop.setName(name);
        crop.setPlotName(plot);
        crop.setPlantingDate(planting);
        crop.setHarvestDate(harvest);
        crop.setArea(area);

        if (cropId != -1) {
            crop.setId(cropId);
            db.updateCrop(crop);
            Toast.makeText(this, "Crop updated", Toast.LENGTH_SHORT).show();
        } else {
            db.addCrop(crop);
            Toast.makeText(this, "Crop added", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}