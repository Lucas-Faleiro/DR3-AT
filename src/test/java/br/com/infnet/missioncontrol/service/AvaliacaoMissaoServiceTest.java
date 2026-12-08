package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
    public void ReprovarCasoIdNaoSejaValido(Long id) {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.avaliar(id));
        assertEquals("O ID da missão deve ser positivo", exception.getMessage());
        verifyNoInteractions(missaoService);
    }


}
