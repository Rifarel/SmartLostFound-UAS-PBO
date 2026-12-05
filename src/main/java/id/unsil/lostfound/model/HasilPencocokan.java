package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class HasilPencocokan {
    private final int idPencocokan, idLaporanHilang, idLaporanDitemukan; private final double tingkatKecocokan; private final LocalDateTime tanggalPencocokan;
    public HasilPencocokan(int id,int hilang,int ditemukan,double skor,LocalDateTime tanggal){idPencocokan=id;idLaporanHilang=hilang;idLaporanDitemukan=ditemukan;tingkatKecocokan=skor;tanggalPencocokan=tanggal;}
    public int getIdPencocokan(){return idPencocokan;} public int getIdLaporanHilang(){return idLaporanHilang;} public int getIdLaporanDitemukan(){return idLaporanDitemukan;}
    public double getTingkatKecocokan(){return tingkatKecocokan;} public LocalDateTime getTanggalPencocokan(){return tanggalPencocokan;}
}
