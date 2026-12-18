package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

/**
 * Pembungkus koneksi JDBC ke database MySQL {@code dbecowarrior}.
 *
 * <p>Satu koneksi aktif dipakai ulang untuk menjalankan query berparameter ({@link PreparedStatement})
 * guna mencegah celah injeksi SQL sekaligus menyederhanakan akses tabel skor.
 */
public class DatabaseConnection {
    private Connection connection = null;
    private PreparedStatement preparedStatement = null;
    private ResultSet resultSet = null;

    /**
     * Membuka koneksi JDBC ke database lokal {@code dbecowarrior}.
     *
     * <p>Kegagalan {@link SQLException} dibungkus menjadi {@link RuntimeException} agar
     * kesalahan koneksi langsung terlihat dan tidak diabaikan secara diam-diam.
     *
     * <p>Kompleksitas Waktu: O(1) di sisi Java (di luar latensi jaringan/handshake database).
     * Kompleksitas Memori: O(1).
     */
    public DatabaseConnection() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/dbecowarrior", "root", "");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Menjalankan query pembacaan data (SELECT) dengan parameter terikat untuk keamanan dari SQL injection.
     *
     * <p>Resource {@link ResultSet} dan {@link PreparedStatement} sebelumnya ditutup terlebih dahulu
     * agar tidak terjadi kebocoran cursor saat query dipanggil berulang pada instance yang sama.
     *
     * <p>Kompleksitas Waktu: O(P) untuk pengikatan parameter di sisi Java, dengan P adalah jumlah {@code params}.
     * Kompleksitas Memori: O(1) di luar data hasil yang di-buffer driver JDBC.
     *
     * @param sql    pernyataan SQL dengan placeholder {@code ?}
     * @param params daftar nilai parameter yang akan diisikan secara berurutan (indeks JDBC mulai dari 1)
     * @throws Exception    jika terjadi kesalahan saat menyiapkan atau mengeksekusi query
     * @throws SQLException jika koneksi database atau pernyataan SQL bermasalah
     */
    public void createQuery(String sql, Object... params) throws Exception, SQLException {
        if (resultSet != null && !resultSet.isClosed()) {
            resultSet.close();
        }
        if (preparedStatement != null && !preparedStatement.isClosed()) {
            preparedStatement.close();
        }
        preparedStatement = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            preparedStatement.setObject(i + 1, params[i]);
        }
        resultSet = preparedStatement.executeQuery();
    }

    /**
     * Menjalankan query manipulasi data (INSERT, UPDATE, DELETE) dengan parameter terikat.
     *
     * <p>Kompleksitas Waktu: O(P) untuk pengikatan parameter di sisi Java, dengan P adalah jumlah {@code params}.
     * Kompleksitas Memori: O(1).
     *
     * @param sql    pernyataan SQL dengan placeholder {@code ?}
     * @param params daftar nilai parameter yang akan diisikan secara berurutan
     * @return jumlah baris tabel yang terpengaruh oleh operasi
     * @throws Exception    jika terjadi kesalahan saat mengeksekusi query
     * @throws SQLException jika terjadi kesalahan JDBC atau SQL
     */
    public int updateQuery(String sql, Object... params) throws Exception, SQLException {
        // try-with-resources memastikan statement lokal segera ditutup begitu eksekusi selesai.
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            return stmt.executeUpdate();
        }
    }

    /**
     * Mengambil {@link ResultSet} dari eksekusi {@link #createQuery(String, Object...)} terakhir.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     *
     * @return objek {@link ResultSet} aktif, atau {@code null} jika belum ada query yang dijalankan
     */
    public ResultSet getResultSet() {
        return this.resultSet;
    }

    /**
     * Menutup seluruh resource database ({@link ResultSet}, {@link PreparedStatement}, dan {@link Connection})
     * secara berurutan dari yang paling dalam ke yang paling luar.
     *
     * <p>Kompleksitas Waktu: O(1). Kompleksitas Memori: O(1).
     */
    public void close() {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
            if (preparedStatement != null) {
                preparedStatement.close();
            }
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
