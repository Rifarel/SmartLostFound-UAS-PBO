package id.unsil.lostfound.controller;

import id.unsil.lostfound.dao.UserDAO;
import id.unsil.lostfound.model.Pengguna;
import java.sql.SQLException;
import java.util.List;

public class AuthController {
    private final UserDAO userDAO = new UserDAO();
    public Pengguna login(String email,char[] password) throws SQLException {
        if(email==null||email.isBlank()||password==null||password.length==0)throw new IllegalArgumentException("Email dan password wajib diisi.");
        return userDAO.login(email,password);
    }
    public List<Pengguna> allUsers() throws SQLException { return userDAO.findAll(); }

    public void register(String nama,String email,char[] password,String telepon) throws SQLException {
        if(nama==null||nama.isBlank())throw new IllegalArgumentException("Nama wajib diisi.");
        if(email==null||!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))throw new IllegalArgumentException("Format email tidak valid.");
        if(password==null||password.length<8)throw new IllegalArgumentException("Password minimal 8 karakter.");
        userDAO.register(nama,email,password,telepon);
    }
}
