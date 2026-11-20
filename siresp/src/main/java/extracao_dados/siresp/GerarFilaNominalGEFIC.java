package extracao_dados.siresp;

import java.awt.image.WritableRenderedImage;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import interacao_externa.AcoesArquivoExcel;
import modelosDados.CelulaExcel;
import modelosDados.EntidadeCDRNaoRegulada;
import modelosDados.EntidadesFilaCentralReg;
import modelosDados.UsuarioFilaCentralReg;
import modulos.DemandaReprimida;
import modulosGEFIC.FilasNominaisGEFIC;
import modulosGEFIC.PacientePorEspecialidade;
import modulosGEFIC.TempoDeEsperaPorProcedimento;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;

public class GerarFilaNominalGEFIC {

	public static void main( String[] args )
    {
		
		String nomeUsuario = "C:\\Users\\PMC514991-2";
		String ambiente = "PRODUCAO";
		
		String competenciaString = "10/2026";
		String dataExecucaoString = "31/10/2026";
		
		FilasNominaisGEFIC filaNominalGEFIC = new FilasNominaisGEFIC(nomeUsuario, ambiente, false);
		
		filaNominalGEFIC.gerarFilasNominaisPorStatus(competenciaString, dataExecucaoString, IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador(), false);
		filaNominalGEFIC.gerarFilasNominaisPorStatus(competenciaString, dataExecucaoString, IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador(), true);
		
		PacientePorEspecialidade pacientePorEspecialidade = new PacientePorEspecialidade(nomeUsuario, ambiente, false);
		
		pacientePorEspecialidade.gerarRelacaoPacientesPorEspecialidade(competenciaString, dataExecucaoString, false);
		pacientePorEspecialidade.gerarRelacaoPacientesPorEspecialidade(competenciaString, dataExecucaoString, true);
		
		TempoDeEsperaPorProcedimento tempoDeEsperaPorProcedimento = new TempoDeEsperaPorProcedimento(nomeUsuario, ambiente, false);
		
		tempoDeEsperaPorProcedimento.gerarRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, false);
		tempoDeEsperaPorProcedimento.gerarRelacaoTempoDeEsperaPorProcedimento(competenciaString, dataExecucaoString, true);
	}
}
