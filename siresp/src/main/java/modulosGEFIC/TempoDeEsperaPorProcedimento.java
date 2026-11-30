package modulosGEFIC;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

import javax.swing.JOptionPane;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRGEFIC;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICPacientePorEspecialidade;
import dadosGerais.ParametrosArquivoGEFICTempoDeEsperaPorProcedimento;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.PacientePorEspecialidadeGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.TempoDeEsperaPorProcedimentoGEFIC;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class TempoDeEsperaPorProcedimento 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public TempoDeEsperaPorProcedimento() 
	{
		meses = new MesesFormatados();
	}	
	
	public TempoDeEsperaPorProcedimento(String pastaBase, String ambiente, boolean ehOPM)
	{
		this.pastaBase = pastaBase;
		this.ambiente = ambiente;
		
		meses = new MesesFormatados();
		
		diretoriosCDIDR = IdentificadoresPastasCompartilhadasCDIDRGEFIC.valueOf(ambiente.toUpperCase());
		
    	try {
    		
    		String documentos = Shell32Util.getFolderPath(ShlObj.CSIDL_MYDOCUMENTS);
			
			Reader reader = null;
			
			if(ambiente.equals("TESTE"))
			{
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
			else if(ambiente.equals("PRODUCAO"))
			{
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream("parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
				
			if(reader == null)
			{
				JOptionPane.showMessageDialog(null, "Não foi informado o ambiente da execução");
			}
			
			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			HashMap<String, String> mapaDePastas = new HashMap<String, String>();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			for(CSVRecord registro : registros)						
			{
				mapaDePastas.put(registro.get(0) + registro.get(1), registro.get(2));
			}
			
			if(mapaDePastas.containsKey(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador()))
				pastaBaseDadosGEFIC = pastaBase + "\\" + mapaDePastas.get(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador());
			else
			{
				JOptionPane.showMessageDialog(null, "Não foi identificada a localização da pasta Ambulatorial compartilhada");
			}
			
			//gerarFilasNominaisPorStatus("07/2026", "14/08/2026", IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador(), false);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
			JOptionPane.showMessageDialog(null, "Erro ao encontrar o arquivos de parâmetros da pasta");
		}
	}
	
	public String gerarRelacaoTempoDeEsperaPorProcedimento(String competencia, String dataArquivo, boolean ehOPM)
	{
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		HashMap<String, ArrayList<TempoDeEsperaPorProcedimentoGEFIC>> temposEsperaPorEstabelecimento = new HashMap<String, ArrayList<TempoDeEsperaPorProcedimentoGEFIC>>();
		
		//consolidados urgência
    	ArrayList<TempoDeEsperaPorProcedimentoGEFIC> temposEsperaProcedimentoGEFIC = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")), ehOPM);
    	
    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
//    	arquivoExcel.abrirPlanilha(0, 0);
//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
    		temposEsperaProcedimentoGEFIC = ExcelBinder.readSheet(in, TempoDeEsperaPorProcedimentoGEFIC.class, 0, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	Iterator<TempoDeEsperaPorProcedimentoGEFIC> entradas = temposEsperaProcedimentoGEFIC.iterator();
    	while(entradas.hasNext())
    	{
    		TempoDeEsperaPorProcedimentoGEFIC entradaNaFila = entradas.next();
    		
    		entradaNaFila.setTempoMedioEspera(entradaNaFila.getTempoMedioEspera().replaceFirst(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao(), "").trim());
    		entradaNaFila.setTempoMaximoEspera(entradaNaFila.getTempoMaximoEspera().replaceFirst(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao(), "").trim());
   			try {
   				entradaNaFila.setTempoMaximoEsperaNumerico(Integer.parseInt(entradaNaFila.getTempoMaximoEspera()));
			}catch(Exception e)
    		{
				entradaNaFila.setTempoMaximoEsperaNumerico(0);
    		}
   			
   			try {
   				entradaNaFila.setTempoMedioEsperaNumerico(Integer.parseInt(entradaNaFila.getTempoMedioEspera()));
			}catch(Exception e)
    		{
				entradaNaFila.setTempoMedioEsperaNumerico(0);
    		}
    			
    	}
    	
    	Collections.sort(temposEsperaProcedimentoGEFIC, Comparator
    		    .comparing(TempoDeEsperaPorProcedimentoGEFIC::getEstabelecimento)
    		    .thenComparing(TempoDeEsperaPorProcedimentoGEFIC::getTempoMaximoEsperaNumerico, Comparator.reverseOrder())
    		    .thenComparing(TempoDeEsperaPorProcedimentoGEFIC::getTempoMedioEsperaNumerico, Comparator.reverseOrder())
    		);	
    	
    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
    	int linhaArquivo = ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice();
    	
    	for(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila : temposEsperaProcedimentoGEFIC)
    	{
    		if(temposEsperaPorEstabelecimento.containsKey(entradaNaFila.getEstabelecimento()))
    		{
    			ArrayList<TempoDeEsperaPorProcedimentoGEFIC> filaDoEstabelecimento = temposEsperaPorEstabelecimento.get(entradaNaFila.getEstabelecimento());
    			filaDoEstabelecimento.add(entradaNaFila);
    		}
    		else
    		{
    			ArrayList<TempoDeEsperaPorProcedimentoGEFIC> filaDoEstabelecimento = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();
    			filaDoEstabelecimento.add(entradaNaFila);
    			
    			temposEsperaPorEstabelecimento.put(entradaNaFila.getEstabelecimento(), filaDoEstabelecimento);
    		}
    		
    		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo));
    		
    		linhaArquivo++;
    	}
    	
    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoTempoDeEsperaPorProcedimentoVazio());
    	
    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, null);
    	
    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoTempoDeEsperaPorProcedimentoVazio());
    	
    	String nome = diretoriosCDIDR.getNomeArquivoTemposDeEsperaPorProcedimento();
    	arquivo.renomear(nome);
    	
    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice());
    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	
    	for(String estabelecimento : temposEsperaPorEstabelecimento.keySet())
    	{
    		celulas = new ArrayList<CelulaExcel>();
        	linhaArquivo = ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice();
        	
    		ArrayList<TempoDeEsperaPorProcedimentoGEFIC> fila = temposEsperaPorEstabelecimento.get(estabelecimento);
    		
    		for(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila : fila)
        	{
        		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo));
        		
        		linhaArquivo++;
        	}
        	
        	pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
        	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoTempoDeEsperaPorProcedimentoVazio());
        	
        	destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, estabelecimento);
        	
        	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoTempoDeEsperaPorProcedimentoVazio());
        	
        	//nome = "Realizados - " + estabelecimento + ".xlsx";
        	nome = diretoriosCDIDR.getNomeArquivoTemposDeEsperaPorProcedimento();
        	arquivo.renomear(nome);
        	
        	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice());
        	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	}
		
		return "";
	}
	
	private String copiarArquivoVazioParaPastaFilas(Arquivo arquivo, LocalDate data, String pastaTipoArquivo, String estabelecimento)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getRelatoriosFechamento();
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + pastaTipoArquivo;
		pasta = new Pasta(caminhoDaPasta, true);
		
		if(estabelecimento != null)
		{
			caminhoDaPasta = caminhoDaPasta + "\\" + estabelecimento;
			pasta = new Pasta(caminhoDaPasta, true);
		}
		
		arquivo.CopiarArquivo(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return caminhoDaPasta;
	}
	
	private ArrayList<CelulaExcel> criarLinhaFilaNominal(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getIndice(), entradaNaFila.getProcedimento(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_QUANTIDADE_PACIENTES.getIndice(), Integer.parseInt(entradaNaFila.getQuantidadePacientes()), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_QUANTIDADE_PACIENTES.getTipo()));
		if(entradaNaFila.getTempoMedioEspera().equals("-"))
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getIndice(), 0, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getTipo()));
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getIndice(), Integer.parseInt(entradaNaFila.getTempoMedioEspera()), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getTipo()));
		
		if(entradaNaFila.getTempoMaximoEspera().equals("-"))
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getIndice(), 0, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getTipo()));
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getIndice(), Integer.parseInt(entradaNaFila.getTempoMaximoEspera()), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getTipo()));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TEMPO_ESPERA_POR_PROCEDIMENTO_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TEMPO_ESPERA_POR_PROCEDIMENTO.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
