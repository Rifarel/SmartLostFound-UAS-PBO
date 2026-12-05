package id.unsil.lostfound.model;
import java.time.LocalDateTime;
public class PengajuanKlaim {
    private final int idKlaim,idPengguna,idLaporan; private final String namaPengaju,namaBarang,buktiKepemilikan,status; private final LocalDateTime tanggalPengajuan;
    public PengajuanKlaim(int id,int userId,int reportId,String pengaju,String barang,String bukti,LocalDateTime tanggal,String status){idKlaim=id;idPengguna=userId;idLaporan=reportId;namaPengaju=pengaju;namaBarang=barang;buktiKepemilikan=bukti;tanggalPengajuan=tanggal;this.status=status;}
    public int getIdKlaim(){return idKlaim;} public int getIdPengguna(){return idPengguna;} public int getIdLaporan(){return idLaporan;}
    public String getNamaPengaju(){return namaPengaju;} public String getNamaBarang(){return namaBarang;} public String getBuktiKepemilikan(){return buktiKepemilikan;}
    public LocalDateTime getTanggalPengajuan(){return tanggalPengajuan;} public String getStatus(){return status;}
}
