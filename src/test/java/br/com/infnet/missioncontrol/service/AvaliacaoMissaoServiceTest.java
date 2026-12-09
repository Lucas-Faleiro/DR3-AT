package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {
    @InjectMocks
    private AvaliacaoMissaoService service;

    @Mock
    MissaoService missaoService;

    @ParameterizedTest
    @DisplayName("Deve lançar exceção caso o id seja nulo, zero ou negativo")
    @NullSource
    @ValueSource(longs = {0, -1})
    public void reprovarCasoIdNaoSejaValido(Long id) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.avaliar(id));

        assertEquals("O ID da missão deve ser positivo", exception.getMessage());
        verifyNoInteractions(missaoService);
    }

    @Test
    @DisplayName("Deve lançar uma exceção caso a missão não exista buscando pelo ID")
    public void reprovarCasoMissaoNaoExista() {
        when(missaoService.buscarPeloId(1L)).thenReturn(null);

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> service.avaliar(1L));

        assertEquals("Missão não encontrada", exception.getMessage());
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Deve retornar uma resposta dizendo que não está planejada")
    public void reprovarPorMissaoNaoPlanejada() {
        Missao missao = criarMissao("Aurora Lunar", Year.now().getValue() + 1, StatusMissao.EM_ANDAMENTO);
        missao.setTripulantes(List.of("Ana", "Lin"));

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse avaliacaoResponse = service.avaliar(1L);

        assertEquals(new AvaliacaoMissaoResponse(1L, false,
                "A missão precisa estar planejada"), avaliacaoResponse);
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @ParameterizedTest
    @DisplayName("Deve retornar uma resposta dizendo que precisa de pelo menos um tripulante")
    @NullAndEmptySource
    public void reprovarPorFaltaDeTripulante(List<String> tripulantes) {
        Missao missao = criarMissao("Aurora Lunar", Year.now().getValue(), StatusMissao.PLANEJADA);
        missao.setTripulantes(tripulantes);

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse avaliacaoMissaoResponse = service.avaliar(1L);

        assertEquals(new AvaliacaoMissaoResponse(1L, false,
                "A missão precisa ter ao menos um tripulante"), avaliacaoMissaoResponse);
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @ParameterizedTest
    @DisplayName("Deve retornar uma resposta dizendo que o ano de lançamento não pode estar no passado")
    @NullSource
    @ValueSource(ints = 2025)
    public void reprovarPorAnoInvalido(Integer ano) {
        Missao missao = criarMissao("Aurora Lunar", ano, StatusMissao.PLANEJADA);
        missao.setTripulantes(List.of("Ana", "Lin"));

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);

        AvaliacaoMissaoResponse avaliacaoMissaoResponse = service.avaliar(1L);

        assertEquals(new AvaliacaoMissaoResponse(1L, false,
                "O ano de lançamento não pode estar no passado"), avaliacaoMissaoResponse);
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    @Test
    @DisplayName("Deve retornar uma resposta liberando a missão para lançamento")
    public void aprovaMissao() {
        Missao missao = criarMissao("Aurora Lunar", Year.now().getValue(), StatusMissao.PLANEJADA);
        missao.setTripulantes(List.of("Ana", "Lin"));

        when(missaoService.buscarPeloId(1L)).thenReturn(missao);
        AvaliacaoMissaoResponse avaliacaoMissaoResponse = service.avaliar(1L);

        assertEquals(new AvaliacaoMissaoResponse(1L, true,
                "Missão pronta para lançamento"), avaliacaoMissaoResponse);
        verify(missaoService, times(1)).buscarPeloId(1L);
    }

    private Missao criarMissao(String destino,
                               Integer anoLancamento, StatusMissao status) {
        Missao m = new Missao();
        m.setDestino(destino);
        m.setAnoLancamento(anoLancamento);
        m.setStatus(status);
        return m;
    }
}
