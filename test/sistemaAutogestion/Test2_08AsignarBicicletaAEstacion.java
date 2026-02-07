package sistemaAutogestion;

import dominio.Bicicleta;
import dominio.Estacion;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Test2_08AsignarBicicletaAEstacion {

    private Retorno retorno;
    private final IObligatorio s = new Sistema();

    @Before
    public void setUp() {
        s.crearSistemaDeGestion();

        // Bicis en depósito
        s.registrarBicicleta("ABC111", "URBANA");
        s.registrarBicicleta("XYZ222", "MOUNTAIN");
        s.registrarBicicleta("EEE333", "ELECTRICA");

        // Estaciones válidas
        s.registrarEstacion("Centro", "Centro", 2);
        s.registrarEstacion("Pocitos", "Pocitos", 1);
    }

    // ───────────────────────────────────────────────────────────────
    // ERROR 1: parámetros null o vacíos
    // ───────────────────────────────────────────────────────────────
    @Test
    public void asignarBicicletaError01() {
        retorno = s.asignarBicicletaAEstacion("", "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.asignarBicicletaAEstacion(null, "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.asignarBicicletaAEstacion("ABC111", "");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.asignarBicicletaAEstacion("ABC111", "   ");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());
    }

    // ───────────────────────────────────────────────────────────────
    // ERROR 2: bici no existe o no está disponible
    // ───────────────────────────────────────────────────────────────
    @Test
    public void asignarBicicletaError02() {

        // Bici inexistente
        retorno = s.asignarBicicletaAEstacion("ZZZ999", "Centro");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());

        // Poner bici en ALQUILADA para que NO esté DISPONIBLE
        Bicicleta aux = new Bicicleta("XYZ222");
        Bicicleta buscada = ((Sistema) s).getBicicletas().darElemento(aux);
        buscada.SetEstado(Bicicleta.Estado.ALQUILADA);

        retorno = s.asignarBicicletaAEstacion("XYZ222", "Centro");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());
    }

    // ───────────────────────────────────────────────────────────────
    // ERROR 3: estación no existe
    // ───────────────────────────────────────────────────────────────
    @Test
    public void asignarBicicletaError03() {
        retorno = s.asignarBicicletaAEstacion("ABC111", "NoExiste");
        assertEquals(Retorno.Resultado.ERROR_3, retorno.getResultado());
    }

    // ───────────────────────────────────────────────────────────────
    // ERROR 4: estación llena
    // ───────────────────────────────────────────────────────────────
    @Test
    public void asignarBicicletaError04() {
        // La estación Pocitos tiene capacidad 1 → la llenamos
        s.asignarBicicletaAEstacion("ABC111", "Pocitos");

        // Intentamos asignar otra
        retorno = s.asignarBicicletaAEstacion("XYZ222", "Pocitos");
        assertEquals(Retorno.Resultado.ERROR_4, retorno.getResultado());
    }

    // ───────────────────────────────────────────────────────────────
    // OK: asigna correctamente una bici disponible a una estación con lugar
    // ───────────────────────────────────────────────────────────────
    @Test
    public void asignarBicicletaOk() {
        retorno = s.asignarBicicletaAEstacion("ABC111", "Centro");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
    }
}
