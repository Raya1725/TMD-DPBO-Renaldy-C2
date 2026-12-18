package model;

import java.util.ArrayList;

/**
 * Kelas akses data (DAO) untuk operasi CRUD pada tabel {@code tachievement} di database.
 *
 * <p>Mewarisi {@link DatabaseConnection} sehingga seluruh query dijalankan melalui
 * {@link java.sql.PreparedStatement} berparameter pada koneksi yang sama.
 */
public class TabelTachievement extends DatabaseConnection {

    /**
     * Mengambil seluruh baris skor dari tabel {@code tachievement} yang diurutkan
     * dari nilai {@code achievement} tertinggi ke terendah untuk ditampilkan di leaderboard.
     *
     * <p>Kompleksitas Waktu: O(N) di sisi Java, dengan N adalah jumlah baris yang dikembalikan database.
     * Kompleksitas Memori: O(N) untuk menampung daftar {@link Tachievement}.
     *
     * @return daftar seluruh data skor pemain dalam urutan menurun berdasarkan achievement
     * @throws Exception jika terjadi kesalahan eksekusi query atau pembacaan {@link java.sql.ResultSet}
     */
    public ArrayList<Tachievement> getAllData() throws Exception {
        ArrayList<Tachievement> data = new ArrayList<Tachievement>();
        // Urutkan langsung di query SQL agar peringkat teratas selalu muncul di baris pertama tabel.
        String query = "SELECT * FROM tachievement ORDER BY achievement DESC";
        createQuery(query);
        while (getResultSet().next()) {
            Tachievement baru = new Tachievement(getResultSet().getString("username"), getResultSet().getInt("destroyer"), getResultSet().getInt("fire"), getResultSet().getInt("achievement"));
            data.add(baru);
        }
        return data;
    }

    /**
     * Mencari satu data skor berdasarkan {@code username}.
     *
     * <p>Kompleksitas Waktu: O(1) di sisi Java (di luar waktu eksekusi pencarian di database).
     * Kompleksitas Memori: O(1).
     *
     * @param username nama pemain yang ingin dicari
     * @return objek {@link Tachievement} jika ditemukan, atau {@code null} jika belum terdaftar
     * @throws Exception jika terjadi kesalahan eksekusi query atau pembacaan {@link java.sql.ResultSet}
     */
    public Tachievement getDataByUsername(String username) throws Exception {
        String query = "SELECT * FROM tachievement WHERE username = ?";
        createQuery(query, username);
        if (!getResultSet().next()) {
            return null;
        }
        Tachievement data = new Tachievement(getResultSet().getString("username"), getResultSet().getInt("destroyer"), getResultSet().getInt("fire"), getResultSet().getInt("achievement"));
        return data;
    }

    /**
     * Menyimpan baris skor pemain baru ke dalam tabel {@code tachievement}.
     *
     * <p>Kompleksitas Waktu: O(1) di sisi Java. Kompleksitas Memori: O(1).
     *
     * @param username    nama pemain
     * @param destroyer   jumlah destroyer yang berhasil dikalahkan
     * @param fire        jumlah api yang berhasil dipadamkan
     * @param achievement total poin achievement pemain
     * @throws Exception jika terjadi kesalahan saat menjalankan query INSERT
     */
    public void insertData(String username, int destroyer, int fire, int achievement) throws Exception {
        String query = "INSERT INTO tachievement(username, destroyer, fire, achievement) VALUES (?, ?, ?, ?)";
        updateQuery(query, username, destroyer, fire, achievement);
    }

    /**
     * Memperbarui statistik destroyer, api, dan achievement untuk pemain yang sudah ada.
     *
     * <p>Kompleksitas Waktu: O(1) di sisi Java. Kompleksitas Memori: O(1).
     *
     * @param username    nama pemain yang datanya akan diperbarui
     * @param destroyer   nilai baru jumlah destroyer yang dikalahkan
     * @param fire        nilai baru jumlah api yang dipadamkan
     * @param achievement nilai baru total poin achievement
     * @throws Exception jika terjadi kesalahan saat menjalankan query UPDATE
     */
    public void updateData(String username, int destroyer, int fire, int achievement) throws Exception {
        String query = "UPDATE tachievement SET destroyer = ?, fire = ?, achievement = ? WHERE username = ?";
        // Urutan username diletakkan paling akhir agar cocok dengan posisi placeholder klausa WHERE.
        updateQuery(query, destroyer, fire, achievement, username);
    }

    /**
     * Menghapus baris data pemain dari tabel {@code tachievement} berdasarkan {@code username}.
     *
     * <p>Kompleksitas Waktu: O(1) di sisi Java. Kompleksitas Memori: O(1).
     *
     * @param username nama pemain yang datanya akan dihapus
     * @throws Exception jika terjadi kesalahan saat menjalankan query DELETE
     */
    public void deleteData(String username) throws Exception {
        String query = "DELETE FROM tachievement WHERE username = ?";
        updateQuery(query, username);
    }
}
