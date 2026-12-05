package id.unsil.lostfound.dao;

import id.unsil.lostfound.config.DatabaseConnection;
import id.unsil.lostfound.model.LaporanBarang;
import id.unsil.lostfound.model.LaporanKehilangan;
import id.unsil.lostfound.model.LaporanPenemuan;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    private static final String SELECT_BASE = "SELECT l.id_laporan,l.id_pengguna,l.jenis_laporan,l.tanggal_laporan,"
            + "l.waktu_kejadian,l.deskripsi,l.foto,l.status,b.nama_barang,b.ciri_ciri,k.nama_kategori,"
            + "lo.nama_lokasi,p.nama AS nama_pelapor FROM laporan l "
            + "JOIN barang b ON l.id_barang=b.id_barang JOIN kategori k ON b.id_kategori=k.id_kategori "
            + "JOIN lokasi lo ON l.id_lokasi=lo.id_lokasi JOIN pengguna p ON l.id_pengguna=p.id_pengguna ";

    public int createReport(int ownerId, String type, String name, String category, String characteristics,
            String location, LocalDateTime eventTime, String description, String photo) throws SQLException {
        String categorySql = "INSERT INTO kategori(nama_kategori) VALUES(?) ON DUPLICATE KEY UPDATE id_kategori=LAST_INSERT_ID(id_kategori)";
        String locationSql = "INSERT INTO lokasi(nama_lokasi) VALUES(?) ON DUPLICATE KEY UPDATE id_lokasi=LAST_INSERT_ID(id_lokasi)";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int categoryId;
                try (PreparedStatement ps=c.prepareStatement(categorySql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, category.trim()); ps.executeUpdate();
                    try (ResultSet rs=ps.getGeneratedKeys()) { if (!rs.next()) throw new SQLException("Gagal memperoleh ID kategori."); categoryId=rs.getInt(1); }
                }
                int locationId;
                try (PreparedStatement ps=c.prepareStatement(locationSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, location.trim()); ps.executeUpdate();
                    try (ResultSet rs=ps.getGeneratedKeys()) { if (!rs.next()) throw new SQLException("Gagal memperoleh ID lokasi."); locationId=rs.getInt(1); }
                }
                int itemId;
                try (PreparedStatement ps=c.prepareStatement("INSERT INTO barang(nama_barang,ciri_ciri,id_kategori) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1,name.trim()); ps.setString(2,characteristics.trim()); ps.setInt(3,categoryId); ps.executeUpdate();
                    try (ResultSet rs=ps.getGeneratedKeys()) { if (!rs.next()) throw new SQLException("Gagal menyimpan barang."); itemId=rs.getInt(1); }
                }
                String sql="INSERT INTO laporan(id_pengguna,id_barang,id_lokasi,jenis_laporan,waktu_kejadian,deskripsi,foto) VALUES(?,?,?,?,?,?,?)";
                int reportId;
                try (PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1,ownerId); ps.setInt(2,itemId); ps.setInt(3,locationId); ps.setString(4,type);
                    ps.setTimestamp(5,Timestamp.valueOf(eventTime)); ps.setString(6,description == null ? "" : description);
                    ps.setString(7,photo == null ? "" : photo); ps.executeUpdate();
                    try (ResultSet rs=ps.getGeneratedKeys()) { if (!rs.next()) throw new SQLException("Gagal menyimpan laporan."); reportId=rs.getInt(1); }
                }
                c.commit(); return reportId;
            } catch (SQLException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    public List<LaporanBarang> findReports(String keyword, String type, Integer ownerId) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (b.nama_barang LIKE ? OR b.ciri_ciri LIKE ? OR l.deskripsi LIKE ? OR lo.nama_lokasi LIKE ? OR k.nama_kategori LIKE ?) ");
            String q="%"+keyword.trim()+"%"; for(int i=0;i<5;i++) params.add(q);
        }
        if (type != null && !type.equalsIgnoreCase("SEMUA")) { sql.append("AND l.jenis_laporan=? "); params.add(type); }
        if (ownerId != null) { sql.append("AND l.id_pengguna=? "); params.add(ownerId); }
        sql.append("ORDER BY l.tanggal_laporan DESC LIMIT 500");
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql.toString())) {
            for(int i=0;i<params.size();i++) ps.setObject(i+1,params.get(i));
            try(ResultSet rs=ps.executeQuery()){ List<LaporanBarang> list=new ArrayList<>(); while(rs.next()) list.add(mapReport(rs)); return list; }
        }
    }

    public LaporanBarang findById(int reportId) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(SELECT_BASE+" WHERE l.id_laporan=?")) {
            ps.setInt(1,reportId); try(ResultSet rs=ps.executeQuery()){return rs.next()?mapReport(rs):null;}
        }
    }

    public void updateStatus(int reportId, String status) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("UPDATE laporan SET status=? WHERE id_laporan=?")) {
            ps.setString(1,status); ps.setInt(2,reportId); ps.executeUpdate();
        }
    }

    public int countReports(String type) throws SQLException {
        String sql = "SELECT COUNT(*) FROM laporan" + (type == null ? "" : " WHERE jenis_laporan=?");
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            if(type!=null) ps.setString(1,type); try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getInt(1);}
        }
    }

    public int countReportsByStatus(String status) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM laporan WHERE status=?")) {
            ps.setString(1,status); try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getInt(1);}
        }
    }

    private LaporanBarang mapReport(ResultSet rs) throws SQLException {
        int id=rs.getInt("id_laporan"), uid=rs.getInt("id_pengguna");
        String type=rs.getString("jenis_laporan"), name=rs.getString("nama_barang"), chars=rs.getString("ciri_ciri");
        String category=rs.getString("nama_kategori"), location=rs.getString("nama_lokasi");
        String desc=rs.getString("deskripsi"), photo=rs.getString("foto"), status=rs.getString("status");
        LocalDateTime created=rs.getTimestamp("tanggal_laporan").toLocalDateTime();
        LocalDateTime event=rs.getTimestamp("waktu_kejadian").toLocalDateTime(); String owner=rs.getString("nama_pelapor");
        if("KEHILANGAN".equals(type)) return new LaporanKehilangan(id,uid,name,chars,category,location,desc,photo,status,created,event,owner);
        return new LaporanPenemuan(id,uid,name,chars,category,location,desc,photo,status,created,event,owner);
    }
}
