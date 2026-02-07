package sistemaAutogestion;

import static org.junit.Assert.assertEquals;

import dominio.Usuario;
import org.junit.Before;
import org.junit.Test;

public class Test3_10UsuariosConMayorCantidadAlquileres {

    private IObligatorio s;

    @Before
    public void setUp() {
        s = new Sistema();
        s.crearSistemaDeGestion();
    }

    // ===================== CASOS =====================

    @Test
    public void ok_SinUsuarios_RetornaVacio() {
        Retorno r = s.usuarioMayor();
        assertEquals(Retorno.Resultado.OK, r.getResultado());
        assertEquals("", r.getValorString());
    }

    @Test
    public void ok_TodosConMismaCantidad_EligeCedulaMenor() {
        // Todos con 0 alquileres -> cédula menor gana
        String c1 = "01234567"; // menor
        String c2 = "12345678";
        String c3 = "22345678";

        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c2, "B").getResultado());
        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c3, "C").getResultado());
        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c1, "A").getResultado());

        Retorno r = s.usuarioMayor();
        assertEquals(Retorno.Resultado.OK, r.getResultado());
        assertEquals(c1, r.getValorString());
    }

    @Test
    public void ok_DesempataPorCantidad_yLuegoPorCedula() {

        // Cedulas
        String c1 = "20000001"; 
        String c2 = "20000002"; 
        String c3 = "20000003";

        // Registrar usuarios
        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c1, "U1").getResultado());
        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c2, "U2").getResultado());
        assertEquals(Retorno.Resultado.OK, s.registrarUsuario(c3, "U3").getResultado());

        // Registrar estación
        assertEquals(Retorno.Resultado.OK, s.registrarEstacion("E1", "Centro", 200).getResultado());

        // Registrar una bici "reusable"
        assertEquals(Retorno.Resultado.OK, s.registrarBicicleta("B00001", "URBANA").getResultado());

        // ---- Simular alquileres reales ----
        // c1 = 3 alquileres
        for (int i = 0; i < 3; i++) {
            s.asignarBicicletaAEstacion("B00001", "E1");
            s.alquilarBicicleta(c1, "E1");
            s.devolverBicicleta(c1, "E1");
        }

        // c2 = 5 alquileres
        for (int i = 0; i < 5; i++) {
            s.asignarBicicletaAEstacion("B00001", "E1");
            s.alquilarBicicleta(c2, "E1");
            s.devolverBicicleta(c2, "E1");
        }

        // c3 = 5 alquileres
        for (int i = 0; i < 5; i++) {
            s.asignarBicicletaAEstacion("B00001", "E1");
            s.alquilarBicicleta(c3, "E1");
            s.devolverBicicleta(c3, "E1");
        }

        // c2 y c3 empatan → gana cedula menor: c2
        Retorno r = s.usuarioMayor();
        assertEquals(Retorno.Resultado.OK, r.getResultado());
        assertEquals(c2, r.getValorString());
    }
}
