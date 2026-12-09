package br.com.equipe10.ponto.config;

import br.com.equipe10.ponto.dto.ColaboradorRequest;
import br.com.equipe10.ponto.dto.ColaboradorResponse;
import br.com.equipe10.ponto.dto.JornadaRequest;
import br.com.equipe10.ponto.dto.JornadaResponse;
import br.com.equipe10.ponto.model.Jornada;
import br.com.equipe10.ponto.service.ColaboradorService;
import br.com.equipe10.ponto.service.JornadaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DadosIniciais implements CommandLineRunner {

    private final JornadaService jornadaService;
    private final ColaboradorService colaboradorService;

    public DadosIniciais(JornadaService jornadaService, ColaboradorService colaboradorService) {
        this.jornadaService = jornadaService;
        this.colaboradorService = colaboradorService;
    }

    @Override
    public void run(String... args) throws Exception {
        if(jornadaService.listar().size()==0) {
            JornadaRequest request1 = new JornadaRequest("Jornada de Desenvolvedor", LocalTime.parse("09:00"), LocalTime.parse("18:00"), 480, 60, 5);

            JornadaResponse jornadaDev = jornadaService.criar(request1);

            JornadaRequest request2 =  new JornadaRequest("Jornada do RH", LocalTime.parse("08:00"), LocalTime.parse("17:00"), 480, 60, 5);

            JornadaResponse jornadaRh = jornadaService.criar(request2);

            ColaboradorRequest colaborador1 = new ColaboradorRequest("Ana Silva", "0812",
                    "01121002012", "ana.silva@elastech.com", "Desenvolvedora", "TI", jornadaDev.id());

            ColaboradorRequest colaborador2 = new ColaboradorRequest("Maria Santos", "0712", "12021001022",
                    "maria_santos@elastech.com", "Analista de RH", "RH", jornadaRh.id());

            colaboradorService.criar(colaborador1);
            colaboradorService.criar(colaborador2);
        }

    }

}
