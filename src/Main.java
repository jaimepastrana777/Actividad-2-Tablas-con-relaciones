import dao.ActorDAO;
import dao.PeliculaDAO;
import db.DatabaseConnection;
import modeI.Actor;
import modeI.Pelicula;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        PeliculaDAO peliculaDAO = new PeliculaDAO();
        ActorDAO actorDAO      = new ActorDAO();

        separador("OPERACIONES CON PELÍCULAS");

        // Insertar
        titulo("1. Insertar película");
        Pelicula nuevaPelicula = new Pelicula("El Tiempo Detenido", "Drama", 112, new BigDecimal("18000000"));
        peliculaDAO.insertar(nuevaPelicula);

        // Actualizar
        titulo("2. Actualizar película");
        nuevaPelicula.setTitulo("El Tiempo Detenido (Director's Cut)");
        nuevaPelicula.setDuracion(125);
        peliculaDAO.actualizar(nuevaPelicula);

        // Borrar
        titulo("3. Borrar película");
        peliculaDAO.borrar(nuevaPelicula.getId());

        // Todas las películas con total de actores
        titulo("4. Todas las películas con total de actores");
        List<String> peliculasConActores = peliculaDAO.obtenerTodasConTotalActores();
        peliculasConActores.forEach(p -> System.out.println("    " + p));

        // Actores de una película (ID = 1: Invasión Urbana)
        titulo("5. Actores de la película con ID=1 (Invasión Urbana)");
        peliculaDAO.obtenerActoresDePelicula(1);

        // Películas con más de 3 actores
        titulo("6. Películas con más de 3 actores");
        List<Pelicula> conMasDeTres = peliculaDAO.obtenerPeliculasConMasDe3Actores();
        if (conMasDeTres.isEmpty()) {
            System.out.println("    (ninguna con más de 3 actores)");
        } else {
            conMasDeTres.forEach(p -> System.out.println("    " + p));
        }

        // Top 3 mayor presupuesto
        titulo("7. Top 3 películas con mayor presupuesto");
        peliculaDAO.obtenerTop3MayorPresupuesto()
                .forEach(p -> System.out.println("    " + p.getTitulo() + " → " + p.getPresupuesto() + " €"));

        // Película más larga por género
        titulo("8. Película más larga del género 'Acción'");
        Pelicula masLarga = peliculaDAO.obtenerMasLargaPorGenero("Acción");
        System.out.println("    " + (masLarga != null ? masLarga : "No encontrada"));

        // =====================================================================
        separador("OPERACIONES CON ACTORES");

        // Insertar
        titulo("9. Insertar actor");
        Actor nuevoActor = new Actor("Laura García", "España", 33);
        actorDAO.insertar(nuevoActor);

        // Actualizar
        titulo("10. Actualizar actor");
        nuevoActor.setNombre("Laura García Ruiz");
        nuevoActor.setEdad(34);
        actorDAO.actualizar(nuevoActor);

        // Asignar actor a película
        titulo("11. Asignar actor a película (actor nuevo → película ID=1)");
        actorDAO.asignarAPelicula(nuevoActor.getId(), 1, "Agente Especial López");

        // Eliminar actor de película
        titulo("12. Eliminar actor de película (mismo actor y película)");
        actorDAO.eliminarDePelicula(nuevoActor.getId(), 1);

        // Borrar actor
        titulo("13. Borrar actor");
        actorDAO.borrar(nuevoActor.getId());

        // Actores por nacionalidad
        titulo("14. Número de actores por nacionalidad");
        actorDAO.obtenerActoresPorNacionalidad();

        // Edad media
        titulo("15. Edad media de los actores");
        double media = actorDAO.obtenerEdadMedia();
        System.out.printf("    Edad media: %.2f años%n", media);

        // Actores sin película
        titulo("16. Actores que no han participado en ninguna película");
        List<Actor> sinPelicula = actorDAO.obtenerActoresSinPelicula();
        if (sinPelicula.isEmpty()) {
            System.out.println("    (todos los actores tienen al menos una película)");
        } else {
            sinPelicula.forEach(a -> System.out.println("    " + a));
        }

        // Cerrar conexión
        DatabaseConnection.closeConnection();
        System.out.println("\n✔ Programa finalizado correctamente.");
    }

    // Helpers de formato
    private static void separador(String texto) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + texto);
        System.out.println("=".repeat(60));
    }

    private static void titulo(String texto) {
        System.out.println("\n▶ " + texto);
    }
}