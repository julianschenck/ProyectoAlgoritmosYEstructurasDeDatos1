package sistemaAutogestion;

import dominio.Bicicleta;
import dominio.Usuario;
import dominio.Estacion;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Test2_11DeshacerUltimosRetiros {

    private Retorno retorno;
    private final IObligatorio s = new Sistema();

    @Before
    public void setUp() {
        s.crearSistemaDeGestion();

        s.registrarUsuario("11111111", "Juan");
        s.registrarUsuario("22222222", "Ana");

        s.registrarEstacion("Centro", "Centro", 3);

        s.registrarBicicleta("A1", "URBANA");
        s.registrarBicicleta("A2", "URBANA");
        s.registrarBicicleta("A3", "URBANA");

        s.asignarBicicletaAEstacion("A1", "Centro");
        s.asignarBicicletaAEstacion("A2", "Centro");
        s.asignarBicicletaAEstacion("A3", "Centro");

        // Juan alquila A1 (se apila)
        s.alquilarBicicleta("11111111", "Centro");
        s.devolverBicicleta("11111111", "Centro"); // A1 vuelve a la estación

        // Ana alquila A2 (se apila)
        s.alquilarBicicleta("22222222", "Centro");
        s.devolverBicicleta("22222222", "Centro"); // A2 vuelve a la estación

        // Juan alquila A3 (se apila)
        s.alquilarBicicleta("11111111", "Centro");
    }

    // ----------------------------
    // ERROR 1: n <= 0
    // ----------------------------
    @Test
    public void deshacerError01() {
        retorno = s.deshacerUltimosRetiros(0);
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.deshacerUltimosRetiros(-2);
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());
    }

    // ----------------------------
    // OK: deshacer 1 retiro
    // ----------------------------
    @Test
    public void deshacerUnoOk() {
        retorno = s.deshacerUltimosRetiros(1);

        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
        assertEquals("A3#11111111#Centro|", retorno.getValorString());
    }

    // ----------------------------
    // OK: deshacer 2 retiros
    // ----------------------------
    @Test
    public void deshacerDosOk() {
        retorno = s.deshacerUltimosRetiros(2);

        assertEquals(Retorno.Resultado.OK, retorno.getResultado());

        String esperado
                = "A3#11111111#Centro|"
                + "A2#22222222#Centro|";

        assertEquals(esperado, retorno.getValorString());
    }

    // ----------------------------
    // OK: deshacer más de lo que hay
    // ----------------------------
    @Test
    public void deshacerMasDeLoQueHayOk() {
        retorno = s.deshacerUltimosRetiros(10);

        assertEquals(Retorno.Resultado.OK, retorno.getResultado());

        String esperado
                = "A3#11111111#Centro|"
                + "A2#22222222#Centro|"
                + "A1#11111111#Centro|";

        assertEquals(esperado, retorno.getValorString());
    }
}
