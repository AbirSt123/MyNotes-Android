package com.example.gestionnotes.activities;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import android.widget.BaseAdapter;
import android.content.Context;
import android.view.ViewGroup;
import android.view.LayoutInflater;

import com.example.gestionnotes.R;
import com.example.gestionnotes.models.Note;
import com.example.gestionnotes.utils.NoteManager;

public class GalleryActivity extends AppCompatActivity {
    private GridView gridView;
    private TextView tvNoPhotos;
    private Button btnRetour;
    private NoteManager noteManager;
    private List<String> photoPaths;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        noteManager = NoteManager.getInstance();
        initViews();
        loadPhotos();
        setupButton();
    }

    private void initViews() {
        gridView = findViewById(R.id.gridViewPhotos);
        tvNoPhotos = findViewById(R.id.tvNoPhotos);
        btnRetour = findViewById(R.id.btnRetourGallery);
    }

    private void loadPhotos() {
        photoPaths = new ArrayList<>();

        for (Note note : noteManager.getNotes()) {
            if (note.getPhotoPath() != null) {
                photoPaths.add(note.getPhotoPath());
            }
        }

        if (photoPaths.isEmpty()) {
            tvNoPhotos.setVisibility(View.VISIBLE);
            gridView.setVisibility(View.GONE);
        } else {
            tvNoPhotos.setVisibility(View.GONE);
            gridView.setVisibility(View.VISIBLE);
            PhotoAdapter adapter = new PhotoAdapter(this, photoPaths);
            gridView.setAdapter(adapter);
        }
    }

    private void setupButton() {
        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private class PhotoAdapter extends BaseAdapter {
        private Context context;
        private List<String> paths;
        private LayoutInflater inflater;

        public PhotoAdapter(Context context, List<String> paths) {
            this.context = context;
            this.paths = paths;
            this.inflater = LayoutInflater.from(context);
        }

        @Override
        public int getCount() {
            return paths.size();
        }

        @Override
        public Object getItem(int position) {
            return paths.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.item_photo, parent, false);
            }

            ImageView imageView = convertView.findViewById(R.id.ivGalleryPhoto);
            String photoPath = paths.get(position);
            imageView.setImageBitmap(BitmapFactory.decodeFile(photoPath));

            return convertView;
        }
    }
}
