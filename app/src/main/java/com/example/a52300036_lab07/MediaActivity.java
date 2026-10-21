package com.example.a52300036_lab07;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MediaActivity extends AppCompatActivity implements MediaAdapter.Listener {
    private static final int REQ_PERM = 200;
    private MediaAdapter adapter;
    private final List<MediaItem> data = new ArrayList<>();
    private TextView tvCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_media);
        setTitle("Media Manager");

        RecyclerView rv = findViewById(R.id.rvMedia);
        tvCount = findViewById(R.id.tvCount);
        Button btnDelete = findViewById(R.id.btnDelete);

        rv.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new MediaAdapter(data, this);
        rv.setAdapter(adapter);

        btnDelete.setOnClickListener(v -> deleteSelected());
        checkPermission();
    }

    private void checkPermission() {
        String[] perms = Build.VERSION.SDK_INT >= 33 ?
                new String[]{Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO} :
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};

        boolean need = false;
        for (String p : perms)
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) need = true;

        if (need) ActivityCompat.requestPermissions(this, perms, REQ_PERM);
        else loadMedia();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERM) loadMedia();
    }

    private void loadMedia() {
        data.clear();
        data.addAll(queryMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, false));
        data.addAll(queryMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true));
        Collections.sort(data, (a, b) -> Long.compare(b.dateModified, a.dateModified));
        adapter.notifyDataSetChanged();
        tvCount.setText("Tổng: " + data.size());
    }

    private List<MediaItem> queryMedia(Uri collection, boolean isVideo) {
        List<MediaItem> list = new ArrayList<>();
        String[] projection = { MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MediaColumns.DATE_MODIFIED };
        Cursor c = getContentResolver().query(collection, projection, null, null, MediaStore.MediaColumns.DATE_MODIFIED + " DESC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(0);
                list.add(new MediaItem(id, Uri.withAppendedPath(collection, String.valueOf(id)), c.getString(1), c.getLong(2), isVideo));
            }
            c.close();
        }
        return list;
    }

    private void deleteSelected() {
        if (adapter.getSelected().isEmpty()) {
            Toast.makeText(this, "Chưa chọn media nào", Toast.LENGTH_SHORT).show();
            return;
        }
        int deleted = 0;
        for (MediaItem item : data) {
            if (adapter.getSelected().contains(item.id)) {
                try {
                    if (getContentResolver().delete(item.uri, null, null) > 0) deleted++;
                } catch (SecurityException e) {
                    Toast.makeText(this, "Không thể xoá: " + item.name, Toast.LENGTH_SHORT).show();
                }
            }
        }
        Toast.makeText(this, "Đã xoá " + deleted + " mục", Toast.LENGTH_SHORT).show();
        adapter.clearSelection();
        loadMedia();
    }

    @Override
    public void onSelectionChanged(int count) {
        tvCount.setText("Đã chọn: " + count + "/" + data.size());
    }
}