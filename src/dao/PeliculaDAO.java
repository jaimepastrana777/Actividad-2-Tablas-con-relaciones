package dao;

import db.DatabaseConnection;
import modeI.Actor;
import modeI.Pelicula;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAO {

    public void insertar(Pelicula pelicula) {
        String sql = "INSERT INTO peliculas (titulo, genero, duracion, presupuesto) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pelicula.getTitulo());
            ps.setString(2, pelicula.getGenero());
            ps.setInt(3, pelicula.getDuracion());
            ps.setBigDecimal(4, pelicula.getPresupuesto());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                pelicula.setId(keys.getInt(1));
            }
            System.out.println("  [OK] Película insertada: " + pelicula);
        } catch (SQLException e) {
            System.err.println("  [ERROR] insertar pelicula: " + e.getMessage());
        }
    }

    public void actualizar(Pelicula pelicula) {
        String sql = "UPDATE peliculas SET titulo=?, genero=?, duracion=?, presupuesto=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, pelicula.getTitulo());
            ps.setString(2, pelicula.getGenero());
            ps.setInt(3, pelicula.getDuracion());
            ps.setBigDecimal(4, pelicula.getPresupuesto());
            ps.setInt(5, pelicula.getId());
            int filas = ps.executeUpdate();
            System.out.println("  [OK] Película actualizada (" + filas + " fila/s): " + pelicula);
        } catch (SQLException e) {
            System.err.println("  [ERROR] actualizar pelicula: " + e.getMessage());
        }
    }

    public void borrar(int id) {
        String sqlReparto = "DELETE FROM reparto WHERE pelicula_id = ?";
        String sqlPelicula = "DELETE FROM peliculas WHERE id = ?";
        try (PreparedStatement psR = DatabaseConnection.getConnection().prepareStatement(sqlReparto);
             PreparedStatement psP = DatabaseConnection.getConnection().prepareStatement(sqlPelicula)) {
            psR.setInt(1, id);
            psR.executeUpdate();
            psP.setInt(1, id);
            int filas = psP.executeUpdate();
            System.out.println("  [OK] Película borrada (id=" + id + ", " + filas + " fila/s)");
        } catch (SQLException e) {
            System.err.println("  [ERROR] borrar pelicula: " + e.getMessage());
        }
    }

    public List<String> obtenerTodasConTotalActores() {
        String sql = """
                SELECT p.id, p.titulo, COUNT(r.actor_id) AS total_actores
                FROM peliculas p
                LEFT JOIN reparto r ON p.id = r.pelicula_id
                GROUP BY p.id, p.titulo
                ORDER BY p.titulo
                """;
        List<String> resultado = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(String.format("%-30s → %d actor/es", rs.getString("titulo"), rs.getInt("total_actores")));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerTodasConTotalActores: " + e.getMessage());
        }
        return resultado;
    }

    public List<Actor> obtenerActoresDePelicula(int peliculaId) {
        String sql = """
                SELECT a.id, a.nombre, a.nacionalidad, a.edad, r.personaje
                FROM actores a
                JOIN reparto r ON a.id = r.actor_id
                WHERE r.pelicula_id = ?
                ORDER BY a.nombre
                """;
        List<Actor> actores = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Actor a = new Actor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("nacionalidad"),
                        rs.getInt("edad")
                );
                actores.add(a);
                System.out.println("    → " + a.getNombre() + " como '" + rs.getString("personaje") + "'");
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerActoresDePelicula: " + e.getMessage());
        }
        return actores;
    }

    public List<Pelicula> obtenerPeliculasConMasDe3Actores() {
        String sql = """
                SELECT p.id, p.titulo, p.genero, p.duracion, p.presupuesto
                FROM peliculas p
                JOIN reparto r ON p.id = r.pelicula_id
                GROUP BY p.id, p.titulo, p.genero, p.duracion, p.presupuesto
                HAVING COUNT(r.actor_id) > 3
                ORDER BY p.titulo
                """;
        List<Pelicula> lista = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPelicula(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerPeliculasConMasDe3Actores: " + e.getMessage());
        }
        return lista;
    }

    public List<Pelicula> obtenerTop3MayorPresupuesto() {
        String sql = """
                SELECT id, titulo, genero, duracion, presupuesto
                FROM peliculas
                ORDER BY presupuesto DESC
                LIMIT 3
                """;
        List<Pelicula> lista = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPelicula(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerTop3MayorPresupuesto: " + e.getMessage());
        }
        return lista;
    }

    public Pelicula obtenerMasLargaPorGenero(String genero) {
        String sql = """
                SELECT id, titulo, genero, duracion, presupuesto
                FROM peliculas
                WHERE genero = ?
                ORDER BY duracion DESC
                LIMIT 1
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, genero);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapearPelicula(rs);
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR] obtenerMasLargaPorGenero: " + e.getMessage());
        }
        return null;
    }

    private Pelicula mapearPelicula(ResultSet rs) throws SQLException {
        return new Pelicula(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("genero"),
                rs.getInt("duracion"),
                rs.getBigDecimal("presupuesto")
        );
    }
}