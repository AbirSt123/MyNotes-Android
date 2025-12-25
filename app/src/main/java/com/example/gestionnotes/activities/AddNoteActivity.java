package com.example.gestionnotes.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.gestionnotes.R;
import com.example.gestionnotes.models.Note;
import com.example.gestionnotes.utils.NoteManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddNoteActivity extends AppCompatActivity {
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private static final String TAG = "AddNoteActivity";

    private EditText etNom, etDescription, etDate;
    private Spinner spinnerPriorite;
    private Button btnSave, btnCancel, btnCamera;
    private ImageView ivPreview;
    private ScrollView scrollView;
    private NoteManager noteManager;
    private String photoPath = null;
    private String currentPhotoPath;
    private boolean isKeyboardOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        noteManager = NoteManager.getInstance();
        initViews();
        setupSpinner();
        setupButtons();
        setCurrentDate();
        setupKeyboardListener();
    }

    private void initViews() {
        etNom = findViewById(R.id.etNom);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        spinnerPriorite = findViewById(R.id.spinnerPriorite);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnCamera = findViewById(R.id.btnCamera);
        ivPreview = findViewById(R.id.ivPreview);
        scrollView = findViewById(R.id.scrollView);
    }

    private void setupKeyboardListener() {
        // Écouter les changements de layout pour détecter le clavier
        scrollView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            private int previousHeightDiff = 0;

            @Override
            public void onGlobalLayout() {
                int heightDiff = scrollView.getRootView().getHeight() - scrollView.getHeight();

                // Si la différence de hauteur change significativement
                if (Math.abs(heightDiff - previousHeightDiff) > 100) {
                    if (heightDiff > 500) { // Clavier ouvert
                        isKeyboardOpen = true;
                        // Faire défiler doucement pour montrer le champ en cours
                        scrollToActiveField();
                    } else { // Clavier fermé
                        isKeyboardOpen = false;
                    }
                    previousHeightDiff = heightDiff;
                }
            }
        });
    }

    private void scrollToActiveField() {
        View focusedView = getCurrentFocus();
        if (focusedView != null) {
            scrollView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    int scrollY = calculateScrollPosition(focusedView);
                    scrollView.smoothScrollTo(0, scrollY);
                }
            }, 200);
        }
    }

    private int calculateScrollPosition(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int viewTop = location[1];
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        // Positionner le champ au milieu de l'écran
        return Math.max(0, viewTop - (screenHeight / 3));
    }

    private void setupSpinner() {
        String[] priorities = {"Basse", "Moyenne", "Haute"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorities
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriorite.setAdapter(adapter);
    }

    private void setCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        etDate.setText(sdf.format(new Date()));
    }

    private void setupButtons() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCamera();
            }
        });

        // Configurer les EditText pour ne pas déclencher le défilement automatique
        setupEditTextFocusListeners();
    }

    private void setupEditTextFocusListeners() {
        View.OnFocusChangeListener focusListener = new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus && isKeyboardOpen) {
                    // Attendre un peu avant de faire défiler
                    scrollView.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            scrollToActiveField();
                        }
                    }, 300);
                }
            }
        };

        etNom.setOnFocusChangeListener(focusListener);
        etDescription.setOnFocusChangeListener(focusListener);
        etDate.setOnFocusChangeListener(focusListener);
    }

    private void openCamera() {
        // Vérifier si la permission est accordée
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
            return;
        }

        // Créer un fichier pour la photo
        File photoFile = null;
        try {
            photoFile = createImageFile();
        } catch (IOException ex) {
            Toast.makeText(this, "Erreur création fichier image", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Erreur création fichier: " + ex.getMessage());
            return;
        }

        if (photoFile == null) {
            Toast.makeText(this, "Impossible de créer le fichier image", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri photoURI = FileProvider.getUriForFile(this,
                getPackageName() + ".fileprovider",
                photoFile);

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);

        List resInfoList = getPackageManager().queryIntentActivities(takePictureIntent, PackageManager.MATCH_DEFAULT_ONLY);
        for (Object resolvedInfo : resInfoList) {
            android.content.pm.ResolveInfo resolveInfo = (android.content.pm.ResolveInfo) resolvedInfo;
            String packageName = resolveInfo.activityInfo.packageName;
            grantUriPermission(packageName, photoURI,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }

        try {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lancement caméra: " + e.getMessage());
            Toast.makeText(this, "Erreur lancement caméra", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir == null) {
            storageDir = getFilesDir();
        }

        if (!storageDir.exists()) {
            if (!storageDir.mkdirs()) {
                throw new IOException("Impossible de créer le répertoire");
            }
        }

        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );

        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            if (currentPhotoPath != null) {
                try {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    BitmapFactory.decodeFile(currentPhotoPath, options);

                    options.inSampleSize = calculateInSampleSize(options, 800, 800);
                    options.inJustDecodeBounds = false;

                    Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath, options);
                    if (bitmap != null) {
                        ivPreview.setImageBitmap(bitmap);
                        ivPreview.setVisibility(View.VISIBLE);

                        photoPath = saveImageToInternalStorage(bitmap);
                        Toast.makeText(this, "Photo prise avec succès", Toast.LENGTH_SHORT).show();

                        // Faire défiler doucement vers la photo
                        scrollView.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                scrollView.smoothScrollTo(0, ivPreview.getTop() - 100);
                            }
                        }, 300);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Erreur traitement photo: " + e.getMessage());
                    Toast.makeText(this, "Erreur traitement photo", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    private String saveImageToInternalStorage(Bitmap bitmap) {
        try {
            File directory = new File(getFilesDir(), "photos");
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    return currentPhotoPath;
                }
            }

            String filename = "photo_" + System.currentTimeMillis() + ".jpg";
            File file = new File(directory, filename);
            FileOutputStream fos = new FileOutputStream(file);

            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, fos);
            fos.flush();
            fos.close();

            return file.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Erreur sauvegarde image: " + e.getMessage());
            return currentPhotoPath;
        }
    }

    private void saveNote() {
        String nom = etNom.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String priorite = spinnerPriorite.getSelectedItem().toString();

        if (nom.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un nom", Toast.LENGTH_SHORT).show();
            etNom.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer une description", Toast.LENGTH_SHORT).show();
            etDescription.requestFocus();
            return;
        }

        Note newNote = new Note(nom, description, date, priorite);
        if (photoPath != null) {
            newNote.setPhotoPath(photoPath);
        }

        noteManager.addNote(newNote);
        Toast.makeText(this, "Note enregistrée avec succès", Toast.LENGTH_SHORT).show();
        finish();
    }
}