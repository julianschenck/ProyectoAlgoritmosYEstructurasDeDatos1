package tads;

public class ListaNodos<T extends Comparable> implements ILista<T> {

    private Nodo inicio;
    private Nodo fin;
    private int cantElementos;

    public ListaNodos() {
        inicio = null;
        cantElementos = 0;
    }

    @Override
    public boolean esVacia() {
        return inicio == null;
    }

    @Override
    public void agregarInicio(T n) {

        Nodo nuevo = new Nodo(n);

        if (esVacia()) {
            fin = nuevo;
        }

        nuevo.setSiguiente(inicio);
        inicio = nuevo;

        cantElementos++;

    }

    @Override
    public void agregarFinal(T n) {

        if (esVacia()) {
            agregarInicio(n);
        } else {
            Nodo nuevo = new Nodo(n);
            fin.setSiguiente(nuevo);
            fin = nuevo;
            cantElementos++;

        }
    }

    @Override
    public void borrarInicio() {
        if (!esVacia()) {

            Nodo aBorrar = inicio;
            inicio = inicio.getSiguiente();
            aBorrar.setSiguiente(null);
            cantElementos--;
        }
    }

    @Override
    public void borrarFin() {

        if (!esVacia()) {

            if (inicio.getSiguiente() == null) { //solo tengo 1
                vaciar();
            } else {
                Nodo aux = inicio;

                while (aux.getSiguiente().getSiguiente() != null) {
                    aux = aux.getSiguiente();
                }

                aux.setSiguiente(null);
                cantElementos--;
            }
        }
    }

    @Override
    public void vaciar() {
        inicio = null;
        cantElementos = 0;
    }

    @Override
    public void mostrar() {

        if (!esVacia()) {
            Nodo aux = inicio;

            while (aux != null) {
                System.out.print(aux.getDato() + " - ");
                aux = aux.getSiguiente();
            }
        }
    }

    @Override
    public int cantElementos() {
        return cantElementos;
    }

    @Override
    public boolean existeElemento(T o) {

        Nodo aux = inicio;
        boolean existe = false;

        while (aux != null && !existe) {
            if (aux.getDato().equals(o)) {
                existe = true;
            }
            aux = aux.getSiguiente();
        }
        return existe;
    }

    @Override
    public T obtenerPorObj(T o) {
        T objeto = null;
        if (!esVacia()) {
            Nodo<T> aux = inicio;

            while (aux != null) {
                if (aux.getDato().equals(o)) {
                    objeto = aux.getDato();
                }
                aux = aux.getSiguiente();
            }
        }
        return objeto;
    }

    /*
    pre: pos >=0 y < largo de lista
     */
    @Override
    public T obtenerPorPos(int pos) {

        if (esVacia()) {
            return null;
        } else {
            int posActual = 0;
            Nodo<T> aux = inicio;

            while (aux != null && pos != posActual) {
                aux = aux.getSiguiente();
                posActual++;
            }
            return aux.getDato();
        }

    }

    @Override
    public void agregarOrdenado(T o) {

        if (esVacia() || inicio.getDato().compareTo(o) >= 0) {  //esVacia o va al comienzo
            agregarInicio(o);
        } else {
            if (fin.getDato().compareTo(o) <= 0) {  //va al final
                agregarFinal(o);
            } else {

                Nodo aux = inicio;
                while (aux.getSiguiente().getDato().compareTo(o) < 0) {
                    aux = aux.getSiguiente();
                }
                Nodo nuevo = new Nodo(o);
                nuevo.setSiguiente(aux.getSiguiente());
                aux.setSiguiente(nuevo);

                cantElementos++;
            }
        }

    }

    /*
    pre: pos >=0 y < largo de lista
     */
    @Override
    public void Eliminar(int pos) {

        if (!esVacia()) {
            if (pos == 0) {
                inicio = inicio.getSiguiente();
            } else {
                Nodo<T> actual = inicio;
                for (int i = 0; i < pos - 1; i++) {
                    actual = actual.getSiguiente();
                }
                actual.setSiguiente(actual.getSiguiente().getSiguiente());
            }

            cantElementos--;
        }
    }

    @Override
    public void intercambiar(int i, int j) {
        if (i < 0 || j < 0 || i >= cantElementos() || j >= cantElementos()) {
            return;
        }

        if (i == j) {
            return;
        }

        Nodo<T> nodoI = inicio;
        for (int k = 0; k < i; k++) {
            nodoI = nodoI.getSiguiente();
        }

        Nodo<T> nodoJ = inicio;
        for (int k = 0; k < j; k++) {
            nodoJ = nodoJ.getSiguiente();
        }

        T temp = nodoI.getDato();
        nodoI.setDato(nodoJ.getDato());
        nodoJ.setDato(temp);
    }

    @Override
    public void setDatoEnPos(int pos, T dato) {
        Nodo<T> aux = inicio;
        int i = 0;
        while (aux != null && i < pos) {
            aux = aux.getSiguiente();
            i++;
        }
        if (aux != null) {
            aux.setDato(dato);
        }
    }
}
