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
import dadosGerais.ParametrosArquivoDemandaReprimidaCDR;
import dadosGerais.ParametrosArquivoDemandaReprimidaRegulada;
import dadosGerais.ParametrosArquivoGEFICDemandaReprimida;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class DemandaReprimidaGEFIC 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private ArrayList<FilaGEFIC> filaGEFICEletiva;
	private ArrayList<FilaGEFIC> filaGEFICOPM;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	private LocalDate dataAnalise;
	
	public DemandaReprimidaGEFIC(LocalDate dataAnalise) 
	{
		meses = new MesesFormatados();
		this.dataAnalise = dataAnalise;
		filaGEFICEletiva = null;
		filaGEFICOPM = null;
	}	
	
	public DemandaReprimidaGEFIC() 
	{
		meses = new MesesFormatados();
		this.dataAnalise = null;
		filaGEFICEletiva = null;
		filaGEFICOPM = null;
	}	
	
	public DemandaReprimidaGEFIC(String pastaBase, String ambiente, boolean ehOPM, LocalDate dataAnalise)
	{
		this.pastaBase = pastaBase;
		this.ambiente = ambiente;
		filaGEFICEletiva = null;
		filaGEFICOPM = null;
		
		meses = new MesesFormatados();
		
		this.dataAnalise = dataAnalise;
		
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
	
	public void setDataAnalise(LocalDate dataAnalise)
	{
		this.dataAnalise = dataAnalise;
	}
	
	public String gerarDemandaReprimida(String competencia, String dataArquivo, boolean ehOPM)
	{
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		if(dataAnalise == null)
			dataAnalise = dataDownload;
		
		//consolidados urgência
		ArrayList<FilaGEFIC> filaGEFIC = new ArrayList<FilaGEFIC>();
    	ArrayList<FilaGEFIC> demandaReprimida = new ArrayList<FilaGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")), ehOPM);
    	AcoesArquivoExcel arquivoExcel;
    	
    	if((!ehOPM && filaGEFICEletiva == null) || (ehOPM && filaGEFICOPM == null))
    	{
	    	arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
	    	arquivoExcel.tentarRecuperarArquivo();
	//    	arquivoExcel.abrirPlanilha(0, 0);
	//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
	//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    		filaGEFIC = new ArrayList<FilaGEFIC>();
	    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
	    		filaGEFIC = ExcelBinder.readSheet(in, FilaGEFIC.class, 0, ParametrosArquivoGEFICDemandaReprimida.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
	        }
			catch(Exception e)
			{
				e.printStackTrace();
				return null;
				
			}
	    	
	    	if(ehOPM)
	    		filaGEFICOPM = filaGEFIC;
	    	else
	    		filaGEFICEletiva = filaGEFIC;
    	}
    	else
    	{
	    	if(ehOPM)
	    		filaGEFIC = filaGEFICOPM;
	    	else
	    		filaGEFIC = filaGEFICEletiva;
    	}
    	
    	for(FilaGEFIC entradaNaFila : filaGEFIC)
    	{
    		LocalDate dataIndicacao;
    		try
    		{
    			dataIndicacao = LocalDate.parse(entradaNaFila.getDataindicacao(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    		}catch(Exception e)
    		{
    			dataIndicacao = null;
    		}
    		
    		if(dataIndicacao != null)
    		{
	    		LocalDate dataSaida;
	    		try
	    		{
	    			dataSaida = LocalDate.parse(entradaNaFila.getDatadesaida(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	    		}catch(Exception e)
	    		{
	    			dataSaida = null;
	    		}
	    		
	    		if(dataIndicacao != null && !dataIndicacao.isAfter(dataAnalise))
	    		{
		    		if(entradaNaFila.getDatadesaida().equals("") || (dataSaida != null && dataSaida.isAfter(dataAnalise)))
		    		{
		    			if(entradaNaFila.getSituacao().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_PROCEDIMENTO_REALIZADO.getDescricao()) || entradaNaFila.getSituacao().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_CANCELADO.getDescricao()))
		    				entradaNaFila.setSituacao(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_AGUARDANDO.getDescricao());
		    			
		    			entradaNaFila.setTempoEsperaNumerico((int)ChronoUnit.DAYS.between(dataIndicacao, dataAnalise));
		    			entradaNaFila.setTempodeEspera(String.valueOf(entradaNaFila.getTempoEsperaNumerico()));
		    			demandaReprimida.add(entradaNaFila);
		    		}
	    		}
    		}
    	}    		
    	
    	if(demandaReprimida.size() >= 2)
    	{
	    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
	    	int linhaArquivo = ParametrosArquivoGEFICDemandaReprimida.LINHA_INICIAL_ARQUIVO.getIndice();
	    	
	    	for(FilaGEFIC entradaNaFila : demandaReprimida)
	    	{
	    		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo));
	    		
	    		linhaArquivo++;
	    	}
	    	linhaArquivo--;
	    	
	    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
	    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoDemandaReprimidaVazio());
	    	
	    	String nomeArquivo = diretoriosCDIDR.getArquivoDemandaReprimidaVazio().replace("- VAZIO.xlsx", "- " + dataAnalise.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICDemandaReprimida.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICDemandaReprimida.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	atualizarTabelasDinamicas(arquivo.getCaminhoCompleto());
	    	
	    	copiarArquivoParaPastaDemandaReprimida(arquivo, dataAnalise, pastaTipoFila);
	    	
    	}
		
		return "";
	}
	
	private String atualizarTabelasDinamicas(String caminhoArquivo)
	{
		AcoesArquivoExcel arquivoDemandaReprimida = new AcoesArquivoExcel(caminhoArquivo, 0);
		
		arquivoDemandaReprimida.abrirPlanilha(ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), 0);
		int ultimaLinhaPreenchida = arquivoDemandaReprimida.getUltimaLinhaPreenchida();
		
		String areaTabelaDinamica = ParametrosArquivoGEFICDemandaReprimida.AREA_PARA_TABELA_DINAMICA_ESPECIALIDADE.getDescricao() + (ultimaLinhaPreenchida + 1);
		System.out.println(areaTabelaDinamica);
		arquivoDemandaReprimida.atualizarTabelasDinamicas(ParametrosArquivoGEFICDemandaReprimida.NOME_DINAMICA_ESPECIALIDADE.getDescricao(), ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), areaTabelaDinamica);

		areaTabelaDinamica = ParametrosArquivoGEFICDemandaReprimida.AREA_PARA_TABELA_DINAMICA_SUBESPECIALIDADE.getDescricao() + (ultimaLinhaPreenchida + 1);
		System.out.println(areaTabelaDinamica);
		arquivoDemandaReprimida.atualizarTabelasDinamicas(ParametrosArquivoGEFICDemandaReprimida.NOME_DINAMICA_SUBESPECIALIDADE.getDescricao(), ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), areaTabelaDinamica);
		
		areaTabelaDinamica = ParametrosArquivoGEFICDemandaReprimida.AREA_PARA_TABELA_DINAMICA_PROCEDIMENTO.getDescricao() + (ultimaLinhaPreenchida + 1);
		System.out.println(areaTabelaDinamica);
		arquivoDemandaReprimida.atualizarTabelasDinamicas(ParametrosArquivoGEFICDemandaReprimida.NOME_DINAMICA_PROCEDIMENTO.getDescricao(), ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), areaTabelaDinamica);
		
		areaTabelaDinamica = ParametrosArquivoGEFICDemandaReprimida.AREA_PARA_TABELA_DINAMICA_PROCEDIMENTO_POR_ESTABELECIMENTO.getDescricao() + (ultimaLinhaPreenchida + 1);
		System.out.println(areaTabelaDinamica);
		arquivoDemandaReprimida.atualizarTabelasDinamicas(ParametrosArquivoGEFICDemandaReprimida.NOME_DINAMICA_PROCEDIMENTO_POR_ESTABELECIMENTO.getDescricao(), ParametrosArquivoGEFICDemandaReprimida.NOME_PLANILHA.getDescricao(), areaTabelaDinamica);
		
		return "";
	}
	
	private String copiarArquivoParaPastaDemandaReprimida(Arquivo arquivo, LocalDate data, String pastaTipoArquivo)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaDemandaReprimida();
		
		caminhoDaPasta = caminhoDaPasta + "\\" + pastaTipoArquivo;
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		arquivo.mover(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return caminhoDaPasta;
	}
	
	private ArrayList<CelulaExcel> criarLinhaFilaNominal(FilaGEFIC entradaNaFila, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_INICIAIS_USUARIO.getIndice(), Utils.somenteIniciais(entradaNaFila.getPaciente()), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_INICIAIS_USUARIO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PACIENTE.getIndice(), entradaNaFila.getPaciente(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_IDADE.getIndice(), entradaNaFila.getIdade(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_IDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PRIODIZACAO.getIndice(), entradaNaFila.getPriorizacao(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PRIODIZACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PROCEDIMENTO.getIndice(),entradaNaFila.getProcedimento(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_CID.getIndice(), entradaNaFila.getCID(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_CID.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INDICACAO.getIndice(), LocalDate.parse(entradaNaFila.getDataindicacao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INDICACAO.getFormato())), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INDICACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INSERCAO.getIndice(), LocalDate.parse(entradaNaFila.getDatadeinsercao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INSERCAO.getFormato())), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_DATA_INSERCAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_SITUACAO.getIndice(), entradaNaFila.getSituacao(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_SITUACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_CIDADE.getIndice(), entradaNaFila.getCidade(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_CIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), entradaNaFila.getTempoEsperaNumerico(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_TEMPO_ESPERA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_OBSERVACOES.getIndice(), entradaNaFila.getObservacoes(), ParametrosArquivoGEFICDemandaReprimida.INDICE_COLUNA_OBSERVACOES.getTipo()));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_AGUARDANDO_NA_FILA.getTextoIdentificador());
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_GERAL.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_AGUARDANDO_NA_FILA.getTextoIdentificador());
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
