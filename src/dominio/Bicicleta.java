package dominio;

public class Bicicleta implements Comparable<Bicicleta>{
    
    public enum Estado{
      DISPONIBLE, MANTENIMIENTO, ALQUILADA  
    };
    
    private String codigo;
    private String tipoBicicleta;
    private Estado estado;
    

    public Bicicleta(String codigo, String tipoBicicleta) {
        this.codigo = codigo;
        this.tipoBicicleta = tipoBicicleta;
        this.estado = Estado.DISPONIBLE;
    }

    public Bicicleta(String codigo) {
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipoBicicleta() {
        return tipoBicicleta;
    }

    public void setTipoBicicleta(String tipoBicicleta) {
        this.tipoBicicleta = tipoBicicleta;
    }
    
    public Estado getEstado(){
        return estado;
    }
    
    public void SetEstado(Estado estado){
        this.estado = estado;
    }
    
     @Override
    public boolean equals(Object o) {
        return this.getCodigo().equalsIgnoreCase(((Bicicleta)o).getCodigo());
    }
    
    @Override
    public int compareTo(Bicicleta o) {
        return this.getCodigo().compareTo(o.codigo);
    }
    
}
