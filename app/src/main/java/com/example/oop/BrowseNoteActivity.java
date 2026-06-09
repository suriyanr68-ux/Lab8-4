package com.example.oop;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class BrowseNoteActivity extends AppCompatActivity {
    private EditText etSearchQuery;
    private Button btnSearch, btnBack;
    private ProgressBar searchProgressBar;
    private TextView tvSearchResult;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_note);

        // เชื่อมต่อ View จาก XML
        etSearchQuery = findViewById(R.id.etSearchQuery);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);
        searchProgressBar = findViewById(R.id.searchProgressBar);
        tvSearchResult = findViewById(R.id.tvSearchResult);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> performSearch());
        }
    }

    private void performSearch() {
        String query = etSearchQuery.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อความเพื่อค้นหา", Toast.LENGTH_SHORT).show();
            return;
        }

        // แสดง ProgressBar และล้างค่าผลลัพธ์เดิม
        if (searchProgressBar != null) searchProgressBar.setVisibility(View.VISIBLE);
        if (tvSearchResult != null) tvSearchResult.setText("");

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // ค้นหาจาก Database (ตัวอย่างการค้นหาเบื้องต้น)
                List<NoteEntity> entities = AppDatabase.getInstance(this).noteDao().getAll();
                List<Note> results = new ArrayList<>();
                
                for (NoteEntity e : entities) {
                    Note note = NoteMapper.fromEntity(e);
                    if (note != null && note.display().toLowerCase().contains(query.toLowerCase())) {
                        results.add(note);
                    }
                }

                // อัปเดต UI บน Main Thread
                runOnUiThread(() -> {
                    if (searchProgressBar != null) searchProgressBar.setVisibility(View.GONE);
                    
                    if (results.isEmpty()) {
                        // ถ้าไม่พบข้อมูล ให้แสดงข้อความตามที่ผู้ใช้ต้องการ
                        if (tvSearchResult != null) {
                            tvSearchResult.setText("ไม่พบข้อมูล");
                            tvSearchResult.setTextColor(android.graphics.Color.RED);
                        }
                    } else {
                        StringBuilder sb = new StringBuilder();
                        sb.append("พบรายการดังนี้:\n\n");
                        for (Note n : results) {
                            sb.append(n.display()).append("\n------------------\n");
                        }
                        if (tvSearchResult != null) {
                            tvSearchResult.setText(sb.toString());
                            tvSearchResult.setTextColor(android.graphics.Color.BLACK);
                        }
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (searchProgressBar != null) searchProgressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "เกิดข้อผิดพลาด: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
