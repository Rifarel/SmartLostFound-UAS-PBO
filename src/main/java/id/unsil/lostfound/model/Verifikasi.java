package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class Verifikasi {
    private final int idVerifikasi,idKlaim,idAdmin; private final String hasil,keterangan; private final LocalDateTime tanggalVerifikasi;
    public Verifikasi(int id,int klaim,int admin,String hasil,String keterangan,LocalDateTime tanggal){idVerifikasi=id;idKlaim=klaim;idAdmin=admin;this.hasil=hasil;this.keterangan=keterangan;tanggalVerifikasi=tanggal;}
    public int getIdVerifikasi(){return idVerifikasi;} public int getIdKlaim(){return idKlaim;} public int getIdAdmin(){return idAdmin;} public String getHasil(){return hasil;} public String getKeterangan(){return keterangan;} public LocalDateTime getTanggalVerifikasi(){return tanggalVerifikasi;}
}
