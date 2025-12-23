package com.example.myapp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.app.ActivityManager;
import android.content.Context;
import java.io.File;
import android.os.Environment;

public class MainActivity extends AppCompatActivity {
    private ActivityResultLauncher<String[]> requestPermissionsLauncher;
    private Button btnRecord; // Reference globally to change text

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRecord = findViewById(R.id.btn_record);
        Button btnView = findViewById(R.id.btn_view);
        Button btnConfig = findViewById(R.id.btn_config);

        // Update button text immediately on open
        updateButtonStatus();

        requestPermissionsLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                (ActivityResultCallback<java.util.Map<String, Boolean>>) result -> {
                    boolean camera = Boolean.TRUE.equals(result.get(Manifest.permission.CAMERA));
                    boolean audio = Boolean.TRUE.equals(result.get(Manifest.permission.RECORD_AUDIO));
                    boolean notif = true;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notif = Boolean.TRUE.equals(result.get(Manifest.permission.POST_NOTIFICATIONS));
                    }
                    if (camera && audio && notif) {
                        toggleRecording();
                    } else {
                        Toast.makeText(this, "Permissions required", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        btnRecord.setOnClickListener(v -> onRecordClicked());
        btnView.setOnClickListener(v -> onViewClicked());
        btnConfig.setOnClickListener(v -> startActivity(new Intent(this, ConfigActivity.class)));
    }

    private void toggleRecording() {
        if (!isServiceRunning(BackgroundRecordService.class)) {
            startRecordingService();
        } else {
            stopRecordingService();
        }
    }

    private void onRecordClicked() {
        if (!Settings.canDrawOverlays(this)) {
            showOverlayDialog();
            return;
        }
        // 2. Check Service status. If it's already running, stop it immediately.
        // If not, request permissions (which will then start it).
        if (isServiceRunning(BackgroundRecordService.class)) {
            stopRecordingService();
        } else {
            requestRequiredPermissions();
        }

        // requestRequiredPermissions();
    }

    // Checks if the background service is currently active
    private boolean isServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    private void showOverlayDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Draw over other apps")
                .setMessage("This app needs permission to show recording controls over other apps.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void requestRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionsLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.POST_NOTIFICATIONS
            });
        } else {
            requestPermissionsLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
            });
        }
    }


    private void startRecordingService() {
        Intent svc = new Intent(this, BackgroundRecordService.class);
        ContextCompat.startForegroundService(this, svc);
        btnRecord.setText("Stop Recording");
        Toast.makeText(this, "Recording service started", Toast.LENGTH_SHORT).show();
    }

    private void stopRecordingService() {
        Intent svc = new Intent(this, BackgroundRecordService.class);
        stopService(svc);
        btnRecord.setText("Start Record");
        Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show();
    }

    private void onViewClicked() {
        // Simple intent to open file picker for videos folder (user can change in Config)
        Intent intent = new Intent(Intent.ACTION_VIEW);
        startActivity(intent);
    }

    private void updateButtonStatus() {
        if (isServiceRunning(BackgroundRecordService.class)) {
            btnRecord.setText("Stop Recording");
        } else {
            btnRecord.setText("Start Record");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateButtonStatus(); // Handle status if service stopped via notification
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
