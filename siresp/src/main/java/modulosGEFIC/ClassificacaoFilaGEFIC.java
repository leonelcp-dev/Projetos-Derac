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
import dadosGerais.ParametrosArquivoCenso;
import dadosGerais.ParametrosArquivoDemandaReprimidaCDR;
import dadosGerais.ParametrosArquivoDemandaReprimidaRegulada;
import dadosGerais.ParametrosArquivoGEFICDemandaReprimida;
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
import modelosDados.TempoDeEspera;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class ClassificacaoFilaGEFIC 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private ArrayList<FilaGEFIC> filaGEFICEletiva;
	private ArrayList<FilaGEFIC> filaGEFICOPM;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	private LocalDate dataAnalise;
	
	public ClassificacaoFilaGEFIC(LocalDate dataAnalise) 
	{
		meses = new MesesFormatados();
		this.dataAnalise = dataAnalise;
		filaGEFICEletiva = null;
		filaGEFICOPM = null;
	}	
	
	public ClassificacaoFilaGEFIC() 
	{
		meses = new MesesFormatados();
		this.dataAnalise = null;
		filaGEFICEletiva = null;
		filaGEFICOPM = null;
	}	
	
	public ClassificacaoFilaGEFIC(String pastaBase, String ambiente, boolean ehOPM, LocalDate dataAnalise)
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
	
	public String separarArquivoPorStatus(String competencia, String dataArquivo, boolean ehOPM)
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
    	
    	ArrayList<FilaGEFIC> realizados = new ArrayList<FilaGEFIC>();
    	ArrayList<FilaGEFIC> aguardando = new ArrayList<FilaGEFIC>();
    	ArrayList<FilaGEFIC> cancelados = new ArrayList<FilaGEFIC>();
    	ArrayList<FilaGEFIC> todos = new ArrayList<FilaGEFIC>();
    	
    	HashMap<String, TempoDeEspera> temposDeEspera = new HashMap<String, TempoDeEspera>();
    	HashMap<String, Integer> pacientesNaFila = new HashMap<String, Integer>();
    	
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
	    		
	    		if(dataIndicacao == null || !dataIndicacao.isAfter(dataAnalise))
	    		{
	    			if(entradaNaFila.getDatadesaida().equals("") || dataSaida == null || dataSaida.isAfter(dataAnalise))
	    			{
	    				if(entradaNaFila.getDatadesaida().equals("") || dataSaida == null)
	    					entradaNaFila.setSituacaoProcessamentoRetroativo(entradaNaFila.getSituacao());
	    				else
	    					entradaNaFila.setSituacaoProcessamentoRetroativo(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_AGUARDANDO.getDescricao());
	    				
	    				entradaNaFila.setTempoEsperaNumerico((int)ChronoUnit.DAYS.between(dataIndicacao, dataAnalise));
	    				
    					String chaveTemposPorProcedimento = entradaNaFila.getEstabelecimento() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
    														entradaNaFila.getEspecialidade() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
    														entradaNaFila.getSubespecialidade() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
    														entradaNaFila.getProcedimento();
    					
    					
    					String chaveQuantidadePacientesEspecialidade = entradaNaFila.getEstabelecimento() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
																	   entradaNaFila.getEspecialidade() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
																	   entradaNaFila.getSubespecialidade();
	    				
	    				if(temposDeEspera.containsKey(chaveTemposPorProcedimento))
	    				{
	    					TempoDeEspera tempo = temposDeEspera.get(chaveTemposPorProcedimento);
	    					tempo.incluirTempoDeEspera(entradaNaFila.getTempoEsperaNumerico());
	    				}
	    				else
	    				{
	    					TempoDeEspera tempo = new TempoDeEspera();
	    					tempo.incluirTempoDeEspera(entradaNaFila.getTempoEsperaNumerico());
	    					
	    					temposDeEspera.put(chaveTemposPorProcedimento, tempo);
	    				}
	    				
	    				if(pacientesNaFila.containsKey(chaveQuantidadePacientesEspecialidade))
	    				{
	    					int quantidade = pacientesNaFila.get(chaveQuantidadePacientesEspecialidade);
	    					quantidade++;
	    					pacientesNaFila.put(chaveQuantidadePacientesEspecialidade, quantidade);
	    				}
	    				else
	    				{
	    					pacientesNaFila.put(chaveQuantidadePacientesEspecialidade, 1);
	    				}
	    				
	    				aguardando.add(entradaNaFila);
	    			}
	    			else
	    			{
	    				entradaNaFila.setSituacaoProcessamentoRetroativo(entradaNaFila.getSituacao());
	    				
	    				if(entradaNaFila.getSituacao().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_PROCEDIMENTO_REALIZADO.getDescricao()))
	    					realizados.add(entradaNaFila);
	    				else if(entradaNaFila.getSituacao().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_CANCELADO.getDescricao()))
	    				{
	    					cancelados.add(entradaNaFila);
	    				}
	    			}
	    			
	    			todos.add(entradaNaFila);
	    		}
    		}
    	}    		
    	
    	//todos
    	if(todos.size() >= 1)
    	{
	    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
	    	int linhaArquivo = ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice();
	    	
	    	for(FilaGEFIC entradaNaFila : todos)
	    	{
	    		celulas.addAll(criarLinhaFila(entradaNaFila, linhaArquivo, temposDeEspera));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
	    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaVazio());
	    	
	    	String nomeArquivo;
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_TODOS.getTextoIdentificador() + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "GERAL - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_TODOS.getTextoIdentificador() + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilas.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
    	}
    	
    	//realizados
    	if(realizados.size() >= 1)
    	{
	    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
	    	int linhaArquivo = ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice();
	    	
	    	for(FilaGEFIC entradaNaFila : realizados)
	    	{
	    		celulas.addAll(criarLinhaFila(entradaNaFila, linhaArquivo, temposDeEspera));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
	    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaVazio());
	    	
	    	String nomeArquivo;
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador() + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "GERAL - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador() + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilas.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
	    	
    	}
    	
    	//cancelados
    	if(cancelados.size() >= 1)
    	{
	    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
	    	int linhaArquivo = ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice();
	    	
	    	for(FilaGEFIC entradaNaFila : cancelados)
	    	{
	    		celulas.addAll(criarLinhaFila(entradaNaFila, linhaArquivo, temposDeEspera));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
	    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaVazio());
	    	
	    	String nomeArquivo;
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_REGISTRO_CANCELADO.getTextoIdentificador() + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "GERAL - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_REGISTRO_CANCELADO.getTextoIdentificador() + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilas.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
	    	
    	}
    	
    	//aguardando na fila
    	if(aguardando.size() >= 1)
    	{

	    	
	    	//arquivo nominal aguardando
	    	int linhaArquivo = ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice();
	    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
	    	
	    	for(FilaGEFIC entradaNaFila : aguardando)
	    	{
	    		celulas.addAll(criarLinhaFila(entradaNaFila, linhaArquivo, temposDeEspera));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
	    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaVazio());
	    	
	    	String nomeArquivo;
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_AGUARDANDO_NA_FILA.getTextoIdentificador() + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoFilaVazio().replace("- VAZIO.xlsx", "GERAL - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " + IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_AGUARDANDO_NA_FILA.getTextoIdentificador() + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilas.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
	    	
	    	//pacientes aguardando na fila
	    	ArrayList<String> chaves = new ArrayList<String>(pacientesNaFila.keySet());
	    	Collections.sort(chaves);
	    	
	    	celulas = new ArrayList<CelulaExcel>();
	    	linhaArquivo = ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice();
	    	for(String chave : chaves)
	    	{
	    		celulas.addAll(criarLinhaPacientesNaFila(chave, pacientesNaFila.get(chave), linhaArquivo));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoBaixadoPacientePorEspecialidadeVazio());
	    	
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoBaixadoPacientePorEspecialidadeVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoBaixadoPacientePorEspecialidadeVazio().replace("- VAZIO.xlsx", "- " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICPacientePorEspecialidade.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
	    	
	    	//tempos de espera por procedimento
	    	chaves = new ArrayList<String>(temposDeEspera.keySet());
	    	Collections.sort(chaves);
	    	
	    	celulas = new ArrayList<CelulaExcel>();
	    	linhaArquivo = ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice();
	    	for(String chave : chaves)
	    	{
	    		celulas.addAll(criarLinhaTempoDeEspera(chave, temposDeEspera.get(chave), linhaArquivo));
	    		
	    		linhaArquivo++;
	    	}
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoBaixadoTempoDeEsperaPorProcedimentoVazio());
	    	
	    	if(ehOPM)
	    		nomeArquivo = diretoriosCDIDR.getArquivoBaixadoTempoDeEsperaPorProcedimentoVazio().replace("- VAZIO.xlsx", "OPM - " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + ".xlsx");
	    	else
	    		nomeArquivo = diretoriosCDIDR.getArquivoBaixadoTempoDeEsperaPorProcedimentoVazio().replace("- VAZIO.xlsx", "- " + dataAnalise.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + ".xlsx");
	    	
	    	arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
	    	
	    	arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
	    	
	    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice());
	    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice(), null);
	    	
	    	copiarArquivoParaPastaBaixados(arquivo, dataAnalise, pastaTipoFila);
	    	
    	}
		
		return "";
	}
	
	private String copiarArquivoParaPastaBaixados(Arquivo arquivo, LocalDate data, String pastaTipoArquivo)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados();
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		arquivo.mover(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return caminhoDaPasta;
	}
	
	private ArrayList<CelulaExcel> criarLinhaFila(FilaGEFIC entradaNaFila, int linha, HashMap<String, TempoDeEspera> temposDeEspera)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_POSICAO.getIndice(), entradaNaFila.getPosicao(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_POSICAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_PACIENTE.getIndice(), entradaNaFila.getPaciente(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_NOME_SOCIAL.getIndice(), entradaNaFila.getNomeSocial(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_NOME_SOCIAL.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_CPF.getIndice(), entradaNaFila.getCPF(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_CPF.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE.getIndice(), entradaNaFila.getTelefone(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), entradaNaFila.getDatanascimento(), "String"));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_IDADE.getIndice(), entradaNaFila.getIdade(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_IDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_PRIODIZACAO.getIndice(), entradaNaFila.getPriorizacao(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_PRIODIZACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_PROCEDIMENTO.getIndice(), entradaNaFila.getProcedimento(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_CID.getIndice(), entradaNaFila.getCID(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_CID.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_INDICACAO.getIndice(), entradaNaFila.getDataindicacao(), "String"));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_INSERCAO.getIndice(), entradaNaFila.getDatadeinsercao(), "String"));
		
		if(!entradaNaFila.getSituacaoProcessamentoRetroativo().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_AGUARDANDO.getDescricao()))
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_EXECUCAO.getIndice(), entradaNaFila.getDatadeexecucao(), "String"));
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_SAIDA.getIndice(), entradaNaFila.getDatadesaida(), "String"));
		}
		else
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_EXECUCAO.getIndice(), "", "String"));
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_DATA_SAIDA.getIndice(), "", "String"));
		}
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_SITUACAO.getIndice(), entradaNaFila.getSituacaoProcessamentoRetroativo(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_SITUACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_CIDADE.getIndice(), entradaNaFila.getCidade(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_CIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE_ADICIONAL_1.getIndice(), entradaNaFila.getTelefoneAdicional1(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE_ADICIONAL_1.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE_ADICIONAL_2.getIndice(), entradaNaFila.getTelefoneAdicional2(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TELEFONE_ADICIONAL_2.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_UNIDADE_BASICA_REFERENCIA.getIndice(), entradaNaFila.getUnidadeBasicadeReferencia(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_UNIDADE_BASICA_REFERENCIA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_UNIDADE_SOLICITANTE.getIndice(), entradaNaFila.getUnidadeSolicitante(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_UNIDADE_SOLICITANTE.getTipo()));
		
		if(entradaNaFila.getSituacaoProcessamentoRetroativo().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_PROCEDIMENTO_REALIZADO.getDescricao()) || entradaNaFila.getSituacaoProcessamentoRetroativo().equals(ParametrosArquivoGEFICFilas.TEXTO_SITUACAO_CANCELADO.getDescricao()))
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), "", "String"));
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), "", "String"));
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), "", "String"));
		}
		else
		{
			String chaveTemposPorProcedimento = entradaNaFila.getEstabelecimento() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
												entradaNaFila.getEspecialidade() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
												entradaNaFila.getSubespecialidade() + ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao() +
												entradaNaFila.getProcedimento();
			
			TempoDeEspera tempoDeEspera = temposDeEspera.get(chaveTemposPorProcedimento);
					
			if(tempoDeEspera == null)
			{
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), "", "String"));
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), "", "String"));
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), "", "String"));
			}
			else
			{
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), entradaNaFila.getTempoEsperaNumerico(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_ESPERA.getTipo()));
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), tempoDeEspera.getTempoMedio(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getTipo()));
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), tempoDeEspera.getMaximoTempo(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getTipo()));
			}
		}
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilas.INDICE_COLUNA_OBSERVACOES.getIndice(), entradaNaFila.getObservacoes(), ParametrosArquivoGEFICFilas.INDICE_COLUNA_OBSERVACOES.getTipo()));

		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaPacientesNaFila(String chave, int quantidade, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String[] elementos = chave.split(ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao());
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), elementos[0], ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESPECIALIDADE.getIndice(), elementos[1], ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), elementos[2], ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_TOTAL_PACIENTES.getIndice(), quantidade, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_TOTAL_PACIENTES.getTipo()));

		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaTempoDeEspera(String chave, TempoDeEspera tempoDeEspera, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String[] elementos = chave.split(ParametrosArquivoGEFICFilas.SEPARADOR.getDescricao());
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), elementos[0], ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getIndice(), elementos[1], ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), elementos[2], ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getIndice(), elementos[3], ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_QUANTIDADE_PACIENTES.getIndice(), tempoDeEspera.getTempos().size(), ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_QUANTIDADE_PACIENTES.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getIndice(), tempoDeEspera.getTempoMedio() + " " + ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao(), "String"));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getIndice(), tempoDeEspera.getMaximoTempo() + " " + ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao(), "String"));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_TODOS.getTextoIdentificador());
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_GERAL.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_TODOS.getTextoIdentificador());
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
