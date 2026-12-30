package akademikpbo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TugasDAO {

    public static class TugasRow {
        public final int id;
        public final int mataKuliahId;
        public final String namaMataKuliah;
        public final String tipe;
        public final String judul;
        public final Date deadline;
        public final String status;
        public final String catatanTim;

        public TugasRow(int id, int mataKuliahId, String namaMataKuliah, String tipe,
                        String judul, Date deadline, String status, String catatanTim) {
            this.id = id;
            this.mataKuliahId = mataKuliahId;
            this.namaMataKuliah = namaMataKuliah;
            this.tipe = tipe;
            this.judul = judul;
            this.deadline = deadline;
            this.status = status;
            this.catatanTim = catatanTim;
        }
    }

    public List<TugasRow> findAllWithMataKuliah() throws SQLException {
        String sql = "SELECT t.id, t.mata_kuliah_id, mk.nama AS nama_mk, t.tipe, t.judul, t.deadline, t.status, t.catatan_tim " +
                     "FROM tugas t JOIN mata_kuliah mk ON t.mata_kuliah_id = mk.id ORDER BY t.deadline ASC, t.id DESC";
        List<TugasRow> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new TugasRow(
                        rs.getInt("id"),
                        rs.getInt("mata_kuliah_id"),
                        rs.getString("nama_mk"),
                        rs.getString("tipe"),
                        rs.getString("judul"),
                        rs.getDate("deadline"),
                        rs.getString("status"),
                        rs.getString("catatan_tim")
                ));
            }
        }
        return list;
    }

    public void insert(int mataKuliahId, String tipe, String judul, Date deadline, String status, String catatanTim) throws SQLException {
        String sql = "INSERT INTO tugas (mata_kuliah_id, tipe, judul, deadline, status, catatan_tim) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mataKuliahId);
            ps.setString(2, tipe);
            ps.setString(3, judul);
            ps.setDate(4, deadline);
            ps.setString(5, status);
            ps.setString(6, catatanTim);
            ps.executeUpdate();
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE tugas SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void update(int id, int mataKuliahId, String tipe, String judul, Date deadline, String status, String catatanTim) throws SQLException {
        String sql = "UPDATE tugas SET mata_kuliah_id = ?, tipe = ?, judul = ?, deadline = ?, status = ?, catatan_tim = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mataKuliahId);
            ps.setString(2, tipe);
            ps.setString(3, judul);
            ps.setDate(4, deadline);
            ps.setString(5, status);
            ps.setString(6, catatanTim);
            ps.setInt(7, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}