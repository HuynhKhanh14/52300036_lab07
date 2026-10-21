package com.example.a52300036_lab07;

import android.content.ContentValues;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

public class AddContactActivity extends AppCompatActivity {
    private EditText edtFirst, edtLast, edtPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_add_contact);
        setTitle("Add Contact");

        edtFirst = findViewById(R.id.edtFirstName);
        edtLast = findViewById(R.id.edtLastName);
        edtPhone = findViewById(R.id.edtPhone);

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void save() {
        String first = edtFirst.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        if (first.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Nhập tên và SĐT", Toast.LENGTH_SHORT).show();
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put(ContactDatabaseHelper.COL_FIRST, first);
        cv.put(ContactDatabaseHelper.COL_LAST, edtLast.getText().toString().trim());
        cv.put(ContactDatabaseHelper.COL_PHONE, phone);
        getContentResolver().insert(ContactProvider.CONTENT_URI, cv);
        finish();
    }
}