package com.example.sensoresat;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_gyroscope extends AppCompatActivity implements SensorEventListener {

    TextView xGyro, yGyro, zGyro, estadoGyro, precisionGyro;
    SensorManager sensorManager;
    Sensor giroscopio;
    Button btnAcelerometro, btnMagnetometro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gyroscope);

        xGyro = findViewById(R.id.xgyro);
        yGyro = findViewById(R.id.ygyro);
        zGyro = findViewById(R.id.zgyro);
        estadoGyro = findViewById(R.id.estadoGyro);
        precisionGyro = findViewById(R.id.precisionGyro);
        btnAcelerometro = findViewById(R.id.btnAcelerometro);
        btnMagnetometro = findViewById(R.id.btnMagnetometro);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        if (giroscopio != null) {
            sensorManager.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene giroscopio", Toast.LENGTH_LONG).show();
        }

        btnAcelerometro.setOnClickListener(v -> {
            startActivity(new Intent(activity_gyroscope.this, MainActivity.class));
        });

        btnMagnetometro.setOnClickListener(v -> {
            startActivity(new Intent(activity_gyroscope.this, activity_magnetometer.class));
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        xGyro.setText(String.format("X: %.2f", x));
        yGyro.setText(String.format("Y: %.2f", y));
        zGyro.setText(String.format("Z: %.2f", z));

        if (Math.abs(x) > 1 || Math.abs(y) > 1 || Math.abs(z) > 1) {
            estadoGyro.setText("¡Rotación rápida detectada!");
        } else {
            estadoGyro.setText("Movimiento estable.");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String texto;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                texto = "Precisión baja: datos poco confiables.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                texto = "Precisión baja: estabiliza el dispositivo.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                texto = "Precisión media: aceptable.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                texto = "Precisión alta: excelente.";
                break;
            default:
                texto = "Sin información de precisión.";
        }
        precisionGyro.setText(texto);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
    }
}