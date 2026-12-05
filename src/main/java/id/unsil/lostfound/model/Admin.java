package id.unsil.lostfound.model;

/** Admin is a specialized Pengguna with administrative privileges. */
public class Admin extends Pengguna {
    public Admin(int id, String nama, String email, String passwordHash, String noTelepon) {
        super(id, nama, email, passwordHash, noTelepon, "ADMIN");
    }
    public boolean dapatMemverifikasiKlaim() { return true; }
    public boolean dapatMengelolaLaporan() { return true; }
}
