package com.example.tfc;
public class Cliente {
    private int id;
    private String nombre;
    private String dni;
    private int tareasPendientes;
    private int tareasCompletadas;

    public Cliente(int id, String nombre, String dni, int tareasPendientes, int tareasCompletadas) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.tareasPendientes = tareasPendientes;
        this.tareasCompletadas = tareasCompletadas;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public int getTareasPendientes() {
        return tareasPendientes;
    }

    public void setTareasPendientes(int tareasPendientes) {
        this.tareasPendientes = tareasPendientes;
    }

    public int getTareasCompletadas() {
        return tareasCompletadas;
    }

    public void setTareasCompletadas(int tareasCompletadas) {
        this.tareasCompletadas = tareasCompletadas;
    }

    public int getTotalTareas() {
        return tareasPendientes + tareasCompletadas;
    }
}