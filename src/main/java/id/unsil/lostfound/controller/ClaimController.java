package id.unsil.lostfound.controller;

import id.unsil.lostfound.dao.ClaimDAO;
import id.unsil.lostfound.dao.NotificationDAO;
import id.unsil.lostfound.model.LaporanBarang;
import id.unsil.lostfound.model.Notifikasi;
import id.unsil.lostfound.model.PengajuanKlaim;
import id.unsil.lostfound.model.Pengguna;
import java.sql.SQLException;
import java.util.List;

public class ClaimController {
    private final ClaimDAO claimDAO=new ClaimDAO();
    private final NotificationDAO notificationDAO=new NotificationDAO();
    private final ReportController reportController=new ReportController();

    public void submitClaim(Pengguna user,int reportId,String evidence) throws SQLException {
        if(user==null)throw new IllegalArgumentException("Sesi pengguna tidak ditemukan.");
        LaporanBarang report=reportController.findById(reportId);
        if(report==null)throw new IllegalArgumentException("Laporan tidak ditemukan.");
        if(!"PENEMUAN".equals(report.getJenisLaporan()))throw new IllegalArgumentException("Klaim hanya dapat diajukan pada laporan barang ditemukan.");
        if(report.getIdPengguna()==user.getIdPengguna())throw new IllegalArgumentException("Anda tidak dapat mengklaim laporan milik sendiri.");
        if(!"AKTIF".equals(report.getStatus()))throw new IllegalArgumentException("Laporan ini tidak lagi tersedia untuk diklaim.");
        if(evidence==null||evidence.isBlank())throw new IllegalArgumentException("Jelaskan bukti kepemilikan terlebih dahulu.");
        claimDAO.createClaim(user.getIdPengguna(),reportId,evidence.trim());
    }
    public List<PengajuanKlaim> claimsFor(Pengguna user) throws SQLException {return claimDAO.findClaims(user.isAdmin()?null:user.getIdPengguna());}
    public void supplementEvidence(Pengguna user,int claimId,String evidence) throws SQLException {
        if(user==null||user.isAdmin()) throw new IllegalArgumentException("Akun pengguna tidak valid untuk melengkapi klaim.");
        claimDAO.supplementEvidence(claimId,user.getIdPengguna(),evidence);
    }
    public void processClaim(Pengguna admin,int claimId,String result,String notes) throws SQLException {
        if(admin==null||!admin.isAdmin())throw new IllegalArgumentException("Hanya admin yang dapat memverifikasi klaim.");
        claimDAO.processClaim(claimId,admin.getIdPengguna(),result,notes);
    }
    public List<Notifikasi> notifications(Pengguna user) throws SQLException {return notificationDAO.findByUser(user.getIdPengguna());}
    public void markRead(Pengguna user,int notificationId) throws SQLException {notificationDAO.markRead(notificationId,user.getIdPengguna());}
    public int unreadCount(Pengguna user) throws SQLException {return notificationDAO.countUnread(user.getIdPengguna());}
}
