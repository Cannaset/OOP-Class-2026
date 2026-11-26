import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDAO {

    // READ (menggunakan PreparedStatement & ResultSet)
    public List<Mahasiswa> getAll() throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Mahasiswa(
                    rs.getInt("id"),
                    rs.getString("nim"),
                    rs.getString("nama"),
                    rs.getString("jurusan")
                ));
            }
        }
        return list;
    }

    // CREATE (menggunakan Transaction)
    public void insert(Mahasiswa mhs) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, jurusan) VALUES (?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, mhs.getNim());
                pstmt.setString(2, mhs.getNama());
                pstmt.setString(3, mhs.getJurusan());
                pstmt.executeUpdate();
            }

            conn.commit(); // Simpan permanen jika sukses
        } catch (SQLException e) {
            if (conn != null) conn.rollback(); // Batalkan jika gagal
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // UPDATE (menggunakan Transaction)
    public void update(Mahasiswa mhs) throws SQLException {
        String sql = "UPDATE mahasiswa SET nim = ?, nama = ?, jurusan = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, mhs.getNim());
                pstmt.setString(2, mhs.getNama());
                pstmt.setString(3, mhs.getJurusan());
                pstmt.setInt(4, mhs.getId());
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // DELETE (menggunakan Transaction)
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}