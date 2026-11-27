package dao;

import db.DBConnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk entitas Student.
 *
 * Mencakup:
 *  - Connection  : lewat DBConnection.getConnection()
 *  - PreparedStatement : untuk INSERT, UPDATE, DELETE, SELECT
 *  - Transaction : autoCommit=false → commit / rollback
 *  - ResultSet   : iterasi hasil query SELECT
 */
public class StudentDAO {

    // ── CREATE ───────────────────────────────────────────────────────────────
    public boolean insertStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (nim, name, major) VALUES (?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);                      // mulai transaksi
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNim());
            ps.setString(2, s.getName());
            ps.setString(3, s.getMajor());

            int rows = ps.executeUpdate();
            conn.commit();                              // commit jika sukses
            System.out.println("[DAO] INSERT rows=" + rows);
            return rows > 0;
        } catch (SQLException e) {
            conn.rollback();                            // rollback jika gagal
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ── READ (semua) ─────────────────────────────────────────────────────────
    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT id, nim, name, major FROM students ORDER BY id";
        List<Student> list = new ArrayList<>();

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {                        // iterasi ResultSet
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("nim"),
                        rs.getString("name"),
                        rs.getString("major")
                ));
            }
        }
        return list;
    }

    // ── READ (satu) ──────────────────────────────────────────────────────────
    public Student getStudentById(int id) throws SQLException {
        String sql = "SELECT id, nim, name, major FROM students WHERE id = ?";

        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("nim"),
                            rs.getString("name"),
                            rs.getString("major")
                    );
                }
            }
        }
        return null;
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────
    public boolean updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET nim=?, name=?, major=? WHERE id=?";

        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNim());
            ps.setString(2, s.getName());
            ps.setString(3, s.getMajor());
            ps.setInt(4, s.getId());

            int rows = ps.executeUpdate();
            conn.commit();
            System.out.println("[DAO] UPDATE rows=" + rows);
            return rows > 0;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────
    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";

        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            conn.commit();
            System.out.println("[DAO] DELETE rows=" + rows);
            return rows > 0;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
