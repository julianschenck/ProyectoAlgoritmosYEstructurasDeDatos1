package dominio;

import tads.*;

public class Estacion implements Comparable<Estacion> {

    private String nombre;
    private String barrio;
    private int capacidad;
    ListaNodos<Bicicleta> bicicletas;
    Cola<Usuario> colaDeAnclaje;
    Cola<Usuario> usuariosEnEspera;

    public Estacion(String nombre, String barrio, int capacidad) {
        this.nombre = nombre;
        this.barrio = barrio;
        this.capacidad = capacidad;
        this.bicicletas = new ListaNodos<Bicicleta>();
        this.colaDeAnclaje = new Cola<Usuario>();
        this.usuariosEnEspera = new Cola<Usuario>();
    }

    public Estacion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public ListaNodos<Bicicleta> getBicicletas() {
        return bicicletas;
    }

    public void setBicicletas(ListaNodos<Bicicleta> bicicletas) {
        this.bicicletas = bicicletas;
    }

    public Cola<Usuario> getColaDeAnclaje() {
        return colaDeAnclaje;
    }

    public void setColaDeAnclaje(Cola<Usuario> colaDeAnclaje) {
        this.colaDeAnclaje = colaDeAnclaje;
    }

    public Cola<Usuario> getUsuariosEnEspera() {
        return usuariosEnEspera;
    }

    public void setUsuariosEnEspera(Cola<Usuario> usuariosEnEspera) {
        this.usuariosEnEspera = usuariosEnEspera;
    }

    @Override
    public boolean equals(Object o) {
        return this.getNombre().equalsIgnoreCase(((Estacion) o).getNombre());
    }

    @Override
    public int compareTo(Estacion o) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
