package com.example.a52300036_lab07;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int REQ_PERM = 100;
    private ContactAdapter adapter;
    private EditText edtSearch;
    private final List<Contact> data = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_main);
        setTitle("My Contacts");

        RecyclerView rv = findViewById(R.id.rvContacts);
        edtSearch = findViewById(R.id.edtSearch);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(data, this::callContact);
        rv.setAdapter(adapter);

        findViewById(R.id.btnAdd).setOnClickListener(v -> startActivity(new Intent(this, AddContactActivity.class)));

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { loadContacts(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        checkPermission();
    }

    private void checkPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE}, REQ_PERM);
        } else {
            loadContacts("");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERM && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadContacts("");
        }
    }

    @Override
    protected void onResume() { super.onResume(); loadContacts(edtSearch.getText().toString()); }

    private void loadContacts(String keyword) {
        data.clear();
        String selection = null;
        String[] args = null;
        if (keyword != null && !keyword.trim().isEmpty()) {
            selection = "(" + ContactDatabaseHelper.COL_FIRST + " LIKE ? OR " + ContactDatabaseHelper.COL_LAST + " LIKE ? OR " + ContactDatabaseHelper.COL_PHONE + " LIKE ?)";
            String k = "%" + keyword.trim() + "%";
            args = new String[]{k, k, k};
        }
        Cursor c = getContentResolver().query(ContactProvider.CONTENT_URI, null, selection, args, ContactDatabaseHelper.COL_FIRST + " COLLATE NOCASE ASC");
        if (c != null) {
            while (c.moveToNext()) {
                data.add(new Contact(c.getLong(0), c.getString(1), c.getString(2), c.getString(3)));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }

    private void callContact(Contact contact) {
        if (contact.phone == null || contact.phone.isEmpty()) {
            Toast.makeText(this, "Không có số điện thoại", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQ_PERM);
            return;
        }
        startActivity(new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + contact.phone)));
    }
}