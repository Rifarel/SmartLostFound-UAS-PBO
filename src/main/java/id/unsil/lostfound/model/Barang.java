package id.unsil.lostfound.model;
public class Barang {
    private final int idBarang; private String namaBarang; private String ciriCiri; private final int idKategori;
    public Barang(int idBarang, String namaBarang, String ciriCiri, int idKategori){this.idBarang=idBarang;this.namaBarang=namaBarang;this.ciriCiri=ciriCiri;this.idKategori=idKategori;}
    public int getIdBarang(){return idBarang;} public String getNamaBarang(){return namaBarang;} public void setNamaBarang(String v){namaBarang=v;}
    public String getCiriCiri(){return ciriCiri;} public void setCiriCiri(String v){ciriCiri=v;} public int getIdKategori(){return idKategori;}
}
