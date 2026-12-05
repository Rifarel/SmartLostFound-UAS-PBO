package id.unsil.lostfound.model;

public class Pengguna {
    private final int idPengguna;
    private String nama;
    private String email;
    private final String passwordHash;
    private String noTelepon;
    private final String role;

    public Pengguna(int idPengguna, String nama, String email, String passwordHash, String noTelepon, String role) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
        this.noTelepon = noTelepon;
        this.role = role;
    }
    public int getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }
    public void logout() { /* Session diakhiri oleh aplikasi desktop. */ }
}
