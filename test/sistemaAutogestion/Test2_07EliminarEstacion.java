package sistemaAutogestion;

import dominio.Bicicleta;
import dominio.Estacion;
import dominio.Usuario;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class Test2_07EliminarEstacion {

    private Retorno retorno;
    private final IObligatorio s = new Sistema();

    @Before
    public void setUp() {
        s.crearSistemaDeGestion();

        // Estaciones iniciales
        s.registrarEstacion("Plaza","Centro", 5);
        s.registrarEstacion("Edificio","Centro", 3);
        s.registrarEstacion("Parque","Centro", 4);

        // Bicicletas para usar en test de error 3
        s.registrarBicicleta("ABC123", "URBANA");
        s.registrarBicicleta("XYZ999", "MOUNTAIN");

        // Usuarios para poder probar colas
        s.registrarUsuario("Juan", "12345678");
        s.registrarUsuario("Ana", "87654321");
    }

    // ---------------------------------------------------------
    // OK
    // ---------------------------------------------------------
    @Test
    public void eliminarEstacionOK() {
        // "Parque" no tiene bicis ni colas ni reservas
        retorno = s.eliminarEstacion("Parque");
        assertEquals(Retorno.Resultado.OK, retorno.getResultado());
    }

    // ---------------------------------------------------------
    // ERROR 1 – nombre null o vacío
    // ---------------------------------------------------------
    @Test
    public void eliminarEstacionError01() {
        retorno = s.eliminarEstacion("");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.eliminarEstacion("   ");
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());

        retorno = s.eliminarEstacion(null);
        assertEquals(Retorno.Resultado.ERROR_1, retorno.getResultado());
    }

    // ---------------------------------------------------------
    // ERROR 2 – estación no existe
    // ---------------------------------------------------------
    @Test
    public void eliminarEstacionError02() {
        retorno = s.eliminarEstacion("NoExiste");
        assertEquals(Retorno.Resultado.ERROR_2, retorno.getResultado());
    }

    // ---------------------------------------------------------
    // ERROR 3 – estación tiene bicicletas ancladas
    // ---------------------------------------------------------
    @Test
    public void eliminarEstacionError03_BicisAncladas() {
        // Anclar bicicleta en "Plaza"
        s.asignarBicicletaAEstacion("ABC123", "Plaza");

        retorno = s.eliminarEstacion("Plaza");
        assertEquals(Retorno.Resultado.ERROR_3, retorno.getResultado());
    }

    // ---------------------------------------------------------
    // ERROR 3 – estación tiene cola de espera
    // ---------------------------------------------------------
    @Test
    public void eliminarEstacionError03_ColaPendiente() {
        // Llenamos la estación "Centro" para disparar cola
        s.asignarBicicletaAEstacion("ABC123", "Edificio");
        s.asignarBicicletaAEstacion("XYZ999", "Edificio");

        s.alquilarBicicleta("DEF456", "Edificio"); 

        // Un usuario intenta alquilar y queda en cola de espera
        s.alquilarBicicleta("12345678", "Edificio"); 

        retorno = s.eliminarEstacion("Edificio");
        assertEquals(Retorno.Resultado.ERROR_3, retorno.getResultado());
    }
}
