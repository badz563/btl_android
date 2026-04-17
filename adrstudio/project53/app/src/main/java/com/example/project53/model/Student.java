package com.example.project53.model;

public class Student {
    private String id;
    private String hoTen;
    private boolean gioiTinh; // true: Nam, false: Nu
    private String ngaySinh;  // yyyy-MM-dd
    private int chieuCao;
    private float canNang;
    private int synced; // 0: chua dong bo, 1: da dong bo

    public Student() {
    }

    public Student(String id, String hoTen, boolean gioiTinh, String ngaySinh,
                   int chieuCao, float canNang, int synced) {
        this.id = id;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
        this.chieuCao = chieuCao;
        this.canNang = canNang;
        this.synced = synced;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public boolean isGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(boolean gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public int getChieuCao() {
        return chieuCao;
    }

    public void setChieuCao(int chieuCao) {
        this.chieuCao = chieuCao;
    }

    public float getCanNang() {
        return canNang;
    }

    public void setCanNang(float canNang) {
        this.canNang = canNang;
    }

    public int getSynced() {
        return synced;
    }

    public void setSynced(int synced) {
        this.synced = synced;
    }
}