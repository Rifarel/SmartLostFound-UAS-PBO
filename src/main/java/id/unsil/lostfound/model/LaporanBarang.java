package id.unsil.lostfound.model;

import java.time.LocalDateTime;

/** Shared abstraction for lost-item and found-item reports. */
public abstract class LaporanBarang {
    private final int idLaporan, idPengguna;
    private final String jenisLaporan, namaBarang, ciriCiri, kategori, lokasi, deskripsi, foto, namaPelapor;
    private final LocalDateTime tanggalLaporan, waktuKejadian;
    private String status;

    protected LaporanBarang(int idLaporan, int idPengguna, String jenisLaporan, String namaBarang,
            String ciriCiri, String kategori, String lokasi, String deskripsi, String foto,
            String status, LocalDateTime tanggalLaporan, LocalDateTime waktuKejadian, String namaPelapor) {
        this.idLaporan=idLaporan; this.idPengguna=idPengguna; this.jenisLaporan=jenisLaporan;
        this.namaBarang=namaBarang; this.ciriCiri=ciriCiri; this.kategori=kategori; this.lokasi=lokasi;
        this.deskripsi=deskripsi; this.foto=foto; this.status=status; this.tanggalLaporan=tanggalLaporan;
        this.waktuKejadian=waktuKejadian; this.namaPelapor=namaPelapor;
    }
    public int getIdLaporan(){return idLaporan;} public int getIdPengguna(){return idPengguna;}
    public String getJenisLaporan(){return jenisLaporan;} public String getNamaBarang(){return namaBarang;}
    public String getCiriCiri(){return ciriCiri;} public String getKategori(){return kategori;}
    public String getLokasi(){return lokasi;} public String getDeskripsi(){return deskripsi;}
    public String getFoto(){return foto;} public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;} public LocalDateTime getTanggalLaporan(){return tanggalLaporan;}
    public LocalDateTime getWaktuKejadian(){return waktuKejadian;} public String getNamaPelapor(){return namaPelapor;}
    public abstract String tampilkanInformasi();
}
