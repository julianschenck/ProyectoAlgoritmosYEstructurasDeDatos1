package dominio;

public class AsignacionAlquiler implements Comparable<AsignacionAlquiler> {
    
    private Estacion estacion;
    private Bicicleta bicicleta;
    private Usuario usuario;

    public AsignacionAlquiler(Estacion estacion, Bicicleta bicicleta, Usuario usuario) {
        this.estacion = estacion;
        this.bicicleta = bicicleta;
        this.usuario = usuario;
    }

    public Estacion getEstacion() {
        return estacion;
    }

    public void setEstacion(Estacion estacion) {
        this.estacion = estacion;
    }

    public Bicicleta getBicicleta() {
        return bicicleta;
    }

    public void setBicicleta(Bicicleta bicicleta) {
        this.bicicleta = bicicleta;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
    
    
    @Override
    public int compareTo(AsignacionAlquiler o) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}
