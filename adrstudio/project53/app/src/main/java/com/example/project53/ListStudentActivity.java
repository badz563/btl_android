package com.example.project53;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project53.adapter.StudentAdapter;
import com.example.project53.database.SQLiteHelper;
import com.example.project53.model.Student;
import com.example.project53.utils.NetworkUtil;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ListStudentActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvSource;
    Button btnReload;

    ArrayList<Student> studentList;
    StudentAdapter adapter;
    SQLiteHelper db;
    DatabaseReference studentRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_student);

        recyclerView = findViewById(R.id.recyclerView);
        tvSource = findViewById(R.id.tvSource);
        btnReload = findViewById(R.id.btnReload);

        db = new SQLiteHelper(this);
        studentRef = FirebaseDatabase
                .getInstance("https://project53-db931-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference("students");

        studentList = new ArrayList<>();
        adapter = new StudentAdapter(this, studentList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnReload.setOnClickListener(v -> loadData());

        loadData();
    }

    private void loadData() {
        boolean isOnline = NetworkUtil.isNetworkAvailable(this);
        int unsyncedCount = db.countUnsyncedStudents();

        if (isOnline && unsyncedCount == 0) {
            loadFromFirebase();
        } else {
            loadFromSQLite();
            if (!isOnline) {
                Toast.makeText(this, "Đang hiển thị dữ liệu từ SQLite", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Còn dữ liệu chưa đồng bộ, đang hiển thị từ SQLite", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadFromSQLite() {
        List<Student> list = db.getAllStudents();
        studentList.clear();
        studentList.addAll(list);
        adapter.notifyDataSetChanged();
        tvSource.setText("Nguồn dữ liệu: SQLite");
    }

    private void loadFromFirebase() {
        studentRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                studentList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Student s = data.getValue(Student.class);
                    if (s != null) {
                        studentList.add(s);
                    }
                }

                adapter.notifyDataSetChanged();
                tvSource.setText("Nguồn dữ liệu: Firebase");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ListStudentActivity.this,
                        "Lỗi đọc Firebase: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}