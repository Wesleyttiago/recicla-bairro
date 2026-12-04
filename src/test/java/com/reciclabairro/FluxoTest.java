package com.reciclabairro;

import com.reciclabairro.model.coleta.Coleta;
import com.reciclabairro.model.coleta.HistoricoPesagem;
import com.reciclabairro.model.enums.Material;
import com.reciclabairro.model.bonificacao.Parceiro;
import com.reciclabairro.model.enums.Perfil;
import com.reciclabairro.model.enums.Periodo;
import com.reciclabairro.model.bonificacao.Recompensa;
import com.reciclabairro.model.enums.StatusColeta;
import com.reciclabairro.model.enums.TipoEstabelecimento;
import com.reciclabairro.model.usuario.Usuario;
import com.reciclabairro.model.enums.Volume;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;

class FluxoTest {
    Usuario usuario(Perfil p) {
        return new Usuario("Teste", "teste@example.org", "hash", p, "123", "Rua", "1", "Bairro", "12345678");
    }

    @Test void coletaComecaSolicitada() {
        Coleta c = new Coleta(usuario(Perfil.MORADOR), Material.PAPEL, Volume.PEQUENO, "");
        assertEquals(StatusColeta.SOLICITADA, c.getStatus());
        assertNull(c.getDataAgendada());
    }

    @Test void moradorNaoAgenda() {
        Usuario u = usuario(Perfil.MORADOR);
        Coleta c = new Coleta(u, Material.PAPEL, Volume.PEQUENO, "");
        assertThrows(IllegalStateException.class, () -> c.agendar(u, LocalDate.now(), Periodo.MANHA));
    }

    @Test void dataPassadaRecusada() {
        Coleta c = new Coleta(usuario(Perfil.MORADOR), Material.PAPEL, Volume.PEQUENO, "");
        assertThrows(IllegalStateException.class, () -> c.agendar(usuario(Perfil.ADMIN), LocalDate.now().minusDays(1), Periodo.MANHA));
    }

    @Test void agendamentoValido() {
        Coleta c = new Coleta(usuario(Perfil.MORADOR), Material.PAPEL, Volume.PEQUENO, "");
        c.agendar(usuario(Perfil.ADMIN), LocalDate.now(), Periodo.MANHA);
        assertEquals(StatusColeta.AGENDADA, c.getStatus());
    }

    @Test void pesagemNaoRespondeDuasVezes() {
        HistoricoPesagem h = new HistoricoPesagem(new Coleta(usuario(Perfil.MORADOR), Material.PAPEL, Volume.PEQUENO, ""), new BigDecimal("12.5"));
        h.responder(true);
        assertThrows(IllegalStateException.class, () -> h.responder(true));
    }

    @Test void estoqueNaoNegativo() {
        Parceiro p = new Parceiro(usuario(Perfil.PARCEIRO), "Loja", TipoEstabelecimento.OUTRO, "123", "loja@example.org", "Rua", true);
        Recompensa r = new Recompensa(p, "Desconto", 100, 1, true);
        r.baixarEstoque();
        assertEquals(0, r.getEstoque());
        assertThrows(IllegalStateException.class, r::baixarEstoque);
    }
}
