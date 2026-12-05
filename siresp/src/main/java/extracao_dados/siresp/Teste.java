package extracao_dados.siresp;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import modulos.OfertaDemandaDeAcessoR1;
import modulosGEFIC.AnaliseTempoDeEsperaPorProcedimento;
import modulosGEFIC.DemandaReprimidaGEFIC;
import modulosGEFIC.FilasNominaisGEFIC;
import modulosGEFIC.PacientePorEspecialidade;
import modulosGEFIC.TempoDeEsperaPorProcedimento;

public class Teste {
	
	public static void main( String[] args )
    {
//		String pastaBase = "C:\\Users\\PMC514991-2";
//		String pastaDownloads = "C:\\Users\\PMC514991-2\\Downloads";
//		String ambiente = "TESTE";
//		
//		//LocalDate dataHoje = LocalDate.now();
//		LocalDate dataHoje = LocalDate.parse("29/11/2026", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
//		
//		OfertaDemandaDeAcessoR1 controle = new OfertaDemandaDeAcessoR1(pastaBase, pastaDownloads, ambiente);
//		String competencias = controle.controlarUsoOfertaDemanda(dataHoje);
//		
//		if(competencias.equals(""))
//			System.out.println("Sem execução hoje");
//		else
//			System.out.println("De: " + competencias.split("-")[0] + " até " + competencias.split("-")[1]);
		
		
		
		String nomeUsuario = "C:\\Users\\PMC514991-2";
		String ambiente = "PRODUCAO";
		
		String competenciaString = "12/2026";
		String dataExecucaoString = "04/12/2026";
		
		LocalDate dataInicial = LocalDate.of(2021, 01, 01);
		LocalDate hoje = LocalDate.now();

		LocalDate dataAnalise = dataInicial.with(TemporalAdjusters.lastDayOfMonth());

		DemandaReprimidaGEFIC demandaReprimida = new DemandaReprimidaGEFIC(nomeUsuario, ambiente, false, dataAnalise);
		
		while(dataAnalise.isBefore(hoje))
		{			
			demandaReprimida.gerarDemandaReprimida(competenciaString, dataExecucaoString, false);
			demandaReprimida.gerarDemandaReprimida(competenciaString, dataExecucaoString, true);
			
			dataInicial = dataInicial.plusMonths(1);
			dataAnalise = dataInicial.with(TemporalAdjusters.lastDayOfMonth());
			demandaReprimida.setDataAnalise(dataAnalise);
		}

	}

}
