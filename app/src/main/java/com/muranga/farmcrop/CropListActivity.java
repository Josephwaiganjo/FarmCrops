package com.muranga.farmcrop;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CropListActivity extends AppCompatActivity {

    private CropAdapter adapter;
    private DatabaseHelper db;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop_list);

        db = new DatabaseHelper(this);
        RecyclerView recyclerView = findViewById(R.id.recyclerCrops);
        etSearch = findViewById(R.id.etSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CropAdapter(this, crop -> {
            Intent intent = new Intent(CropListActivity.this, CropDetailActivity.class);
            intent.putExtra("crop_id", crop.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadCrops(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCrops(etSearch.getText().toString());
    }

    private void loadCrops(String query) {
        List<Crop> crops = query.trim().isEmpty() ? db.getAllCrops() : db.searchCrops(query.trim());
        adapter.setCrops(crops);
    }
}