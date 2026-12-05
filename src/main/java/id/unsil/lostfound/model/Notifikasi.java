package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class Notifikasi {
    private final int idNotifikasi; private final String isiNotifikasi,status; private final LocalDateTime tanggalNotifikasi;
    public Notifikasi(int id,String isi,LocalDateTime tanggal,String status){idNotifikasi=id;isiNotifikasi=isi;tanggalNotifikasi=tanggal;this.status=status;}
    public int getIdNotifikasi(){return idNotifikasi;} public String getIsiNotifikasi(){return isiNotifikasi;} public LocalDateTime getTanggalNotifikasi(){return tanggalNotifikasi;} public String getStatus(){return status;}
}
