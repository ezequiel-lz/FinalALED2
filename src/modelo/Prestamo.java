/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.time.LocalDate;
/**
 *
 * @author ezequiel
 */
public class Prestamo {

    private int id;
    private int idLibro;
    private String tituloLibro;          
    private String persona;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;   // si esta null  ->odavia no fue devuelto

    public Prestamo() {
    }

    // Para registrar un prestamo nuevo: todavia no tiene id, lo genera MySQL
    public Prestamo(int idLibro, String persona, LocalDate fechaPrestamo) {
        this.idLibro = idLibro;
        this.persona = persona;
        this.fechaPrestamo = fechaPrestamo;
    }

    // Para los prestamos leidos desde la base de datos
    public Prestamo(int id, int idLibro, String tituloLibro, String persona,
            LocalDate fechaPrestamo, LocalDate fechaDevolucion) {
        this(idLibro, persona, fechaPrestamo);
        this.id = id;
        this.tituloLibro = tituloLibro;
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdLibro() {
        return idLibro;
    }

    public void setIdLibro(int idLibro) {
        this.idLibro = idLibro;
    }

    public String getTituloLibro() {
        return tituloLibro;
    }

    public void setTituloLibro(String tituloLibro) {
        this.tituloLibro = tituloLibro;
    }

    public String getPersona() {
        return persona;
    }

    public void setPersona(String persona) {
        this.persona = persona;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public boolean isDevuelto() {
        return fechaDevolucion != null;
    }
}