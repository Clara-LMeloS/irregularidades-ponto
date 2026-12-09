package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.exception.RegraNegocioException;
import br.com.equipe10.ponto.model.Colaborador;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.ColaboradorRepository;
import br.com.equipe10.ponto.repository.JornadaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** RN01: matrícula e CPF são únicos. */
class ColaboradorServiceTest {

    private static final String CPF = "12345678901";

    private final ColaboradorRepository repository = mock(ColaboradorRepository.class);
    private final JornadaRepository jornadas = mock(JornadaRepository.class);
    private final ColaboradorService service = new ColaboradorService(repository, jornadas);

    private final ColaboradorRequest request =
            new ColaboradorRequest("Ana Teste", "A001", CPF, "ana@empresa.com", "Analista", "TI", 1L);

    @BeforeEach
    void preparar() {
        Jornada jornada = new Jornada();
        jornada.setId(1L);
        when(jornadas.findById(1L)).thenReturn(Optional.of(jornada));
        when(repository.save(any(Colaborador.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Colaborador anaCadastrada() {
        Colaborador ana = new Colaborador();
        ana.setId(7L);
        ana.setNome("Ana Antiga");
        ana.setMatricula("A001");
        ana.setCpf(CPF);
        when(repository.findById(7L)).thenReturn(Optional.of(ana));
        return ana;
    }

    @Test
    void rn01CpfRepetidoEhBloqueado() {
        when(repository.existsByCpf(CPF)).thenReturn(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.criar(request));

        assertTrue(erro.getMessage().contains("CPF"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn01MatriculaRepetidaEhBloqueada() {
        when(repository.existsByMatricula("A001")).thenReturn(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class, () -> service.criar(request));

        assertTrue(erro.getMessage().contains("Matrícula"));
        verify(repository, never()).save(any());
    }

    @Test
    void rn01EditarMantendoOProprioCpfEhPermitido() {
        anaCadastrada();
        // o CPF e a matrícula existem no banco, mas são dela mesma
        when(repository.existsByCpf(CPF)).thenReturn(true);
        when(repository.existsByMatricula("A001")).thenReturn(true);

        assertEquals("Ana Teste", service.atualizar(7L, request).nome());
    }
}
