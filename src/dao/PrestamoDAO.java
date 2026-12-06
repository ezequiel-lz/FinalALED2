/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.Conexion;
import modelo.Prestamo;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ezequiel
 */
public class PrestamoDAO {

    // Listo el historial de prestamos, del mas nuevo al mas viejo
    public List<Prestamo> listar() throws SQLException {

        List<Prestamo> lista = new ArrayList<>();

        String sql = "SELECT p.id, p.id_libro, l.titulo, p.persona, "
                + "p.fecha_prestamo, p.fecha_devolucion "
                + "FROM prestamos p "
                + "INNER JOIN libros l ON l.id = p.id_libro "
                + "ORDER BY p.id DESC";

        try (
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                // La fecha de devolucion puede ser NULL (todavia no devuelto)
                Date devolucion = rs.getDate("fecha_devolucion");

                Prestamo p = new Prestamo(
                        rs.getInt("id"),
                        rs.getInt("id_libro"),
                        rs.getString("titulo"),
                        rs.getString("persona"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        devolucion == null ? null : devolucion.toLocalDate()
                );

                lista.add(p);
            }
        }

        return lista;
    }

    // Registro un prestamo: descuento 1 de stock y guardo el prestamo
    // en una sola transaccion (o se hacen las dos cosas o ninguna)
    public boolean registrar(Prestamo p) throws SQLException {

        // Solo descuenta si queda stock: asi nunca queda negativo
        String sqlStock = "UPDATE libros SET stock = stock - 1 "
                + "WHERE id = ? AND stock > 0";

        String sqlPrestamo = "INSERT INTO prestamos "
                + "(id_libro, persona, fecha_prestamo) "
                + "VALUES (?, ?, ?)";

        try (Connection con = Conexion.conectar()) {

            con.setAutoCommit(false);

            try (
                PreparedStatement psStock = con.prepareStatement(sqlStock);
                PreparedStatement psPrestamo = con.prepareStatement(sqlPrestamo)
            ) {

                psStock.setInt(1, p.getIdLibro());

                // Si no se actualizo ninguna fila, no hay stock (o no existe el libro)
                if (psStock.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                psPrestamo.setInt(1, p.getIdLibro());
                psPrestamo.setString(2, p.getPersona());
                psPrestamo.setDate(3, Date.valueOf(p.getFechaPrestamo()));
                psPrestamo.executeUpdate();

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Registro la devolucion: completo la fecha y recupero 1 de stock
    // en una sola transaccion
    public boolean devolver(int idPrestamo, LocalDate fechaDevolucion)
            throws SQLException {

        // Solo marca los prestamos que todavia no fueron devueltos
        String sqlDevolucion = "UPDATE prestamos SET fecha_devolucion = ? "
                + "WHERE id = ? AND fecha_devolucion IS NULL";

        String sqlStock = "UPDATE libros SET stock = stock + 1 "
                + "WHERE id = (SELECT id_libro FROM prestamos WHERE id = ?)";

        try (Connection con = Conexion.conectar()) {

            con.setAutoCommit(false);

            try (
                PreparedStatement psDevolucion = con.prepareStatement(sqlDevolucion);
                PreparedStatement psStock = con.prepareStatement(sqlStock)
            ) {

                psDevolucion.setDate(1, Date.valueOf(fechaDevolucion));
                psDevolucion.setInt(2, idPrestamo);

                // Si no se actualizo ninguna fila, ya estaba devuelto (o no existe)
                if (psDevolucion.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                psStock.setInt(1, idPrestamo);
                psStock.executeUpdate();

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }


}
