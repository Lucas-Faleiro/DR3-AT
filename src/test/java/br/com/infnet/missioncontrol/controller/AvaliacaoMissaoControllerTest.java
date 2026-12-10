package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService service;

    @Test
    @DisplayName("Retorna 200 e aprova a missão")
    void deveAprovarMissao() throws Exception {
        when(service.avaliar(1L)).thenReturn(new AvaliacaoMissaoResponse(1L, true, "Missão pronta para lançamento"));

        mockMvc.perform(get("/avaliacoes/missoes/1"))
                .andDo(print())
                .andExpect(header().exists("Content-Type"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(service, times(1)).avaliar(1L);
    }

    @ParameterizedTest
    @DisplayName("Retorna 200 e reprova a missão")
    @ValueSource(strings = {"A missão precisa estar planejada",
            "A missão precisa ter ao menos um tripulante",
            "O ano de lançamento não pode estar no passado"})
    void deveReprovarMissao(String msg) throws Exception {
        when(service.avaliar(1L)).thenReturn(new AvaliacaoMissaoResponse(1L,
                false, msg));

        mockMvc.perform(get("/avaliacoes/missoes/1"))
                .andDo(print())
                .andExpect(header().exists("Content-Type"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value(msg));

        verify(service, times(1)).avaliar(1L);
    }

    @ParameterizedTest
    @DisplayName("Deve retornar erro 400 BAD REQUEST por id inválido")
    @ValueSource(longs = {0, -1})
    void deveRetornarBadRequest(Long id) throws Exception {
        when(service.avaliar(id))
                .thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("O ID da missão deve ser positivo"));

        verify(service, times(1)).avaliar(id);
    }

    @Test
    @DisplayName("Deve retornar erro 404 Not Found missão inexistente")
    void deveRetornarNotFound() throws Exception {
        when(service.avaliar(10L))
                .thenThrow(new NoSuchElementException("Missão não encontrada"));

        mockMvc.perform(get("/avaliacoes/missoes/10"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                    .value("Missão não encontrada"));

        verify(service, times(1)).avaliar(10L);
    }

}
