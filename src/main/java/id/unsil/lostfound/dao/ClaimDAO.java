package id.unsil.lostfound.dao;

import id.unsil.lostfound.config.DatabaseConnection;
import id.unsil.lostfound.model.PengajuanKlaim;
import java.sql.*; import java.util.*;

public class ClaimDAO {
    public void createClaim(int userId,int reportId,String evidence) throws SQLException {
        String check="SELECT COUNT(*) FROM pengajuan_klaim WHERE id_pengguna=? AND id_laporan=? AND status IN ('MENUNGGU','BUTUH_BUKTI')";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement(check)){
            ps.setInt(1,userId);ps.setInt(2,reportId);try(ResultSet rs=ps.executeQuery()){rs.next();if(rs.getInt(1)>0)throw new SQLException("Anda sudah memiliki klaim aktif untuk laporan ini.");}
        }
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO pengajuan_klaim(id_pengguna,id_laporan,bukti_kepemilikan) VALUES(?,?,?)")){
            ps.setInt(1,userId);ps.setInt(2,reportId);ps.setString(3,evidence);ps.executeUpdate();
        }
    }

    public List<PengajuanKlaim> findClaims(Integer ownerId) throws SQLException {
        String sql="SELECT c.id_klaim,c.id_pengguna,c.id_laporan,u.nama AS pengaju,b.nama_barang,c.bukti_kepemilikan,c.tanggal_pengajuan,c.status "
                +"FROM pengajuan_klaim c JOIN pengguna u ON c.id_pengguna=u.id_pengguna JOIN laporan l ON c.id_laporan=l.id_laporan "
                +"JOIN barang b ON l.id_barang=b.id_barang "+(ownerId==null?"":"WHERE c.id_pengguna=? ")+"ORDER BY c.tanggal_pengajuan DESC";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            if(ownerId!=null)ps.setInt(1,ownerId);try(ResultSet rs=ps.executeQuery()){List<PengajuanKlaim> out=new ArrayList<>();while(rs.next())out.add(new PengajuanKlaim(rs.getInt("id_klaim"),rs.getInt("id_pengguna"),rs.getInt("id_laporan"),rs.getString("pengaju"),rs.getString("nama_barang"),rs.getString("bukti_kepemilikan"),rs.getTimestamp("tanggal_pengajuan").toLocalDateTime(),rs.getString("status")));return out;}
        }
    }

    public void supplementEvidence(int claimId,int userId,String additionalEvidence) throws SQLException {
        if(additionalEvidence==null||additionalEvidence.isBlank()) throw new SQLException("Bukti tambahan tidak boleh kosong.");
        String sql="UPDATE pengajuan_klaim SET bukti_kepemilikan=CONCAT(bukti_kepemilikan, CONCAT(CHAR(10),'[Bukti tambahan] ',?)), status='MENUNGGU' WHERE id_klaim=? AND id_pengguna=? AND status='BUTUH_BUKTI'";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,additionalEvidence.trim());ps.setInt(2,claimId);ps.setInt(3,userId);
            if(ps.executeUpdate()==0) throw new SQLException("Klaim tidak ditemukan atau tidak sedang menunggu bukti tambahan.");
        }
    }

    public void processClaim(int claimId,int adminId,String result,String notes) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                int reportId, claimantId; String currentStatus;
                try(PreparedStatement find=c.prepareStatement("SELECT id_laporan,id_pengguna,status FROM pengajuan_klaim WHERE id_klaim=? FOR UPDATE")){
                    find.setInt(1,claimId);try(ResultSet rs=find.executeQuery()){if(!rs.next())throw new SQLException("Klaim tidak ditemukan.");reportId=rs.getInt("id_laporan");claimantId=rs.getInt("id_pengguna");currentStatus=rs.getString("status");}
                }
                if(!"MENUNGGU".equals(currentStatus) && !"BUTUH_BUKTI".equals(currentStatus)) {
                    throw new SQLException("Klaim ini sudah diproses dan tidak dapat diverifikasi ulang.");
                }
                String status="DISETUJUI".equals(result)?"DISETUJUI":"DITOLAK";
                if("BUTUH_BUKTI".equals(result))status="BUTUH_BUKTI";
                try(PreparedStatement update=c.prepareStatement("UPDATE pengajuan_klaim SET status=? WHERE id_klaim=?")){
                    update.setString(1,status);update.setInt(2,claimId);update.executeUpdate();
                }
                try(PreparedStatement insert=c.prepareStatement("INSERT INTO verifikasi(id_klaim,id_admin,hasil,keterangan) VALUES(?,?,?,?)")){
                    insert.setInt(1,claimId);insert.setInt(2,adminId);insert.setString(3,result);insert.setString(4,notes==null?"":notes);insert.executeUpdate();
                }
                if("DISETUJUI".equals(result)){
                    try(PreparedStatement updateReport=c.prepareStatement("UPDATE laporan SET status='SELESAI' WHERE id_laporan=?")){
                        updateReport.setInt(1,reportId);updateReport.executeUpdate();
                    }
                }
                if("DISETUJUI".equals(result)) {
                    String findOthers="SELECT id_klaim,id_pengguna FROM pengajuan_klaim WHERE id_laporan=? AND id_klaim<>? AND status IN ('MENUNGGU','BUTUH_BUKTI')";
                    try(PreparedStatement others=c.prepareStatement(findOthers)) {
                        others.setInt(1,reportId);others.setInt(2,claimId);
                        try(ResultSet rs=others.executeQuery()) {
                            while(rs.next()) {
                                int otherClaimId=rs.getInt("id_klaim"), otherUserId=rs.getInt("id_pengguna");
                                try(PreparedStatement rejectOther=c.prepareStatement("UPDATE pengajuan_klaim SET status='DITOLAK' WHERE id_klaim=?")) {
                                    rejectOther.setInt(1,otherClaimId);rejectOther.executeUpdate();
                                }
                                try(PreparedStatement notifyOther=c.prepareStatement("INSERT INTO notifikasi(id_pengguna,id_pencocokan,isi_notifikasi) VALUES(?,NULL,?)")) {
                                    notifyOther.setInt(1,otherUserId);
                                    notifyOther.setString(2,"Pengajuan klaim Anda ditutup karena laporan barang telah diverifikasi sebagai milik pengaju klaim lain.");
                                    notifyOther.executeUpdate();
                                }
                            }
                        }
                    }
                }
                String notificationText = switch(result) {
                    case "DISETUJUI" -> "Klaim kepemilikan Anda telah disetujui. Silakan koordinasikan proses pengambilan barang dengan admin/petugas.";
                    case "DITOLAK" -> "Klaim kepemilikan Anda ditolak. Periksa catatan verifikasi atau hubungi admin untuk informasi lebih lanjut.";
                    default -> "Admin meminta bukti kepemilikan tambahan untuk pengajuan klaim Anda. Silakan lengkapi bukti dan ajukan kembali sesuai arahan admin.";
                };
                try(PreparedStatement notify=c.prepareStatement("INSERT INTO notifikasi(id_pengguna,id_pencocokan,isi_notifikasi) VALUES(?,NULL,?)")){
                    notify.setInt(1,claimantId);notify.setString(2,notificationText);notify.executeUpdate();
                }
                c.commit();
            }catch(SQLException ex){c.rollback();throw ex;}finally{c.setAutoCommit(true);}
        }
    }
}
