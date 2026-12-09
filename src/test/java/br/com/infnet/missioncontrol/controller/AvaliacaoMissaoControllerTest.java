package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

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
    void deveAprovarAMissao() throws Exception {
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

}
