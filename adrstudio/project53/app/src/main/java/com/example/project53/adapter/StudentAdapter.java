package com.example.project53.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project53.R;
import com.example.project53.model.Student;

import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final Context context;
    private final List<Student> list;

    public StudentAdapter(Context context, List<Student> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student s = list.get(position);

        holder.tvHoTen.setText("Họ tên: " + s.getHoTen());
        holder.tvGioiTinh.setText("Giới tính: " + (s.isGioiTinh() ? "Nam" : "Nữ"));
        holder.tvNgaySinh.setText("Ngày sinh: " + s.getNgaySinh());
        holder.tvChieuCao.setText("Chiều cao: " + s.getChieuCao() + " cm");
        holder.tvCanNang.setText("Cân nặng: " + s.getCanNang() + " kg");
        holder.tvSync.setText("Trạng thái: " + (s.getSynced() == 1 ? "Đã đồng bộ" : "Chưa đồng bộ"));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvHoTen, tvGioiTinh, tvNgaySinh, tvChieuCao, tvCanNang, tvSync;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHoTen = itemView.findViewById(R.id.tvHoTen);
            tvGioiTinh = itemView.findViewById(R.id.tvGioiTinh);
            tvNgaySinh = itemView.findViewById(R.id.tvNgaySinh);
            tvChieuCao = itemView.findViewById(R.id.tvChieuCao);
            tvCanNang = itemView.findViewById(R.id.tvCanNang);
            tvSync = itemView.findViewById(R.id.tvSync);
        }
    }
}