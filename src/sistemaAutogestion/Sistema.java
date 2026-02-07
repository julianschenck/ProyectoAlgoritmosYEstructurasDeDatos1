package sistemaAutogestion;

import tads.*;
import dominio.*;
//Juan Triunfo - 230039
//Julian Schenck - 352207

public class Sistema implements IObligatorio {

    private Cola<Bicicleta> bicicletasEnDeposito;
    private ListaNodos<Estacion> estaciones;
    private ListaNodos<Usuario> usuarios;
    private Pila<AsignacionAlquiler> asignacionesAlquier;

    public Sistema() {
        bicicletasEnDeposito = new Cola<Bicicleta>();
        estaciones = new ListaNodos<Estacion>();
        usuarios = new ListaNodos<Usuario>();
        asignacionesAlquier = new Pila<AsignacionAlquiler>();
    }

    @Override
    public Retorno crearSistemaDeGestion() {
        bicicletasEnDeposito = new Cola<Bicicleta>();
        estaciones = new ListaNodos<Estacion>();
        usuarios = new ListaNodos<Usuario>();
        asignacionesAlquier = new Pila<AsignacionAlquiler>();

        return Retorno.ok();
    }

    public Cola<Bicicleta> getBicicletas() {
        return bicicletasEnDeposito;
    }

    public ListaNodos<Estacion> getEstaciones() {
        return estaciones;
    }

    public ListaNodos<Usuario> getUsuarios() {
        return usuarios;
    }

    @Override
    public Retorno registrarEstacion(String nombre, String barrio, int capacidad) {

        if (nombre == null || nombre.isBlank()) {
            return Retorno.error1();
        }

        if (barrio == null || barrio.isBlank()) {
            return Retorno.error1();
        }

        if (capacidad <= 0) {
            return Retorno.error2();
        }

        Estacion estacionBuscada = new Estacion(nombre);

        if (estaciones.existeElemento(estacionBuscada)) {
            return Retorno.error3();
        }

        Estacion estacionNueva = new Estacion(nombre, barrio, capacidad);
        estaciones.agregarFinal(estacionNueva);
        return Retorno.ok();
    }

    @Override
    public Retorno registrarUsuario(String cedula, String nombre) {
        if (cedula == null || cedula.isBlank()) {
            return Retorno.error1();
        }

        if (nombre == null || nombre.isBlank()) {
            return Retorno.error1();
        }

        if (cedula.length() != 8) {
            return Retorno.error2();
        }

        Usuario usuarioBuscado = new Usuario(cedula);
        if (usuarios.existeElemento(usuarioBuscado)) {
            return Retorno.error3();
        }

        Usuario usuarioNuevo = new Usuario(cedula, nombre);
        usuarios.agregarOrdenado(usuarioNuevo);
        return Retorno.ok();
    }

    @Override
    public Retorno registrarBicicleta(String codigo, String tipo) {

        if (codigo == null || codigo.isBlank()) {
            return Retorno.error1();
        }

        if (tipo == null || tipo.isBlank()) {
            return Retorno.error1();
        }

        if (codigo.length() != 6) {
            return Retorno.error2();
        }

        if (!tipo.equalsIgnoreCase("URBANA")
                && !tipo.equalsIgnoreCase("ELECTRICA")
                && !tipo.equalsIgnoreCase("MOUNTAIN")) {
            return Retorno.error3();
        }

        Bicicleta bicicletaBuscada = new Bicicleta(codigo);
        if (bicicletasEnDeposito.existeElemento(bicicletaBuscada)) {
            return Retorno.error4();
        }

        Bicicleta bicicletaNueva = new Bicicleta(codigo, tipo);
        bicicletasEnDeposito.encolar(bicicletaNueva);

        return Retorno.ok();
    }

    @Override
    public Retorno marcarEnMantenimiento(String codigo, String motivo) {
        if (codigo == null || codigo.isBlank()) {
            return Retorno.error1();
        }

        if (motivo == null || motivo.isBlank()) {
            return Retorno.error1();
        }

        Bicicleta aux = new Bicicleta(codigo);
        //Busco en depósito
        Bicicleta bicicletaBuscada = bicicletasEnDeposito.darElemento(aux);

        //Si no existe en depósito, se busca en todas las estaciones
        if (bicicletaBuscada == null) {
            boolean existe = false;
            for (int i = 0; i < estaciones.cantElementos() && !existe; i++) {
                Estacion estacion = estaciones.obtenerPorPos(i);
                Bicicleta bicicleta = estacion.getBicicletas().obtenerPorObj(aux);

                if (bicicleta != null) {
                    bicicletaBuscada = bicicleta;
                    existe = true;
                }
            }
        }

        if (bicicletaBuscada == null) {
            return Retorno.error2();
        }

        if (bicicletaBuscada.getEstado() == Bicicleta.Estado.ALQUILADA) {
            return Retorno.error3();
        }

        if (bicicletaBuscada.getEstado() == Bicicleta.Estado.MANTENIMIENTO) {
            return Retorno.error4();
        }

        bicicletaBuscada.SetEstado(Bicicleta.Estado.MANTENIMIENTO);
        return Retorno.ok();
    }

    @Override
    public Retorno repararBicicleta(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Retorno.error1();
        }

        Bicicleta aux = new Bicicleta(codigo);
        Bicicleta bicicletaBuscada = bicicletasEnDeposito.darElemento(aux);

        if (bicicletaBuscada == null) {
            return Retorno.error2();
        }

        if (bicicletaBuscada.getEstado() != Bicicleta.Estado.MANTENIMIENTO) {
            return Retorno.error3();
        }

        bicicletaBuscada.SetEstado(Bicicleta.Estado.DISPONIBLE);
        return Retorno.ok();
    }

    @Override
    public Retorno eliminarEstacion(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Retorno.error1();
        }
        Estacion aux = new Estacion(nombre);
        Estacion estacionBuscada = estaciones.obtenerPorObj(aux);

        if (estacionBuscada == null) {
            return Retorno.error2();
        }

        if (estacionBuscada.getBicicletas().cantElementos() > 0
                || estacionBuscada.getColaDeAnclaje().cantElementos() > 0
                || estacionBuscada.getUsuariosEnEspera().cantElementos() > 0) {
            return Retorno.error3();
        }

        boolean eliminada = false;

        for (int i = 0; i < estaciones.cantElementos() && !eliminada; i++) {
            Estacion estacion = estaciones.obtenerPorPos(i);
            if (estacion.equals(estacionBuscada)) {
                estaciones.Eliminar(i);
                eliminada = true;
            }

        }

        return Retorno.ok();
    }

    @Override
    public Retorno asignarBicicletaAEstacion(String codigo, String nombreEstacion) {
        if (codigo == null || codigo.isBlank()) {
            return Retorno.error1();
        }

        if (nombreEstacion == null || nombreEstacion.isBlank()) {
            return Retorno.error1();
        }

        Bicicleta auxBici = new Bicicleta(codigo);
        Bicicleta biciBuscada = bicicletasEnDeposito.darElemento(auxBici);

        if (biciBuscada == null || biciBuscada.getEstado() != Bicicleta.Estado.DISPONIBLE) {
            return Retorno.error2();
        }

        Estacion auxEstacion = new Estacion(nombreEstacion);
        Estacion estacionBuscada = estaciones.obtenerPorObj(auxEstacion);

        if (estacionBuscada == null) {
            return Retorno.error3();
        }

        if (estacionBuscada.getBicicletas().cantElementos() == estacionBuscada.getCapacidad()) {
            return Retorno.error4();
        }

        Cola<Bicicleta> aux = new Cola<Bicicleta>();

        while (!bicicletasEnDeposito.esVacia()) {
            Bicicleta bici = bicicletasEnDeposito.frente();
            bicicletasEnDeposito.desencolar();

            if (!bici.equals(biciBuscada)) {
                aux.encolar(bici);
            }
        }

        bicicletasEnDeposito = aux;

        estacionBuscada.getBicicletas().agregarOrdenado(biciBuscada);

        return Retorno.ok();
    }

    @Override
    public Retorno alquilarBicicleta(String cedula, String nombreEstacion) {
        if (cedula == null || cedula.isBlank()) {
            return Retorno.error1();
        }
        if (nombreEstacion == null || nombreEstacion.isBlank()) {
            return Retorno.error1();
        }

        Usuario auxUsuario = new Usuario(cedula);
        Usuario usuarioBuscado = usuarios.obtenerPorObj(auxUsuario);
        if (usuarioBuscado == null) {
            return Retorno.error2();
        }

        Estacion auxEstacion = new Estacion(nombreEstacion);
        Estacion estacionBuscada = estaciones.obtenerPorObj(auxEstacion);
        if (estacionBuscada == null) {
            return Retorno.error3();
        }

        // Solo puede alquilar el Usuario si no tiene bici
        if (usuarioBuscado.getBicicleta() == null) {

            ListaNodos<Bicicleta> lista = estacionBuscada.getBicicletas();
            Bicicleta bicicletaDisponible = null;
            boolean encontrada = false;

            for (int i = 0; i < lista.cantElementos() && !encontrada; i++) {
                Bicicleta bici = lista.obtenerPorPos(i);
                if (bici.getEstado() == Bicicleta.Estado.DISPONIBLE) {
                    bicicletaDisponible = bici;
                    lista.Eliminar(i);
                    encontrada = true;
                }
            }

            // Si no hay disponibilidad, va a la cola de espera
            if (bicicletaDisponible == null) {
                estacionBuscada.getUsuariosEnEspera().encolar(usuarioBuscado);
                return Retorno.ok();
            }

            usuarioBuscado.setBicicleta(bicicletaDisponible);
            bicicletaDisponible.SetEstado(Bicicleta.Estado.ALQUILADA);

            AsignacionAlquiler nueva = new AsignacionAlquiler(estacionBuscada, bicicletaDisponible, usuarioBuscado);
            asignacionesAlquier.apilar(nueva);
        }

        return Retorno.ok();
    }

    @Override
    public Retorno devolverBicicleta(String cedula, String nombreEstacionDestino) {
        if (cedula == null || cedula.isBlank()) {
            return Retorno.error1();
        }

        if (nombreEstacionDestino == null || nombreEstacionDestino.isBlank()) {
            return Retorno.error1();
        }

        Usuario auxUsuario = new Usuario(cedula);
        Usuario usuarioBuscado = usuarios.obtenerPorObj(auxUsuario);

        if (usuarioBuscado == null || usuarioBuscado.getBicicleta() == null) {
            return Retorno.error2();
        }

        Estacion auxEstacion = new Estacion(nombreEstacionDestino);
        Estacion estacionBuscada = estaciones.obtenerPorObj(auxEstacion);

        if (estacionBuscada == null) {
            return Retorno.error3();
        }

        if (estacionBuscada.getCapacidad() == estacionBuscada.getBicicletas().cantElementos()) {
            estacionBuscada.getColaDeAnclaje().encolar(usuarioBuscado);
            return Retorno.ok();
        }

        Bicicleta bicicleta = usuarioBuscado.getBicicleta();
        usuarioBuscado.setBicicleta(null);
        bicicleta.SetEstado(Bicicleta.Estado.DISPONIBLE);

        if (estacionBuscada.getUsuariosEnEspera().cantElementos() > 0) {
            Usuario usuarioEnEspera = estacionBuscada.getUsuariosEnEspera().frente();
            estacionBuscada.getUsuariosEnEspera().desencolar();

            usuarioEnEspera.setBicicleta(bicicleta);
            bicicleta.SetEstado(Bicicleta.Estado.ALQUILADA);

            AsignacionAlquiler nueva = new AsignacionAlquiler(estacionBuscada, bicicleta, usuarioEnEspera);
            asignacionesAlquier.apilar(nueva);
        } else {
            estacionBuscada.getBicicletas().agregarOrdenado(bicicleta);
        }

        return Retorno.ok();
    }

    @Override
    public Retorno deshacerUltimosRetiros(int n) {
        if (n <= 0) {
            return Retorno.error1();
        }
        String mensaje = "";

        for (int i = 0; i < n && !asignacionesAlquier.esVacia(); i++) {

            AsignacionAlquiler asignacion = asignacionesAlquier.top();
            asignacionesAlquier.desapilar();

            Bicicleta bicicleta = asignacion.getBicicleta();
            Usuario usuario = asignacion.getUsuario();
            Estacion estacion = asignacion.getEstacion();

            usuario.setBicicleta(null);

            bicicleta.SetEstado(Bicicleta.Estado.DISPONIBLE);

            if (estacion.getBicicletas().cantElementos() < estacion.getCapacidad()) {
                estacion.getBicicletas().agregarOrdenado(bicicleta);
            }

            mensaje += bicicleta.getCodigo() + "#"
                    + usuario.getCedula() + "#"
                    + estacion.getNombre() + "|";
        }

        return Retorno.ok(mensaje);
    }

    @Override
    public Retorno obtenerUsuario(String cedula) {

        if (cedula == null || cedula.isBlank()) {
            return Retorno.error1();
        }

        if (cedula.length() != 8) {
            return Retorno.error2();
        }

        Usuario aux = new Usuario(cedula);
        Usuario usuarioBuscado = usuarios.obtenerPorObj(aux);

        if (usuarioBuscado == null) {
            return Retorno.error3();
        }

        String mensaje = usuarioBuscado.getNombre() + "#" + usuarioBuscado.getCedula();

        Retorno retorno = new Retorno(Retorno.Resultado.OK, mensaje);
        return retorno;
    }

    @Override
    public Retorno listarUsuarios() {

        String mensaje = "";

        for (int i = 0; i < usuarios.cantElementos(); i++) {
            Usuario u = usuarios.obtenerPorPos(i);

            mensaje += u.getNombre() + "#" + u.getCedula();

            if (i != usuarios.cantElementos() - 1) {
                mensaje += "|";
            }
        }

        return Retorno.ok(mensaje);
    }

    @Override
    public Retorno listarBicisEnDeposito() {
        return listarBicisEnDepositoRec(0);
    }

    private Retorno listarBicisEnDepositoRec(int indice) {

        // Caso base
        if (indice == bicicletasEnDeposito.cantElementos()) {
            return Retorno.ok("");
        }
        Bicicleta b = bicicletasEnDeposito.obtenerPorPos(indice);
        Retorno resto = listarBicisEnDepositoRec(indice + 1);

        if (b.getEstado() == Bicicleta.Estado.ALQUILADA) {
            return resto;
        }

        String actual = b.getCodigo() + "#" + b.getTipoBicicleta() + "#" + b.getEstado();

        if (!resto.getValorString().isBlank()) {
            actual += "|" + resto.getValorString();
        }

        return Retorno.ok(actual);
    }

    @Override
    public Retorno informaciónMapa(String[][] mapa) {
        int maxEstacionesFila = 0;

        for (int i = 0; i < mapa.length; i++) {
            int cantEstacionesFila = 0;
            for (int j = 0; j < mapa[i].length; j++) {
                if (!mapa[i][j].equals("0")) {
                    cantEstacionesFila++;
                }
            }
            if (cantEstacionesFila > maxEstacionesFila) {
                maxEstacionesFila = cantEstacionesFila;
            }
        }

        int maxEstacionesColumna = 0;
        int estacionesColumnaAnterior = 0;
        int estacionesConsecutivas = 0;
        boolean existenConsecutivas = false;

        for (int j = 0; j < mapa[0].length; j++) {
            int cantEstacionesColumna = 0;
            for (int i = 0; i < mapa.length; i++) {
                if (!mapa[i][j].equals("0")) {
                    cantEstacionesColumna++;
                }
            }

            if (cantEstacionesColumna > maxEstacionesColumna) {
                maxEstacionesColumna = cantEstacionesColumna;
            }

            if (cantEstacionesColumna > estacionesColumnaAnterior && !existenConsecutivas) {
                estacionesConsecutivas++;
            } else {
                estacionesConsecutivas = 0;
            }

            if (estacionesConsecutivas >= 3) {
                existenConsecutivas = true;
            }

            estacionesColumnaAnterior = cantEstacionesColumna;
        }

        String mensaje = "";

        if (maxEstacionesFila > maxEstacionesColumna) {
            mensaje += maxEstacionesFila + "#fila";
        } else if (maxEstacionesFila < maxEstacionesColumna) {
            mensaje += maxEstacionesColumna + "#columna";
        } else {
            mensaje += maxEstacionesFila + "#ambas";
        }

        if (existenConsecutivas) {
            mensaje += "|existe";
        } else {
            mensaje += "|no existe";
        }

        Retorno retorno = new Retorno(Retorno.Resultado.OK, mensaje);
        return retorno;
    }

    @Override
    public Retorno listarBicicletasDeEstacion(String nombreEstacion) {

        if (nombreEstacion == null || nombreEstacion.isBlank()) {
            return Retorno.error1();
        }

        String mensaje = "";

        Estacion aux = new Estacion(nombreEstacion.trim());
        Estacion estacionBuscada = estaciones.obtenerPorObj(aux);

        if (estacionBuscada == null) {
            return Retorno.error2();
        }

        ListaNodos<Bicicleta> listaBicicletas = estacionBuscada.getBicicletas();

        if (listaBicicletas.cantElementos() == 0) {
            return Retorno.ok("");
        }

        for (int i = 0; i < listaBicicletas.cantElementos(); i++) {
            Bicicleta bici = listaBicicletas.obtenerPorPos(i);
            mensaje += bici.getCodigo();

            if (i < listaBicicletas.cantElementos() - 1) {
                mensaje += "|";
            }

        }

        return Retorno.ok(mensaje);
    }

    @Override
    public Retorno estacionesConDisponibilidad(int n) {
        if (n <= 1) {
            return Retorno.error1();
        }

        int cantidad = 0;

        for (int i = 0; i < estaciones.cantElementos(); i++) {

            Estacion estacion = estaciones.obtenerPorPos(i);

            int disponibles = 0;

            for (int j = 0; j < estacion.getBicicletas().cantElementos(); j++) {
                Bicicleta b = estacion.getBicicletas().obtenerPorPos(j);
                if (b.getEstado() == Bicicleta.Estado.DISPONIBLE) {
                    disponibles++;
                }
            }

            if (disponibles > n) {
                cantidad++;
            }
        }

        return Retorno.ok(cantidad);
    }

    @Override
    public Retorno ocupacionPromedioXBarrio() {

        if (estaciones.cantElementos() == 0) {
            return Retorno.ok("");
        }

        String mensaje = "";

        ListaNodos<String> barrios = new ListaNodos<String>();

        for (int i = 0; i < estaciones.cantElementos(); i++) {
            Estacion estacion = estaciones.obtenerPorPos(i);
            String barrio = estacion.getBarrio();

            if (!barrios.existeElemento(barrio)) {
                barrios.agregarFinal(barrio);
            }
        }

        bubbleSortBarrios(barrios);

        for (int i = 0; i < barrios.cantElementos(); i++) {
            String barrio = barrios.obtenerPorPos(i);
            int capacidadTotal = 0;
            int bicicletasTotal = 0;

            for (int j = 0; j < estaciones.cantElementos(); j++) {
                Estacion estacion = estaciones.obtenerPorPos(j);

                if (estacion.getBarrio().equalsIgnoreCase(barrio)) {
                    capacidadTotal += estacion.getCapacidad();
                    int pos = 0;
                    while (pos < estacion.getBicicletas().cantElementos()) {
                        Bicicleta b = estacion.getBicicletas().obtenerPorPos(pos);
                        if (b.getEstado() == Bicicleta.Estado.DISPONIBLE) {
                            bicicletasTotal++;
                        }
                        pos++;
                    }
                }
            }

            int porcentaje = 0;

            if (capacidadTotal > 0) {
                porcentaje = Math.round((bicicletasTotal * 100f) / capacidadTotal);
            }

            mensaje += barrio + "#" + porcentaje;

            if (i < barrios.cantElementos() - 1) {
                mensaje += "|";
            }
        }

        return Retorno.ok(mensaje);
    }

    private void bubbleSortBarrios(ListaNodos<String> lista) {
        int n = lista.cantElementos();
        boolean huboIntercambio;

        for (int i = 0; i < n - 1; i++) {
            huboIntercambio = false;

            for (int j = 0; j < n - 1 - i; j++) {
                String a = lista.obtenerPorPos(j);
                String b = lista.obtenerPorPos(j + 1);

                if (a.compareToIgnoreCase(b) > 0) {
                    lista.intercambiar(j, j + 1);
                    huboIntercambio = true;
                }
            }

            if (!huboIntercambio) {
                break;
            }
        }
    }

    @Override
    public Retorno rankingTiposPorUso() {

        ListaNodos<String> tipos = new ListaNodos<>();
        ListaNodos<Integer> cantidades = new ListaNodos<>();

        tipos.agregarFinal("ELECTRICA");
        cantidades.agregarFinal(0);

        tipos.agregarFinal("MOUNTAIN");
        cantidades.agregarFinal(0);

        tipos.agregarFinal("URBANA");
        cantidades.agregarFinal(0);

        Pila<AsignacionAlquiler> aux = new Pila<>();

        while (!asignacionesAlquier.esVacia()) {
            AsignacionAlquiler asig = asignacionesAlquier.top();
            asignacionesAlquier.desapilar();
            aux.apilar(asig);

            String tipo = asig.getBicicleta().getTipoBicicleta();
            int pos = buscarTipoBici(tipos, tipo);

            if (pos == -1) {
                tipos.agregarFinal(tipo);
                cantidades.agregarFinal(1);
            } else {
                int actual = cantidades.obtenerPorPos(pos);
                cantidades.setDatoEnPos(pos, actual + 1);
            }
        }

        while (!aux.esVacia()) {
            asignacionesAlquier.apilar(aux.top());
            aux.desapilar();
        }

        bubbleSortTiposBici(tipos, cantidades);

        String mensaje = "";
        for (int i = 0; i < tipos.cantElementos(); i++) {
            mensaje += tipos.obtenerPorPos(i) + "#" + cantidades.obtenerPorPos(i);

            if (i < tipos.cantElementos() - 1) {
                mensaje += "|";
            }
        }

        return Retorno.ok(mensaje);
    }

    private int buscarTipoBici(ListaNodos<String> tipos, String tipo) {
        for (int i = 0; i < tipos.cantElementos(); i++) {
            if (tipos.obtenerPorPos(i).equalsIgnoreCase(tipo)) {
                return i;
            }
        }
        return -1;
    }

    private void bubbleSortTiposBici(ListaNodos<String> tipos, ListaNodos<Integer> cantidades) {

        int n = tipos.cantElementos();
        boolean intercambio;

        for (int i = 0; i < n - 1; i++) {
            intercambio = false;

            for (int j = 0; j < n - 1 - i; j++) {

                int cantA = cantidades.obtenerPorPos(j);
                int cantB = cantidades.obtenerPorPos(j + 1);

                boolean deboIntercambiar = false;

                if (cantA < cantB) {
                    deboIntercambiar = true;
                } else if (cantA == cantB) {
                    String tipoA = tipos.obtenerPorPos(j);
                    String tipoB = tipos.obtenerPorPos(j + 1);

                    if (tipoA.compareToIgnoreCase(tipoB) > 0) {
                        deboIntercambiar = true;
                    }
                }

                if (deboIntercambiar) {
                    tipos.intercambiar(j, j + 1);
                    cantidades.intercambiar(j, j + 1);
                    intercambio = true;
                }
            }

            if (!intercambio) {
                break;
            }
        }
    }

    @Override
    public Retorno usuariosEnEspera(String nombreEstacion) {

        if (nombreEstacion == null || nombreEstacion.isBlank()) {
            return Retorno.error1();
        }

        Estacion aux = new Estacion(nombreEstacion.trim());
        Estacion estacionBuscada = estaciones.obtenerPorObj(aux);

        if (estacionBuscada == null) {
            return Retorno.error2();
        }

        Cola<Usuario> cola = estacionBuscada.getUsuariosEnEspera();

        String mensaje = "";

        for (int i = 0; i < cola.cantElementos(); i++) {
            Usuario u = cola.obtenerPorPos(i);
            mensaje += u.getCedula();

            if (i < cola.cantElementos() - 1) {
                mensaje += "|";
            }
        }

        return Retorno.ok(mensaje);
    }

    @Override
    public Retorno usuarioMayor() {

        //Si no hay alquileres, pero sí usuarios, se devuelve la CI menor
        if (asignacionesAlquier.esVacia()) {

            if (usuarios.cantElementos() == 0) {
                return Retorno.ok("");
            }

            Usuario menor = usuarios.obtenerPorPos(0);

            for (int i = 1; i < usuarios.cantElementos(); i++) {
                Usuario u = usuarios.obtenerPorPos(i);

                int ciU = Integer.parseInt(u.getCedula());
                int ciMenor = Integer.parseInt(menor.getCedula());

                if (ciU < ciMenor) {
                    menor = u;
                }
            }

            return Retorno.ok(menor.getCedula());
        }

        // Sí hay alquileres 
        ListaNodos<Usuario> listaUsuarios = new ListaNodos<>();
        ListaNodos<Integer> listaCantidades = new ListaNodos<>();

        Pila<AsignacionAlquiler> aux = new Pila<>();

        // Contar alquileres por usuario
        while (!asignacionesAlquier.esVacia()) {
            AsignacionAlquiler asig = asignacionesAlquier.top();
            asignacionesAlquier.desapilar();
            aux.apilar(asig);

            Usuario usuario = asig.getUsuario();

            int pos = -1;
            for (int i = 0; i < listaUsuarios.cantElementos(); i++) {
                if (listaUsuarios.obtenerPorPos(i).equals(usuario)) {
                    pos = i;
                    break;
                }
            }

            if (pos == -1) {
                listaUsuarios.agregarFinal(usuario);
                listaCantidades.agregarFinal(1);
            } else {
                int actual = listaCantidades.obtenerPorPos(pos);
                listaCantidades.setDatoEnPos(pos, actual + 1);
            }
        }

        while (!aux.esVacia()) {
            asignacionesAlquier.apilar(aux.top());
            aux.desapilar();
        }

        if (listaUsuarios.cantElementos() == 0) {
            return Retorno.ok("");
        }

        Usuario mejorUsuario = null;
        int max = Integer.MIN_VALUE;

        for (int i = 0; i < listaUsuarios.cantElementos(); i++) {
            Usuario usuario = listaUsuarios.obtenerPorPos(i);
            int cant = listaCantidades.obtenerPorPos(i);

            if (cant > max) {
                max = cant;
                mejorUsuario = usuario;
            } else if (cant == max) {
                int ciActual = Integer.parseInt(usuario.getCedula());
                int ciMejor = Integer.parseInt(mejorUsuario.getCedula());

                if (ciActual < ciMejor) {
                    mejorUsuario = usuario;
                }
            }
        }

        return Retorno.ok(mejorUsuario.getCedula());
    }

}
