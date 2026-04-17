package com.example.project53;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project53.database.SQLiteHelper;
import com.example.project53.model.Student;
import com.example.project53.utils.NetworkUtil;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class AddStudentActivity extends AppCompatActivity {

    EditText edtHoTen, edtNgaySinh, edtChieuCao, edtCanNang;
    Spinner spGender;
    Button btnSave, btnViewList;

    SQLiteHelper db;
    DatabaseReference studentRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtNgaySinh = findViewById(R.id.edtNgaySinh);
        edtChieuCao = findViewById(R.id.edtChieuCao);
        edtCanNang = findViewById(R.id.edtCanNang);
        spGender = findViewById(R.id.spGender);
        btnSave = findViewById(R.id.btnSave);
        btnViewList = findViewById(R.id.btnViewList);

        db = new SQLiteHelper(this);
        studentRef = FirebaseDatabase
                .getInstance("https://project53-db931-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("students");
        setupGenderSpinner();
        setupDatePicker();

        btnSave.setOnClickListener(v -> saveStudent());
        btnViewList.setOnClickListener(v ->
                startActivity(new Intent(AddStudentActivity.this, ListStudentActivity.class)));
    }

    private void setupGenderSpinner() {
        String[] genderItems = {"Nam", "Nữ"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                genderItems
        );
        spGender.setAdapter(adapter);
    }

    private void setupDatePicker() {
        edtNgaySinh.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddStudentActivity.this,
                    (view, y, m, d) -> {
                        String date = y + "-" + String.format("%02d", (m + 1)) + "-" + String.format("%02d", d);
                        edtNgaySinh.setText(date);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void saveStudent() {
        String hoTen = edtHoTen.getText().toString().trim();
        String ngaySinh = edtNgaySinh.getText().toString().trim();
        String chieuCaoStr = edtChieuCao.getText().toString().trim();
        String canNangStr = edtCanNang.getText().toString().trim();

        if (hoTen.isEmpty() || ngaySinh.isEmpty() || chieuCaoStr.isEmpty() || canNangStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        int chieuCao;
        float canNang;

        try {
            chieuCao = Integer.parseInt(chieuCaoStr);
            canNang = Float.parseFloat(canNangStr);
        } catch (Exception e) {
            Toast.makeText(this, "Chiều cao hoặc cân nặng không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean gioiTinh = spGender.getSelectedItemPosition() == 0;
        String id = UUID.randomUUID().toString();

        Student student = new Student(id, hoTen, gioiTinh, ngaySinh, chieuCao, canNang, 0);

        if (!NetworkUtil.isNetworkAvailable(this)) {
            db.insertStudent(student);

            Toast.makeText(this, "Không có mạng, đã lưu vào SQLite", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, ListStudentActivity.class));
            finish();

            return;
        }

        db.insertStudent(student);
        syncAllUnsyncedToFirebase();
    }

    private void syncAllUnsyncedToFirebase() {
        List<Student> unsyncedList = db.getUnsyncedStudents();

        if (unsyncedList.isEmpty()) {
            startActivity(new Intent(this, ListStudentActivity.class));
            finish();
            return;
        }

        for (Student s : unsyncedList) {

            s.setSynced(1);

            studentRef.child(s.getId()).setValue(s)
                    .addOnSuccessListener(unused -> {
                        db.markAsSynced(s.getId());
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
        startActivity(new Intent(this, ListStudentActivity.class));
        finish();
    }

    private void clearForm() {
        edtHoTen.setText("");
        edtNgaySinh.setText("");
        edtChieuCao.setText("");
        edtCanNang.setText("");
        spGender.setSelection(0);
    }
}