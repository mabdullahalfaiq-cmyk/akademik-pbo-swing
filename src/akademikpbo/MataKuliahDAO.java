package akademikpbo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MataKuliahDAO {

    public List<MataKuliah> findAll() throws SQLException {
        String sql = "SELECT id, kode, nama, sks, semester, nilai_angka, target_huruf FROM mata_kuliah ORDER BY semester, kode";
        List<MataKuliah> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                double val = rs.getDouble("nilai_angka");
                Double nilai = rs.wasNull() ? null : val;
                list.add(new MataKuliah(
                        rs.getInt("id"),
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getInt("sks"),
                        rs.getInt("semester"),
                        nilai,
                        rs.getString("target_huruf")
                ));
            }
        }
        return list;
    }

    public void insert(MataKuliah mk) throws SQLException {
        String sql = "INSERT INTO mata_kuliah (kode, nama, sks, semester, nilai_angka, target_huruf) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mk.getKode());
            ps.setString(2, mk.getNama());
            ps.setInt(3, mk.getSks());
            ps.setInt(4, mk.getSemester());
            if (mk.getNilaiAngka() == null) {
                ps.setNull(5, Types.DECIMAL);
            } else {
                ps.setDouble(5, mk.getNilaiAngka());
            }
            ps.setString(6, mk.getTargetHuruf());
            ps.executeUpdate();
        }
    }

    public void update(MataKuliah mk) throws SQLException {
        String sql = "UPDATE mata_kuliah SET kode = ?, nama = ?, sks = ?, semester = ?, nilai_angka = ?, target_huruf = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mk.getKode());
            ps.setString(2, mk.getNama());
            ps.setInt(3, mk.getSks());
            ps.setInt(4, mk.getSemester());
            if (mk.getNilaiAngka() == null) {
                ps.setNull(5, Types.DECIMAL);
            } else {
                ps.setDouble(5, mk.getNilaiAngka());
            }
            ps.setString(6, mk.getTargetHuruf());
            ps.setInt(7, mk.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM mata_kuliah WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}