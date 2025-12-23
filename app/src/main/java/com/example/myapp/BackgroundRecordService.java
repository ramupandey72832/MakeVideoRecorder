package com.example.myapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleService;

import com.google.common.util.concurrent.ListenableFuture;

import androidx.camera.core.CameraSelector;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.video.Recorder;
import androidx.camera.video.VideoCapture;

import android.content.Intent;
import android.app.PendingIntent;
import android.content.pm.ServiceInfo;
import androidx.camera.video.Recording;

import java.util.concurrent.ExecutionException;

public class BackgroundRecordService extends LifecycleService {
    private static final String TAG = "BackgroundRecordSvc";
    private static final String CHANNEL_ID = "recorder_channel";
    private PowerManager.WakeLock wakeLock;
    private VideoCapture<Recorder> videoCapture;
    private Recording currentRecording = null;

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        
        createNotificationChannel();
    // Android 14+ requires the FOREGROUND_SERVICE_TYPE_CAMERA flag
        startForeground(1, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA);
        acquireWakeLock();
        // 3. Initialize CameraX
        setupCameraX();

        return START_STICKY;
    }

    private Notification createNotification() {
    Intent notificationIntent = new Intent(this, MainActivity.class);
    PendingIntent pendingIntent = PendingIntent.getActivity(this, 
            0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

    return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recording in Progress")
            .setContentText("The camera is active in the background.")
            .setSmallIcon(R.drawable.ic_camera) // Ensure this icon exists
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build();
}

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel chan = new NotificationChannel(
                CHANNEL_ID,
                "Recorder",
                NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = (NotificationManager) getSystemService(
                Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(chan);
        }
    }

    private void acquireWakeLock() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MakeVideoRecorder:RecordingWakeLock");
            wakeLock.acquire(10 * 60 * 1000L /*10 minutes*/);
        }
    }

    private void setupCameraX() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
            ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                Recorder recorder = new Recorder.Builder().build();
                videoCapture = VideoCapture.withOutput(recorder);
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, videoCapture);
                Log.i(TAG, "VideoCapture bound to service lifecycle");
                startImmediateRecording(recorder);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Failed to get camera provider", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }
    // androidx.camera.video.PendingRecording pendingRecording = null;
    // private void startImmediateRecording(@NonNull Recorder recorder) {
    //     try {
    //         java.io.File file = new java.io.File(getExternalFilesDir(null), "record_" + System.currentTimeMillis() + ".mp4");
    //         androidx.camera.video.FileOutputOptions outputOptions = new androidx.camera.video.FileOutputOptions.Builder(file).build();
    //         currentRecording = recorder.prepareRecording(this, outputOptions);
    //         if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
    //             pendingRecording = pendingRecording.withAudioEnabled();
    //         }
    //         pendingRecording.start(ContextCompat.getMainExecutor(this), videoRecordEvent -> {
    //             if (videoRecordEvent instanceof androidx.camera.video.VideoRecordEvent.Start) {
    //                 Log.i(TAG, "Recording started");
                    
    //             } else if (videoRecordEvent instanceof androidx.camera.video.VideoRecordEvent.Finalize) {
    //                 Log.i(TAG, "Recording finalized");
    //             }
    //         });
    //     } catch (Exception e) {
    //         Log.e(TAG, "Failed to start recording", e);
    //     }
    // }

    private void startImmediateRecording(@NonNull Recorder recorder) {
    try {
        java.io.File file = new java.io.File(getExternalFilesDir(null), "record_" + System.currentTimeMillis() + ".mp4");
        androidx.camera.video.FileOutputOptions outputOptions = new androidx.camera.video.FileOutputOptions.Builder(file).build();

        // 1. Prepare the recording (returns PendingRecording)
        androidx.camera.video.PendingRecording pending = recorder.prepareRecording(this, outputOptions);

        // 2. Enable audio if permission is granted
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            pending = pending.withAudioEnabled();
        }

        // 3. Start the recording (THIS returns the Recording object for your currentRecording variable)
        currentRecording = pending.start(ContextCompat.getMainExecutor(this), videoRecordEvent -> {
            if (videoRecordEvent instanceof androidx.camera.video.VideoRecordEvent.Start) {
                Log.i(TAG, "Recording started");
            } else if (videoRecordEvent instanceof androidx.camera.video.VideoRecordEvent.Finalize) {
                Log.i(TAG, "Recording finalized");
            }
        });

    } catch (Exception e) {
        Log.e(TAG, "Failed to start recording", e);
    }
}

    @Override
    public void onDestroy() {
        try {
            ProcessCameraProvider.getInstance(this).get().unbindAll();
            if (currentRecording != null) {
                currentRecording.stop();
                    currentRecording = null;
            }
        } catch (Exception ignored) {}
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        super.onDestroy();
    }
}
