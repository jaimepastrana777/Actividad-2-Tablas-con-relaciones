package dao;

import db.DatabaseConnection;
import modeI.Actor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActorDAO {

    // ─────────────────────────────────────────────
    // INSERTAR un actor
    // ─────────────────────────────────────────────
    public void insertar(Actor actor) {
        String sql = "INSERT INTO actores (nombre, nacionalidad, edad) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, actor.getNombre());
            ps.setString(2, actor.getNacionalidad());
            ps.setInt(3, actor.getEdad());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                actor.setId(keys.getInt(1));
            }
            System.out.println("  [OK] Actor insertado: " + actor);
        } catch (SQLException e) {
            System.err.println("  [ERROR] insertar actor: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // ACTUALIZAR cualquier campo (menos ID) por ID
    // ─────────────────────────────────────────────
    public void actualizar(Actor actor) {
        String sql = "UPDATE actores SET nombre=?, nacionalidad=?, edad=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, actor.getNombre());
            ps.setString(2, actor.getNacionalidad());
            ps.setInt(3, actor.getEdad());
            ps.setInt(4, actor.getId());
            int filas = ps.executeUpdate();
            System.out.println("  [OK] Actor actualizado (" + filas + " fila/s): " + actor);
        } catch (SQLException e) {
            System.err.println("  [ERROR] actualizar actor: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // BORRAR un actor por ID
    // ─────────────────────────────────────────────
    public void borrar(int id) {
        // Primero se elimina del reparto para respetar la FK
        String sqlReparto = "DELETE FROM reparto WHERE actor_id = ?";
        String sqlActor   = "DELETE FROM actores WHERE id = ?";
        try (PreparedStatement psR = DatabaseConnection.getConnection().prepareStatement(sqlReparto);
             PreparedStatement psA = DatabaseConnection.getConnection().prepareStatement(sqlActor)) {
            psR.setInt(1, id);
            psR.executeUpdate();
            psA.setInt(1, id);
            int filas = psA.executeUpdate();
            System.out.println("  [OK] Actor borrado (id=" + id + ", " + filas + " fila/s)");
        } catch (SQLException e) {
            System.err.println("  [ERROR] borrar actor: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // ASIGNAR un actor a una película con personaje
    // ─────────────────────────────────────────────
    public void asignarAPelicula(int actorId, int peliculaId, String personaje) {
        String sql = "INSERT IGNORE INTO reparto (actor_id, pelicula_id, personaje) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, actorId);
            ps.setInt(2, peliculaId);
            ps.setString(3, personaje);
            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("  [OK] Actor " + actorId + " asignado a película " + peliculaId + " como '" + personaje + "'");
            } else {
                System.out.println("  [INFO] La asignación actor " + actorId + " / película " + peliculaId + " ya existía.");
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] asignarAPelicula: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // ELIMINAR un actor de una película
    // ─────────────────────────────────────────────
    public void eliminarDePelicula(int actorId, int peliculaId) {
        String sql = "DELETE FROM reparto WHERE actor_id = ? AND pelicula_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, actorId);
            ps.setInt(2, peliculaId);
            int filas = ps.executeUpdate();
            System.out.println("  [OK] Actor " + actorId + " eliminado de película " + peliculaId + " (" + filas + " fila/s)");
        } catch (SQLException e) {
            System.err.println("  [ERROR] eliminarDePelicula: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // Nº de actores POR NACIONALIDAD
    // ─────────────────────────────────────────────
    public void obtenerActoresPorNacionalidad() {
        String sql = """
                SELECT nacionalidad, COUNT(*) AS total
                FROM actores
                GROUP BY nacionalidad
                ORDER BY total DESC
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("    %-20s → %d actor/es%n", rs.getString("nacionalidad"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerActoresPorNacionalidad: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    // EDAD MEDIA de los actores
    // ─────────────────────────────────────────────
    public double obtenerEdadMedia() {
        String sql = "SELECT AVG(edad) AS media FROM actores";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("media");
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerEdadMedia: " + e.getMessage());
        }
        return 0;
    }

    // ─────────────────────────────────────────────
    // Actores que NO han participado en ninguna película
    // ─────────────────────────────────────────────
    public List<Actor> obtenerActoresSinPelicula() {
        String sql = """
                SELECT a.id, a.nombre, a.nacionalidad, a.edad
                FROM actores a
                LEFT JOIN reparto r ON a.id = r.actor_id
                WHERE r.actor_id IS NULL
                ORDER BY a.nombre
                """;
        List<Actor> lista = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Actor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("nacionalidad"),
                        rs.getInt("edad")
                ));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerActoresSinPelicula: " + e.getMessage());
        }
        return lista;
    }
}