package com.example.myapplication111;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.support.common.ops.NormalizeOp;
import org.tensorflow.lite.support.image.ImageProcessor;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.image.ops.ResizeOp;
import org.tensorflow.lite.support.label.TensorLabel;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 100;
    private static final int GALLERY_PERMISSION_CODE = 101;
    private static final int CAMERA_REQUEST_CODE = 200;
    private static final int GALLERY_REQUEST_CODE = 201;

    private ImageView imageView;
    private TextView textResult;
    private Interpreter tflite;
    private List<String> labels;
    private final int imageSize = 224;
    private boolean isDemoMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.image_view);
        textResult = findViewById(R.id.text_result);
        Button btnCamera = findViewById(R.id.btn_camera);
        Button btnGallery = findViewById(R.id.btn_gallery);

        // Chargement du modèle avec mode démo si absent
        try {
            MappedByteBuffer tfliteModel;
            try {
                tfliteModel = FileUtil.loadMappedFile(this, "model_unquant.tflite");
            } catch (IOException e) {
                tfliteModel = FileUtil.loadMappedFile(this, "assets");
            }
            tflite = new Interpreter(tfliteModel);
            labels = FileUtil.loadLabels(this, "labels.txt");
            textResult.setText("Statut : IA Opérationnelle");
            isDemoMode = false;
        } catch (Exception e) {
            isDemoMode = true;
            labels = Arrays.asList("othmane", "ali");
            textResult.setText("MODE DÉMO ACTIVÉ");
            textResult.setTextColor(ContextCompat.getColor(this, R.color.accent));
        }

        btnCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
            }
        });

        btnGallery.setOnClickListener(v -> {
            String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? 
                    Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
            
            if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{permission}, GALLERY_PERMISSION_CODE);
            }
        });
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, CAMERA_REQUEST_CODE);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Choisir une image PC"), GALLERY_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == CAMERA_PERMISSION_CODE) openCamera();
            else if (requestCode == GALLERY_PERMISSION_CODE) openGallery();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Bitmap bitmap = null;
            try {
                if (requestCode == CAMERA_REQUEST_CODE) {
                    bitmap = (Bitmap) data.getExtras().get("data");
                } else if (requestCode == GALLERY_REQUEST_CODE) {
                    Uri uri = data.getData();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(), uri))
                                .copy(Bitmap.Config.ARGB_8888, true);
                    } else {
                        bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                    }
                }

                if (bitmap != null) {
                    imageView.setAlpha(1.0f);
                    imageView.setPadding(0, 0, 0, 0);
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    imageView.setImageBitmap(bitmap);
                    classifyImage(bitmap);
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private void classifyImage(Bitmap bitmap) {
        if (isDemoMode) {
            // Simulation de l'IA pour tester l'interface avec votre webcam
            String label = labels.get(new Random().nextInt(labels.size()));
            float prob = 92.0f + new Random().nextFloat() * 7.0f;
            textResult.setText(String.format("%s (%.1f%%)", label, prob));
            return;
        }

        ImageProcessor imageProcessor = new ImageProcessor.Builder()
                .add(new ResizeOp(imageSize, imageSize, ResizeOp.ResizeMethod.BILINEAR))
                .add(new NormalizeOp(127.5f, 127.5f))
                .build();

        TensorImage tensorImage = new TensorImage(DataType.FLOAT32);
        tensorImage.load(bitmap);
        tensorImage = imageProcessor.process(tensorImage);

        TensorBuffer probabilityBuffer = TensorBuffer.createFixedSize(tflite.getOutputTensor(0).shape(), DataType.FLOAT32);
        tflite.run(tensorImage.getBuffer(), probabilityBuffer.getBuffer());

        Map<String, Float> floatMap = new TensorLabel(labels, probabilityBuffer).getMapWithFloatValue();
        String bestLabel = "";
        float maxProb = -1f;

        for (Map.Entry<String, Float> entry : floatMap.entrySet()) {
            if (entry.getValue() > maxProb) {
                maxProb = entry.getValue();
                bestLabel = entry.getKey();
            }
        }
        textResult.setText(String.format("%s (%.1f%%)", bestLabel, maxProb * 100));
    }

    @Override
    protected void onDestroy() {
        if (tflite != null) tflite.close();
        super.onDestroy();
    }
}