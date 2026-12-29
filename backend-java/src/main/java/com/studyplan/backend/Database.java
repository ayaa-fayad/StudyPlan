package com.studyplan.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Accès à la base SQLite (fichier studyplan.db) et création de la table taches. */
public class Database {

    private static final String COLONNES =
            "id, titre, matiere, date, terminee, creee_le, modifiee_le";

    private final Connection connection;
    public final String dbPath;

    public Database(String dbPath) {
        this.dbPath = dbPath;
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            try (Statement st = connection.createStatement()) {
                st.execute("""
                        CREATE TABLE IF NOT EXISTS taches (
                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                          titre TEXT NOT NULL,
                          matiere TEXT NOT NULL,
                          date TEXT NOT NULL,
                          terminee INTEGER NOT NULL DEFAULT 0,
                          creee_le TEXT NOT NULL DEFAULT (datetime('now')),
                          modifiee_le TEXT NOT NULL DEFAULT (datetime('now'))
                        )
                        """);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible d'ouvrir la base SQLite : " + dbPath, e);
        }
    }

    private static Tache mapper(ResultSet rs) throws SQLException {
        Tache t = new Tache();
        t.id = rs.getLong("id");
        t.titre = rs.getString("titre");
        t.matiere = rs.getString("matiere");
        t.date = rs.getString("date");
        t.terminee = rs.getInt("terminee") != 0;
        t.creeeLe = rs.getString("creee_le");
        t.modifieeLe = rs.getString("modifiee_le");
        return t;
    }

    /** Toutes les tâches, triées par id croissant. */
    public synchronized List<Tache> findAll() {
        List<Tache> liste = new ArrayList<>();
        String sql = "SELECT " + COLONNES + " FROM taches ORDER BY id";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return liste;
    }

    /** Une tâche par son id, ou null si elle n'existe pas. */
    public synchronized Tache findById(long id) {
        String sql = "SELECT " + COLONNES + " FROM taches WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Insère une tâche (terminee = 0 par défaut) et renvoie la tâche créée. */
    public synchronized Tache insert(String titre, String matiere, String date) {
        String sql = "INSERT INTO taches (titre, matiere, date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, titre);
            ps.setString(2, matiere);
            ps.setString(3, date);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getLong(1));
                }
            }
            throw new SQLException("Aucun id généré pour la tâche");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Met à jour titre, matière, date, statut et date de modification. */
    public synchronized boolean update(long id, String titre, String matiere, String date, boolean terminee) {
        String sql = "UPDATE taches SET titre = ?, matiere = ?, date = ?, terminee = ?, "
                + "modifiee_le = datetime('now') WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, titre);
            ps.setString(2, matiere);
            ps.setString(3, date);
            ps.setInt(4, terminee ? 1 : 0);
            ps.setLong(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Marque la tâche comme terminée ou non terminée. */
    public synchronized boolean setTerminee(long id, boolean terminee) {
        String sql = "UPDATE taches SET terminee = ?, modifiee_le = datetime('now') WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, terminee ? 1 : 0);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /** Supprime une tâche. Renvoie false si l'id n'existe pas. */
    public synchronized boolean delete(long id) {
        String sql = "DELETE FROM taches WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
