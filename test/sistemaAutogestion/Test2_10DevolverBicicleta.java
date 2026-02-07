package sistemaAutogestion;

import dominio.Bicicleta;
import dominio.Usuario;
import dominio.Estacion;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Test2_10DevolverBicicleta {

    private Retorno retorno;
    private final IObligatorio s = new Sistema();

    @Before
    public void setUp() {
        s.crearSistemaDeGestion();

        // Usuarios
        s.registrarUsuario("11111111", "Juan");
        s.registrarUsuario("22222222", "Ana");
        s.registrarUsuario("33333333", "Luis");

        // Estación con capacidad 1 para probar cola de anclaje
        s.registrarEstacion("Centro", "Centro", 1);
        s.registrarEstacion("Pocitos", "Pocitos", 2);

        // Bicicletas
        s.registrarBicicleta("ABC001", "URBANA");
        s.registrarBicicleta("ABC002", "URBANA");

        // Se asigna bici a Centro
        s.asignarBicicletaAEstacion("ABC001", "Centro");

        // Juan alquila la única bici del Centro
        s.alquilarBicicleta("11111111", "Centro");
    }

    // ---------------------------
    // ERROR 1: parámetros inválidos
    // ---------------------------
    @Test
    public void devolverBiciError01() {
        retorno = s.devolverBicicleta("", "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.devolverBicicleta(null, "Centro");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.devolverBicicleta("11111111", "");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.devolverBicicleta("11111111", null);
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());
    }

    // ---------------------------
    // ERROR 2: usuario inexistente o sin bici alquilada
    // ---------------------------
    @Test
    public void devolverBiciError02() {
        // Usuario inexistente
        retorno = s.devolverBicicleta("99999999", "Centro");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());

        // Usuario existe pero NO tiene bici alquilada
        retorno = s.devolverBicicleta("22222222", "Centro");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());
    }

    // ---------------------------
    // ERROR 3: estación destino inexistente
    // ---------------------------
    @Test
    public void devolverBiciError03() {
        retorno = s.devolverBicicleta("11111111", "NoExiste");
        assertEquals(Retorno.Resultado.ERROR_3, retorno.getResultado());
    }

    // ---------------------------
    // OK: caso normal → ancla correctamente
    // ---------------------------
    @Test
    public void devolverBiciOkNormal() {
        retorno = s.devolverBicicleta("11111111", "Pocitos");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
    }

    // ---------------------------
    // OK: sin espacio → va a cola de anclaje
    // ---------------------------
    @Test
    public void devolverBiciOkColaDeAnclaje() {

        // Centro tiene capacidad 1 — la llenamos nuevamente
        s.asignarBicicletaAEstacion("ABC002", "Centro");

        // Ahora Juan no puede anclar porque no hay espacio
        retorno = s.devolverBicicleta("11111111", "Centro");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());

        // Usuario Juan debe estar ahora en colaDeAnclaje
        Estacion estacion = ((Sistema) s).getEstaciones().obtenerPorObj(new Estacion("Centro"));
        assertEquals(1, estacion.getColaDeAnclaje().cantElementos());
    }

    // ---------------------------
    // OK: entrega directa a usuario en espera
    // ---------------------------
    @Test
    public void devolverBiciOkEntregaDirectaAUsuarioEnEspera() {

        // Luis queda en espera de alquiler
        s.alquilarBicicleta("33333333", "Pocitos"); // NO hay bicis, queda en espera

        // Asignamos bici 002 a Pocitos para devolverla ahí
        s.asignarBicicletaAEstacion("ABC002", "Pocitos");

        // Juan devuelve su bicicleta en Pocitos
        retorno = s.devolverBicicleta("11111111", "Pocitos");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());

        // Luis debería haber recibido automáticamente la bici
        Usuario luis = ((Sistema) s).getUsuarios().obtenerPorObj(new Usuario("33333333"));

        assertNotNull(luis.getBicicleta());
        assertEquals("URBANA", luis.getBicicleta().getTipoBicicleta());
        assertEquals(Bicicleta.Estado.ALQUILADA, luis.getBicicleta().getEstado());
    }
}
