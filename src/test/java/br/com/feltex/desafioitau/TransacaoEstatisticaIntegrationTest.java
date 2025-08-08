package br.com.feltex.desafioitau;

import br.com.feltex.desafioitau.transacao.TransacaoRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransacaoEstatisticaIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void deveAceitarTransacaoValidaERetornar201() throws Exception {
    TransacaoRequest req = new TransacaoRequest(new BigDecimal("10.50"), OffsetDateTime.now().minusSeconds(1));
    mockMvc.perform(post("/transacao")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isCreated());
  }

  @Test
  void deveRejeitarTransacaoComValorNegativoCom422() throws Exception {
    TransacaoRequest req = new TransacaoRequest(new BigDecimal("-1"), OffsetDateTime.now().minusSeconds(1));
    mockMvc.perform(post("/transacao")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void deveRejeitarTransacaoNoFuturoCom422() throws Exception {
    TransacaoRequest req = new TransacaoRequest(new BigDecimal("1"), OffsetDateTime.now().plusSeconds(5));
    mockMvc.perform(post("/transacao")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void deveRejeitarCamposObrigatoriosAusentesCom422() throws Exception {
    String bodySemValor = "{\"dataHora\": \"" + OffsetDateTime.now().toString() + "\"}";
    mockMvc.perform(post("/transacao")
            .contentType(MediaType.APPLICATION_JSON)
            .content(bodySemValor))
        .andExpect(status().isUnprocessableEntity());

    String bodySemData = "{\"valor\": 1.0}";
    mockMvc.perform(post("/transacao")
            .contentType(MediaType.APPLICATION_JSON)
            .content(bodySemData))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void deveLimparTransacoesComDelete() throws Exception {
    mockMvc.perform(delete("/transacao"))
        .andExpect(status().isOk());
  }

  @Test
  void deveRetornarEstatisticas() throws Exception {
    // garantir base vazia
    mockMvc.perform(delete("/transacao")).andExpect(status().isOk());

    // adiciona duas transações
    TransacaoRequest r1 = new TransacaoRequest(new BigDecimal("5"), OffsetDateTime.now().minusSeconds(10));
    TransacaoRequest r2 = new TransacaoRequest(new BigDecimal("15"), OffsetDateTime.now().minusSeconds(5));

    mockMvc.perform(post("/transacao").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(r1)))
        .andExpect(status().isCreated());
    mockMvc.perform(post("/transacao").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(r2)))
        .andExpect(status().isCreated());

    mockMvc.perform(get("/estatistica"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.count").value(2))
        .andExpect(jsonPath("$.sum").value(20.0))
        .andExpect(jsonPath("$.min").value(5.0))
        .andExpect(jsonPath("$.max").value(15.0));
  }
}


