package br.com.equipe10.ponto.service;

import br.com.equipe10.ponto.dto.JornadaRequest;
import br.com.equipe10.ponto.dto.JornadaResponse;
import br.com.equipe10.ponto.exception.RecursoNaoEncontradoException;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.repository.JornadaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JornadaServiceTest {

    @Mock
    private JornadaRepository jornadaRepository;

    @InjectMocks
    private JornadaService jornadaService;

    @Test
    void listarRetornaTodasAsJornadas() {
        Jornada jornada1 = new Jornada();
        Jornada jornada2 = new Jornada();

        when(jornadaRepository.findAll()).thenReturn(List.of(jornada1, jornada2));

        List<JornadaResponse> resultado = jornadaService.listar();

        assertEquals(2, resultado.size());
    }

    @Test
    void buscarPorIdExistenteRetornaJornada() {
        Jornada jornada = new Jornada();
        jornada.setId(1L);
        when(jornadaRepository.findById(1L)).thenReturn(Optional.of(jornada));

        JornadaResponse resultado = jornadaService.buscarPorId(1L);

        assertEquals(1L, resultado.id());
    }

    @Test
    void buscarPorIdInexistenteLancaExcecao() {
        when(jornadaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> jornadaService.buscarPorId(99L));

    }

    @Test
    void criarSalvaJornada(){
        JornadaRequest request = new JornadaRequest("Jornada padrão", LocalTime.of(8,0), LocalTime.of(17,0), 480, 60, 5);
        when(jornadaRepository.save(any(Jornada.class))).thenAnswer(i -> i.getArgument(0));
        JornadaResponse resultado = jornadaService.criar(request);
        assertEquals("Jornada padrão", resultado.descricao());
        verify(jornadaRepository).save(any(Jornada.class));
    }

    @Test
    void atualizarAlteraDadosDaJornada() {
        Jornada jornada = new Jornada();
        jornada.setId(1L);
        when(jornadaRepository.findById(1L)).thenReturn(Optional.of(jornada));
        JornadaRequest jornadaRequest = new JornadaRequest("Jornada atualizada", LocalTime.of(9,0), LocalTime.of(18,0), 480, 60, 5);
        JornadaResponse resultado = jornadaService.atualizar(1L, jornadaRequest);
        assertEquals("Jornada atualizada", resultado.descricao());
    }

}