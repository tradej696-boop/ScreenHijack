package com.screenhijack.agent;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQUEST_MEDIA_PROJECTION = 1001;
    private MediaProjectionManager projectionManager;
    private static MediaProjection sMediaProjection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Minimal UI - just buttons for permissions
        setContentView(new android.widget.LinearLayout(this) {{
            setOrientation(android.widget.LinearLayout.VERTICAL);
            setPadding(50, 50, 50, 50);
            setBackgroundColor(0xFF1a1a1a);

            Button btnAccessibility = new Button(getContext());
            btnAccessibility.setText("ENABLE ACCESSIBILITY SERVICE");
            btnAccessibility.setTextColor(0xFF000000);
            btnAccessibility.setBackgroundColor(0xFF00ff00);
            btnAccessibility.setOnClickListener(v -> {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            });
            addView(btnAccessibility);

            Button btnScreenCapture = new Button(getContext());
            btnScreenCapture.setText("ENABLE SCREEN CAPTURE");
            btnScreenCapture.setTextColor(0xFF000000);
            btnScreenCapture.setBackgroundColor(0xFF00ff00);
            btnScreenCapture.setOnClickListener(v -> {
                requestScreenCapture();
            });
            addView(btnScreenCapture);

            Button btnStart = new Button(getContext());
            btnStart.setText("🔥 START SERVICE");
            btnStart.setTextColor(0xFF00ff00);
            btnStart.setBackgroundColor(0xFF000000);
            btnStart.setOnClickListener(v -> {
                startService(new Intent(MainActivity.this, ScreenHijackService.class));
                Toast.makeText(MainActivity.this, "Service Started", Toast.LENGTH_SHORT).show();
            });
            addView(btnStart);
        }});
    }

    private void requestScreenCapture() {
        projectionManager = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_MEDIA_PROJECTION);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_MEDIA_PROJECTION && resultCode == RESULT_OK) {
            sMediaProjection = projectionManager.getMediaProjection(resultCode, data);
            Toast.makeText(this, "Screen capture permission granted!", Toast.LENGTH_SHORT).show();

            // Pass to service
            Intent intent = new Intent(this, ScreenHijackService.class);
            intent.putExtra("media_projection_code", resultCode);
            intent.putExtra("media_projection_data", data);
            startService(intent);
        }
    }

    public static MediaProjection getMediaProjection() {
        return sMediaProjection;
    }
}
