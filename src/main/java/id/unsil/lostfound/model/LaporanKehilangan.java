package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class LaporanKehilangan extends LaporanBarang {
    public LaporanKehilangan(int id, int userId, String nama, String ciri, String kategori, String lokasi,
            String deskripsi, String foto, String status, LocalDateTime tanggal, LocalDateTime kejadian, String pelapor) {
        super(id,userId,"KEHILANGAN",nama,ciri,kategori,lokasi,deskripsi,foto,status,tanggal,kejadian,pelapor);
    }
    @Override public String tampilkanInformasi(){return "Barang hilang: "+getNamaBarang()+" | Lokasi: "+getLokasi();}
}
