package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Gerador de Senhas")
class MainTest {

    @Test
    @DisplayName("Senha: conta cada tipo de caractere corretamente")
    void senhaContaCaracteresCorretamente() {
        Senha s = new Senha("Abc1@xyz");
        assertEquals("Abc1@xyz", s.getValor());
        assertEquals(1, s.getMaiusculas());
        assertEquals(5, s.getMinusculas());
        assertEquals(1, s.getNumeros());
        assertEquals(1, s.getSimbolos());
    }

    @Test
    @DisplayName("Senha: retorna zero para tipos ausentes")
    void senhaRetornaZeroParaTiposAusentes() {
        Senha s = new Senha("12345678");
        assertEquals(0, s.getMaiusculas());
        assertEquals(0, s.getMinusculas());
        assertEquals(0, s.getSimbolos());
    }

    // ── Grupo ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Grupo: porCodigo retorna o grupo correto")
    void grupoPorCodigoValido() {
        assertEquals(Grupo.MAIUSCULAS, Grupo.porCodigo(1));
        assertEquals(Grupo.MINUSCULAS, Grupo.porCodigo(2));
        assertEquals(Grupo.NUMEROS,    Grupo.porCodigo(3));
        assertEquals(Grupo.SIMBOLOS,   Grupo.porCodigo(4));
    }

    @Test
    @DisplayName("Grupo: porCodigo retorna null para código inválido")
    void grupoPorCodigoInvalido() {
        assertNull(Grupo.porCodigo(0));
        assertNull(Grupo.porCodigo(99));
        assertNull(Grupo.porCodigo(-1));
    }

    @Test
    @DisplayName("Grupo: pools têm o tamanho correto")
    void grupoPoolTamanhoCorreto() {
        assertEquals(26, Grupo.MAIUSCULAS.getPool().length());
        assertEquals(26, Grupo.MINUSCULAS.getPool().length());
        assertEquals(10, Grupo.NUMEROS.getPool().length());
        assertEquals(10, Grupo.SIMBOLOS.getPool().length());
    }

    // ── RegraSemTriploConsecutivo ─────────────────────────────────────────────

    @ParameterizedTest(name = "rejeita \"{0}\"")
    @DisplayName("RegraSemTriploConsecutivo: rejeita 3 iguais consecutivos")
    @ValueSource(strings = {"xaaax", "x111x", "x@@@x", "aaabcd", "abcaaa"})
    void regraTriploRejeita(String senha) {
        assertFalse(new RegraSemTriploConsecutivo().valida(senha));
    }

    @ParameterizedTest(name = "aceita \"{0}\"")
    @DisplayName("RegraSemTriploConsecutivo: aceita sem triplo consecutivo")
    @ValueSource(strings = {"Ab1@Cd2", "xaax", "aabbcc", "", "ab"})
    void regraTriploAceita(String senha) {
        assertTrue(new RegraSemTriploConsecutivo().valida(senha));
    }

    @ParameterizedTest(name = "rejeita \"{0}\"")
    @DisplayName("RegraSemSequenciaNumerica: rejeita sequências numéricas")
    @ValueSource(strings = {"x123x", "x789x", "x321x", "x987x", "x456x", "x654x"})
    void regraSequenciaRejeita(String senha) {
        assertFalse(new RegraSemSequenciaNumerica().valida(senha));
    }

    @ParameterizedTest(name = "aceita \"{0}\"")
    @DisplayName("RegraSemSequenciaNumerica: aceita sem sequência numérica")
    @ValueSource(strings = {"x135x", "a1b2c3", "x11x", "abcdef", "x159x"})
    void regraSequenciaAceita(String senha) {
        assertTrue(new RegraSemSequenciaNumerica().valida(senha));
    }

    @Test
    @DisplayName("Gerador: senha tem o tamanho exato solicitado")
    void geradorTamanhoCorreto() {
        Gerador gerador = new Gerador();
        List<Grupo> grupos = List.of(Grupo.MAIUSCULAS, Grupo.NUMEROS);
        for (int tamanho = 8; tamanho <= 32; tamanho++)
            assertEquals(tamanho, gerador.gerar(tamanho, grupos).getValor().length());
    }

    @Test
    @DisplayName("Gerador: contém ao menos 1 caractere de cada grupo obrigatório")
    void geradorGaranteGruposObrigatorios() {
        Gerador gerador = new Gerador();
        List<Grupo> grupos = List.of(Grupo.MAIUSCULAS, Grupo.MINUSCULAS, Grupo.NUMEROS, Grupo.SIMBOLOS);
        Senha senha = gerador.gerar(8, grupos);
        assertTrue(senha.getMaiusculas() >= 1);
        assertTrue(senha.getMinusculas() >= 1);
        assertTrue(senha.getNumeros()    >= 1);
        assertTrue(senha.getSimbolos()   >= 1);
    }

    @Test
    @DisplayName("Gerador: 100 senhas geradas passam em todas as regras")
    void geradorSenhasPassamNasRegras() {
        Gerador gerador = new Gerador();
        List<Grupo> grupos = List.of(Grupo.MAIUSCULAS, Grupo.NUMEROS);
        RegraSemTriploConsecutivo r1 = new RegraSemTriploConsecutivo();
        RegraSemSequenciaNumerica r2 = new RegraSemSequenciaNumerica();
        for (int i = 0; i < 100; i++) {
            String valor = gerador.gerar(16, grupos).getValor();
            assertTrue(r1.valida(valor), "Falhou no triplo: " + valor);
            assertTrue(r2.valida(valor), "Falhou na sequência: " + valor);
        }
    }

    @Test
    @DisplayName("Gerador: 2 grupos obrigatórios garantidos na senha")
    void geradorDoisGruposObrigatorios() {
        Gerador gerador = new Gerador();
        List<Grupo> grupos = List.of(Grupo.MAIUSCULAS, Grupo.SIMBOLOS);
        Senha senha = gerador.gerar(8, grupos);
        assertTrue(senha.getMaiusculas() >= 1);
        assertTrue(senha.getSimbolos()   >= 1);
    }
}