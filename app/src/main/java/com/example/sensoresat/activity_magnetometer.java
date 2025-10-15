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

public class activity_magnetometer extends AppCompatActivity implements SensorEventListener {

    TextView xMag, yMag, zMag, estadoMag, precisionMag;
    SensorManager sensorManager;
    Sensor magnetometro;
    Button btnAcelerometro, btnGiroscopio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magnetometer);

        xMag = findViewById(R.id.xmag);
        yMag = findViewById(R.id.ymag);
        zMag = findViewById(R.id.zmag);
        estadoMag = findViewById(R.id.estadoMag);
        precisionMag = findViewById(R.id.precisionMag);
        btnAcelerometro = findViewById(R.id.btnAcelerometro);
        btnGiroscopio = findViewById(R.id.btnGiroscopio);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        magnetometro = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        if (magnetometro != null) {
            sensorManager.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(this, "Tu dispositivo no tiene magnetómetro", Toast.LENGTH_LONG).show();
        }

        btnAcelerometro.setOnClickListener(v -> {
            startActivity(new Intent(activity_magnetometer.this, MainActivity.class));
        });

        btnGiroscopio.setOnClickListener(v -> {
            startActivity(new Intent(activity_magnetometer.this, activity_gyroscope.class));
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        xMag.setText(String.format("X: %.2f µT", x));
        yMag.setText(String.format("Y: %.2f µT", y));
        zMag.setText(String.format("Z: %.2f µT", z));

        float fuerza = (float) Math.sqrt(x * x + y * y + z * z);

        if (fuerza > 60) {
            estadoMag.setText("Campo magnético fuerte detectado");
        } else if (fuerza < 30) {
            estadoMag.setText("Campo débil o estable");
        } else {
            estadoMag.setText("Campo magnético moderado");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String texto;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_UNRELIABLE:
                texto = "Precisión baja: recalibra el sensor.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                texto = "Precisión baja: gira el teléfono en 8.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                texto = "Precisión media: aceptable.";
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                texto = "Precisión alta: calibrado correctamente.";
                break;
            default:
                texto = "Sin información de precisión.";
        }
        precisionMag.setText(texto);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_NORMAL);
    }
}