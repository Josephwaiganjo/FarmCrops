package com.muranga.farmcrop;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddActivityActivity extends AppCompatActivity {

    private Spinner spinnerType;
    private EditText etDate, etNotes;
    private DatabaseHelper db;
    private long cropId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_activity);

        db = new DatabaseHelper(this);
        cropId = getIntent().getLongExtra("crop_id", -1);

        spinnerType = findViewById(R.id.spinnerActivityType);
        etDate = findViewById(R.id.etActivityDate);
        etNotes = findViewById(R.id.etActivityNotes);
        Button btnSave = findViewById(R.id.btnSaveActivity);

        String[] types = {"Fertilizer Application", "Pesticide Application", "Weeding", "Irrigation", "Other"};
        spinnerType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) ->
                            etDate.setText(String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        btnSave.setOnClickListener(v -> saveActivity());
    }

    private void saveActivity() {
        String date = etDate.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            return;
        }

        FarmActivityLog log = new FarmActivityLog();
        log.setCropId(cropId);
        log.setActivityType(spinnerType.getSelectedItem().toString());
        log.setDate(date);
        log.setNotes(notes);

        db.addActivity(log);
        Toast.makeText(this, "Activity logged", Toast.LENGTH_SHORT).show();
        finish();
    }
}