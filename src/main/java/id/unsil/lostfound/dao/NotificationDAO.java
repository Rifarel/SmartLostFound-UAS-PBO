package id.unsil.lostfound.dao;
import id.unsil.lostfound.config.DatabaseConnection;
import id.unsil.lostfound.model.Notifikasi;
import java.sql.*; import java.time.LocalDateTime; import java.util.*;
public class NotificationDAO {
    public List<Notifikasi> findByUser(int userId) throws SQLException {
        String sql="SELECT id_notifikasi,isi_notifikasi,tanggal_notifikasi,status FROM notifikasi WHERE id_pengguna=? ORDER BY tanggal_notifikasi DESC";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,userId);try(ResultSet rs=ps.executeQuery()){List<Notifikasi> out=new ArrayList<>();while(rs.next())out.add(new Notifikasi(rs.getInt(1),rs.getString(2),rs.getTimestamp(3).toLocalDateTime(),rs.getString(4)));return out;}
        }
    }
    public void markRead(int notificationId,int userId) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE notifikasi SET status='DIBACA' WHERE id_notifikasi=? AND id_pengguna=?")){
            ps.setInt(1,notificationId);ps.setInt(2,userId);ps.executeUpdate();
        }
    }
    public int countUnread(int userId) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM notifikasi WHERE id_pengguna=? AND status='BELUM_DIBACA'")){
            ps.setInt(1,userId);try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getInt(1);}
        }
    }
}
