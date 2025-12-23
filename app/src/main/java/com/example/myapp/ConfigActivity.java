package com.example.myapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import android.os.Environment;

public class ConfigActivity extends AppCompatActivity {
    private static final String PREFS = "recorder_prefs";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);

        EditText edtLocation = findViewById(R.id.edt_location);
        Spinner spResolution = findViewById(R.id.sp_resolution);
        Button btnSave = findViewById(R.id.btn_save_config);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.resolutions_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spResolution.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        // --- DEFAULT LOCATION LOGIC ---
        // If "video_location" is empty, use the system Movies directory as default
        String defaultPath = getDefaultLocation();
        // ------------------------------
        
        edtLocation.setText(prefs.getString("video_location", defaultPath));
        String res = prefs.getString("video_resolution", "480p");
        int pos = adapter.getPosition(res);
        if (pos >= 0) spResolution.setSelection(pos);

        btnSave.setOnClickListener((View v) -> {
            prefs.edit()
                    .putString("video_location", edtLocation.getText().toString())
                    .putString("video_resolution", spResolution.getSelectedItem().toString())
                    .apply();
            finish();
        });
    }

    private String getDefaultLocation() {
        File file = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        if (file != null) {
            return file.getAbsolutePath();
        } else {
            return getFilesDir().getAbsolutePath(); // Fallback to internal storage
        }
    }

}
