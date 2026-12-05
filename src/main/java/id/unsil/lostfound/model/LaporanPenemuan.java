package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class LaporanPenemuan extends LaporanBarang {
    public LaporanPenemuan(int id, int userId, String nama, String ciri, String kategori, String lokasi,
            String deskripsi, String foto, String status, LocalDateTime tanggal, LocalDateTime kejadian, String pelapor) {
        super(id,userId,"PENEMUAN",nama,ciri,kategori,lokasi,deskripsi,foto,status,tanggal,kejadian,pelapor);
    }
    @Override public String tampilkanInformasi(){return "Barang ditemukan: "+getNamaBarang()+" | Lokasi: "+getLokasi();}
}
