package id.unsil.lostfound.dao;

import id.unsil.lostfound.config.DatabaseConnection;
import java.sql.*;

public class MatchDAO {
    /** Inserts a pair once; returns the match ID, or -1 if that pair already exists. */
    public int insertMatch(int lostId, int foundId, double score) throws SQLException {
        String sql="INSERT IGNORE INTO pencocokan(id_laporan_hilang,id_laporan_ditemukan,tingkat_kecocokan) VALUES(?,?,?)";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,lostId); ps.setInt(2,foundId); ps.setDouble(3,score);
            if(ps.executeUpdate()==0) return -1;
            try(ResultSet rs=ps.getGeneratedKeys()){return rs.next()?rs.getInt(1):-1;}
        }
    }
    public void createNotification(int userId,int matchId,String message) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("INSERT INTO notifikasi(id_pengguna,id_pencocokan,isi_notifikasi) VALUES(?,?,?)")) {
            ps.setInt(1,userId); ps.setInt(2,matchId); ps.setString(3,message); ps.executeUpdate();
        }
    }
}
