package sistemaAutogestion;

import dominio.Bicicleta;
import dominio.Usuario;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Test2_09AlquilarBicicleta {

    private Retorno retorno;
    private final IObligatorio s = new Sistema();

    @Before
    public void setUp() {
        s.crearSistemaDeGestion();

        // Usuarios
        s.registrarUsuario("12345678", "Juan");
        s.registrarUsuario("87654321", "Ana");

        // Estaciones
        s.registrarEstacion("Centro", "Centro", 2);
        s.registrarEstacion("Pocitos", "Pocitos", 1);

        // Bicis en depósito
        s.registrarBicicleta("ABC111", "URBANA");
        s.registrarBicicleta("XYZ222", "ELECTRICA");

        // Asignamos una bici a Centro
        s.asignarBicicletaAEstacion("ABC111", "Centro");
    }

    // ERROR 1: parámetros inválidos
    @Test
    public void alquilarBicicletaError01() {
        retorno = s.alquilarBicicleta("", "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.alquilarBicicleta(null, "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.alquilarBicicleta("12345678", "");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.alquilarBicicleta("12345678", "   ");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());
    }

    // ERROR 2: usuario inexistente
    @Test
    public void alquilarBicicletaError02() {
        retorno = s.alquilarBicicleta("99999999", "Centro");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());
    }

    // ERROR 3: estación inexistente
    @Test
    public void alquilarBicicletaError03() {
        retorno = s.alquilarBicicleta("12345678", "NoExiste");
        assertEquals(Retorno.Resultado.ERROR_3, retorno.getResultado());
    }

    // OK: hay bicicleta disponible
    @Test
    public void alquilarBicicletaOkConDisponibilidad() {
        retorno = s.alquilarBicicleta("12345678", "Centro");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
    }

    // OK: no hay bicis → usuario entra en cola de espera
    @Test
    public void alquilarBicicletaOkSinDisponibilidad() {
        // Centro ya tenía 1 bici → la alquila Ana
        s.alquilarBicicleta("87654321", "Centro");

        // Ahora Juan intenta alquilar → debe ir a cola de espera
        retorno = s.alquilarBicicleta("12345678", "Centro");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
    }
}
