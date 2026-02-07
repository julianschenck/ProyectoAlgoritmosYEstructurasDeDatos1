package tads;

public interface ILista<T> {

    public boolean esVacia();

    public void agregarInicio(T o);

    public void agregarFinal(T o);

    public void borrarInicio();

    public void borrarFin();

    public void vaciar();

    public void mostrar();

    public int cantElementos();

    public boolean existeElemento(T o);

    public T obtenerPorPos(int pos);

    public void agregarOrdenado(T o);
    
    public T obtenerPorObj(T o);
    
    public void Eliminar(int pos);
    
    public void intercambiar(int i, int j);
    
    public void setDatoEnPos(int pos, T dato);
}
