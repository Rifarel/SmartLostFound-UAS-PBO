package id.unsil.lostfound.model;
public class Lokasi {
    private final int idLokasi; private final String namaLokasi; private final String keterangan;
    public Lokasi(int idLokasi, String namaLokasi, String keterangan){this.idLokasi=idLokasi;this.namaLokasi=namaLokasi;this.keterangan=keterangan;}
    public int getIdLokasi(){return idLokasi;} public String getNamaLokasi(){return namaLokasi;} public String getKeterangan(){return keterangan;}
}
