/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.LibroDAO;
import dao.PrestamoDAO;
import modelo.Libro;
import modelo.Prestamo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
/**
 *
 * @author ezequiel
 */
public class ControladorPrestamo {

    private final PrestamoDAO prestamoDAO;
    private final LibroDAO libroDAO;

    public ControladorPrestamo() {
        prestamoDAO = new PrestamoDAO();
        libroDAO = new LibroDAO();
    }

    // Listo el historial de prestamos
    public List<Prestamo> listar() throws SQLException {
        return prestamoDAO.listar();
    }

    // Listo los libros para poder elegir cual prestar
    public List<Libro> listarLibros() throws SQLException {
        return libroDAO.listar();
    }

    // Registro un prestamo nuevo (la fecha de prestamo es la de hoy)
    public void registrar(int idLibro, String persona)
            throws SQLException {

        validarPrestamo(idLibro, persona);

        Prestamo prestamo = new Prestamo(
                idLibro,
                persona.trim(),
                LocalDate.now()
        );

        // El DAO devuelve false cuando no queda stock del libro
        if (!prestamoDAO.registrar(prestamo)) {
            throw new IllegalArgumentException(
                    "No hay stock disponible para prestar este libro."
            );
        }
    }

    // Registro la devolucion de un prestamo (la fecha de devolucion es la de hoy)
    public void devolver(int idPrestamo) throws SQLException {

        if (idPrestamo <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un prestamo de la tabla."
            );
        }

        // El DAO devuelve false cuando el prestamo ya estaba devuelto
        if (!prestamoDAO.devolver(idPrestamo, LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ese prestamo ya fue devuelto."
            );
        }
    }

    // Valido los datos del prestamo
    private void validarPrestamo(int idLibro, String persona) {

        if (idLibro <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un libro."
            );
        }

        if (persona == null || persona.isBlank()) {
            throw new IllegalArgumentException(
                    "La persona es obligatoria."
            );
        }

        if (persona.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre de la persona no puede superar los 100 caracteres."
            );
        }
        
        if (!persona.trim().matches("[\\p{L}][\\p{L} .'-]*")) {
            throw new IllegalArgumentException(
                    "El nombre de la persona solo puede tener letras."
            );
        }
    }
}
