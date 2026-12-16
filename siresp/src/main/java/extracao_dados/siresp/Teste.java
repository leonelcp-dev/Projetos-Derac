package extracao_dados.siresp;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import modulos.OfertaDemandaDeAcessoR1;
import modulosGEFIC.AnaliseTempoDeEsperaPorProcedimento;
import modulosGEFIC.ClassificacaoFilaGEFIC;
import modulosGEFIC.DemandaReprimidaGEFIC;
import modulosGEFIC.EntradasEmFilas;
import modulosGEFIC.FilasNominaisGEFIC;
import modulosGEFIC.PacientePorEspecialidade;
import modulosGEFIC.SaidasDasFilas;
import modulosGEFIC.TempoDeEsperaPorProcedimento;
import modulosGEFIC.TransferenciasDeFilas;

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
		
		String competenciaString = "11/2026";
		String dataExecucaoString = "30/11/2026";
		
		LocalDate janeiro2021 = LocalDate.of(2021, 1, 31);
		
		LocalDate dataInicial = LocalDate.of(2021, 1, 1);
		//LocalDate ultimaData = LocalDate.now();
		LocalDate ultimaData = LocalDate.of(2026, 11, 1);
		
		LocalDate dataAnalise = dataInicial.with(TemporalAdjusters.lastDayOfMonth());

//		ClassificacaoFilaGEFIC classificacaoFilas = new ClassificacaoFilaGEFIC(nomeUsuario, ambiente, false, dataAnalise);
//		
//		while(dataAnalise.isBefore(ultimaData))
//		{			
//			classificacaoFilas.separarArquivoPorStatus(competenciaString, dataExecucaoString, false);
//			classificacaoFilas.separarArquivoPorStatus(competenciaString, dataExecucaoString, true);
//			
//			dataInicial = dataInicial.plusMonths(1);
//			dataAnalise = dataInicial.with(TemporalAdjusters.lastDayOfMonth());
//			classificacaoFilas.setDataAnalise(dataAnalise);
//		}
		
		
//		AnaliseTempoDeEsperaPorProcedimento analiseTempoDeEsperaPorProcedimento = new AnaliseTempoDeEsperaPorProcedimento(nomeUsuario, ambiente, false);
//		
//		analiseTempoDeEsperaPorProcedimento.gerarAnaliseRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, false);
//		analiseTempoDeEsperaPorProcedimento.gerarAnaliseRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, true);
		
//		SaidasDasFilas saidasDasFilas = new SaidasDasFilas(nomeUsuario, ambiente, false);
//		
//		saidasDasFilas.gerarRelacaoDeSaidas(competenciaString, dataExecucaoString, false);
//		saidasDasFilas.gerarRelacaoDeSaidas(competenciaString, dataExecucaoString, true);
		
		EntradasEmFilas entrdaNasFilas = new EntradasEmFilas(nomeUsuario, ambiente, false);
		
		entrdaNasFilas.gerarRelacaoDeEntradas(competenciaString, dataExecucaoString, false);
		entrdaNasFilas.gerarRelacaoDeEntradas(competenciaString, dataExecucaoString, true);
		
		
//		while(dataAnalise.isBefore(ultimaData))
//		{
//			String competenciaString = dataAnalise.format(DateTimeFormatter.ofPattern("MM/yyyy"));
//			String dataExecucaoString = dataAnalise.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));;
//			
////			FilasNominaisGEFIC filaNominalGEFIC = new FilasNominaisGEFIC(nomeUsuario, ambiente, false);
////			
////			filaNominalGEFIC.gerarFilasNominaisPorStatus(competenciaString, dataExecucaoString, IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador(), false);
////			filaNominalGEFIC.gerarFilasNominaisPorStatus(competenciaString, dataExecucaoString, IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador(), true);
////			
////			PacientePorEspecialidade pacientePorEspecialidade = new PacientePorEspecialidade(nomeUsuario, ambiente, false);
////			
////			pacientePorEspecialidade.gerarRelacaoPacientesPorEspecialidade(competenciaString, dataExecucaoString, false);
////			pacientePorEspecialidade.gerarRelacaoPacientesPorEspecialidade(competenciaString, dataExecucaoString, true);
////			
////			TempoDeEsperaPorProcedimento tempoDeEsperaPorProcedimento = new TempoDeEsperaPorProcedimento(nomeUsuario, ambiente, false);
////			
////			tempoDeEsperaPorProcedimento.gerarRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, false);
////			tempoDeEsperaPorProcedimento.gerarRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, true);
////			
////			if(dataAnalise.isAfter(janeiro2021))
////			{
////				AnaliseTempoDeEsperaPorProcedimento analiseTempoDeEsperaPorProcedimento = new AnaliseTempoDeEsperaPorProcedimento(nomeUsuario, ambiente, false);
////				
////				analiseTempoDeEsperaPorProcedimento.gerarAnaliseRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, false);
////				analiseTempoDeEsperaPorProcedimento.gerarAnaliseRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, true);
////			}
////			
////			DemandaReprimidaGEFIC demandaReprimida = new DemandaReprimidaGEFIC(nomeUsuario, ambiente, false, null);
////    		
////    		demandaReprimida.gerarDemandaReprimida(competenciaString, dataExecucaoString, false);
////    		demandaReprimida.gerarDemandaReprimida(competenciaString, dataExecucaoString, true);
//			
//			TransferenciasDeFilas transferencias = new TransferenciasDeFilas(nomeUsuario, ambiente, false);
//			transferencias.gerarArquivosTransferencia(competenciaString, dataExecucaoString);
//			
//			dataInicial = dataInicial.plusMonths(1);
//			dataAnalise = dataInicial.with(TemporalAdjusters.lastDayOfMonth());
//		}

	}

}
