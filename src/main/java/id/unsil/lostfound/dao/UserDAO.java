package id.unsil.lostfound.dao;

import id.unsil.lostfound.config.DatabaseConnection;
import id.unsil.lostfound.model.Admin;
import id.unsil.lostfound.model.Pengguna;
import java.util.ArrayList;
import java.util.List;
import id.unsil.lostfound.util.PasswordUtil;
import java.sql.*;

public class UserDAO {
    public void register(String nama, String email, char[] password, String telepon) throws SQLException {
        String sql = "INSERT INTO pengguna(nama,email,password_hash,no_telepon,role) VALUES(?,?,?,?, 'PENGGUNA')";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama.trim()); ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, PasswordUtil.hash(password)); ps.setString(4, telepon == null ? "" : telepon.trim());
            ps.executeUpdate();
        }
    }

    public Pengguna login(String email, char[] password) throws SQLException {
        String sql = "SELECT id_pengguna,nama,email,password_hash,no_telepon,role FROM pengguna WHERE email=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password_hash"))) return null;
                if ("ADMIN".equalsIgnoreCase(rs.getString("role"))) {
                    return new Admin(rs.getInt("id_pengguna"), rs.getString("nama"), rs.getString("email"),
                            rs.getString("password_hash"), rs.getString("no_telepon"));
                }
                return new Pengguna(rs.getInt("id_pengguna"), rs.getString("nama"), rs.getString("email"),
                        rs.getString("password_hash"), rs.getString("no_telepon"), rs.getString("role"));
            }
        }
    }


    public List<Pengguna> findAll() throws SQLException {
        String sql = "SELECT id_pengguna,nama,email,no_telepon,role FROM pengguna ORDER BY dibuat_pada DESC";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            List<Pengguna> result=new ArrayList<>();
            while(rs.next()) result.add(new Pengguna(rs.getInt("id_pengguna"),rs.getString("nama"),rs.getString("email"),"",rs.getString("no_telepon"),rs.getString("role")));
            return result;
        }
    }

    public int countUsers() throws SQLException {
        try (Connection c=DatabaseConnection.getConnection(); Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM pengguna")) {
            rs.next(); return rs.getInt(1);
        }
    }
}
