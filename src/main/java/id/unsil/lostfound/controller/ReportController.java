package id.unsil.lostfound.controller;

import id.unsil.lostfound.dao.MatchDAO;
import id.unsil.lostfound.dao.ReportDAO;
import id.unsil.lostfound.model.LaporanBarang;
import id.unsil.lostfound.model.Pengguna;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class ReportController {
    private final ReportDAO reportDAO = new ReportDAO();
    private final MatchDAO matchDAO = new MatchDAO();

    public int createReport(Pengguna owner,String type,String name,String category,String characteristics,
            String location,LocalDateTime eventTime,String description,String photo) throws SQLException {
        if(owner==null)throw new IllegalArgumentException("Sesi pengguna tidak ditemukan.");
        if(!"KEHILANGAN".equals(type)&&!"PENEMUAN".equals(type))throw new IllegalArgumentException("Jenis laporan tidak valid.");
        if(blank(name)||blank(category)||blank(characteristics)||blank(location)||eventTime==null)
            throw new IllegalArgumentException("Nama barang, kategori, ciri-ciri, lokasi, dan waktu kejadian wajib diisi.");
        int id=reportDAO.createReport(owner.getIdPengguna(),type,name,category,characteristics,location,eventTime,description,photo);
        runMatching(reportDAO.findById(id));
        return id;
    }

    public List<LaporanBarang> search(String keyword,String type) throws SQLException {return reportDAO.findReports(keyword,type,null);}
    public List<LaporanBarang> myReports(int userId) throws SQLException {return reportDAO.findReports(null,"SEMUA",userId);}
    public LaporanBarang findById(int id) throws SQLException {return reportDAO.findById(id);}
    public void updateStatus(int reportId,String status) throws SQLException {
        if(!List.of("AKTIF","DALAM_PROSES","SELESAI","DIBATALKAN").contains(status))throw new IllegalArgumentException("Status tidak dikenal.");
        reportDAO.updateStatus(reportId,status);
    }
    public int countAll() throws SQLException{return reportDAO.countReports(null);}
    public int countLost() throws SQLException{return reportDAO.countReports("KEHILANGAN");}
    public int countFound() throws SQLException{return reportDAO.countReports("PENEMUAN");}
    public int countActive() throws SQLException{return reportDAO.countReportsByStatus("AKTIF");}

    private void runMatching(LaporanBarang source) throws SQLException {
        if(source==null)return;
        String opposite="KEHILANGAN".equals(source.getJenisLaporan())?"PENEMUAN":"KEHILANGAN";
        List<LaporanBarang> candidates=reportDAO.findReports(null,opposite,null);
        for(LaporanBarang candidate:candidates){
            if(candidate.getIdLaporan()==source.getIdLaporan() || candidate.getIdPengguna()==source.getIdPengguna())continue;
            if(!"AKTIF".equals(candidate.getStatus()))continue;
            double score=calculateMatchScore(source,candidate);
            if(score>=48.0){
                LaporanBarang lost="KEHILANGAN".equals(source.getJenisLaporan())?source:candidate;
                LaporanBarang found="PENEMUAN".equals(source.getJenisLaporan())?source:candidate;
                int matchId=matchDAO.insertMatch(lost.getIdLaporan(),found.getIdLaporan(),score);
                if(matchId>0){
                    String message=String.format(Locale.ROOT,"Kemungkinan kecocokan %.0f%%: %s (laporan #%d) dengan laporan #%d. Periksa detail dan ajukan klaim jika barang tersebut milik Anda.",score,source.getNamaBarang(),source.getIdLaporan(),candidate.getIdLaporan());
                    matchDAO.createNotification(lost.getIdPengguna(),matchId,message);
                    if(found.getIdPengguna()!=lost.getIdPengguna())matchDAO.createNotification(found.getIdPengguna(),matchId,message);
                }
            }
        }
    }

    /** Weighted heuristic: category 25, name 25, characteristics 25, location 15, time 10. */
    private double calculateMatchScore(LaporanBarang a,LaporanBarang b){
        double category=a.getKategori().equalsIgnoreCase(b.getKategori())?25:0;
        double name=tokenSimilarity(a.getNamaBarang(),b.getNamaBarang())*25;
        String featuresA=a.getCiriCiri()+" "+a.getDeskripsi();
        String featuresB=b.getCiriCiri()+" "+b.getDeskripsi();
        double characteristics=tokenSimilarity(featuresA,featuresB)*25;
        double location=tokenSimilarity(a.getLokasi(),b.getLokasi())*15;
        long days=Math.abs(Duration.between(a.getWaktuKejadian(),b.getWaktuKejadian()).toDays());
        double time=days<=1?10:days<=3?8:days<=7?6:days<=30?3:0;
        return Math.min(100,category+name+characteristics+location+time);
    }
    private double tokenSimilarity(String left,String right){
        Set<String> a=tokens(left),b=tokens(right); if(a.isEmpty()||b.isEmpty())return 0;
        Set<String> intersection=new HashSet<>(a);intersection.retainAll(b);
        Set<String> union=new HashSet<>(a);union.addAll(b);
        return (double)intersection.size()/union.size();
    }
    private Set<String> tokens(String value){
        Set<String> result=new HashSet<>(); if(value==null)return result;
        for(String t:value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]"," ").split("\\s+"))if(t.length()>1)result.add(t);
        return result;
    }
    private boolean blank(String s){return s==null||s.isBlank();}
}
